package no.stunor.origo.ui.components.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Måler antakelsene `src@android`s bildekode hviler på (#901, opprinnelig #876).
 *
 * Fram til nå hadde hele `src@android`-siden av bildekoden INGEN kjørende test: `android.graphics`
 * er en ikke-mocket stubb på ren JVM (`Method createBitmap in android.graphics.Bitmap not mocked`),
 * og `test@jvm` øver bare Skia-implementasjonen, siden `jvm` er medlem av `skia`-aliaset. Koden var
 * lest-korrekt og umålt — og i #871 var nettopp umålte antakelser om biblioteksoppførsel årsaken
 * til tre separate feil, én av dem en gjeninnføring av den opprinnelige forvrengningen.
 *
 * ## Hvorfor Robolectric i NATIVE-modus
 *
 * NATIVE kjører EKTE `android.graphics` på verten framfor shadow-objekter, så en `Bitmap` her er
 * det samme rasteret enheten ville hatt. Testene rir på `./kotlin test -p android`, altså på
 * `client-checks`-jobben som allerede finnes — ingen ny CI-jobb.
 *
 * MÅLT under oppsettet, og verdt å skrive ned: **Robolectric 4.14.1 kan ikke kjøre her.**
 * Verktøykjeden kjører tester på JDK 25, og 4.14.1s ASM svarer
 * `IllegalArgumentException: Unsupported class file major version 69`. #901 pekte på 4.14.1 fordi
 * den var inspisert, ikke kjørt. 4.17 kjører.
 *
 * ## Hva dette IKKE dekker
 *
 * HEIC-dekoding (punkt 3 i #901) avhenger av enhetens egne kodeker, som vertsgrafikken ikke
 * nødvendigvis har. Den delen trenger fortsatt en ekte enhet eller emulator, og er ikke her.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DecodedImageAndroidTest {

    /**
     * Den viktigste av de fire antakelsene i #901, og grunnen til at `decodeUpright` roterer
     * manuelt på Android mens Skia-siden lar dekoderen gjøre det.
     *
     * Er den feil — altså anvender `BitmapFactory` orienteringen selv — roterer Android DOBBELT,
     * som er nøyaktig feilen #871 rettet, bare på motsatt plattform. Testen måler antakelsen
     * direkte og ikke gjennom vår egen kode: kilden er 400×300 med orienteringstag 6 (90°), og
     * kommer den tilbake som 400×300, har `BitmapFactory` ikke rørt orienteringen.
     */
    @Test
    fun `BitmapFactory does not apply the exif orientation`() {
        val bytes = withOrientationTag(cornerJpegBytes(400, 300), 6)
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        assertNotNull("fiksturet dekoder ikke i det hele tatt", raw)
        assertEquals("bredden er byttet om — BitmapFactory ROTERTE selv", 400, raw!!.width)
        assertEquals("høyden er byttet om — BitmapFactory ROTERTE selv", 300, raw.height)
    }

    /**
     * Og derfor: `decodeUpright` må rotere, og nøyaktig én gang.
     *
     * Dimensjonene alene ville ikke skilt «rotert én gang» fra «rotert tre ganger», så hjørnene
     * leses også. Fargene er de samme som Skia-siden måler for samme kilde og samme orientering
     * (`LogoNormalisationTest`): blå øverst til venstre, rød øverst til høyre. At de to
     * plattformene lander på samme to farger er hele poenget — det er påstanden om at en fil ser
     * lik ut på Android og på web.
     */
    @Test
    fun `decodeUpright rotates exactly once`() {
        val decoded = decodeUpright(withOrientationTag(cornerJpegBytes(400, 300), 6))
        assertNotNull("decodeUpright ga null på et bilde som dekoder", decoded)
        decoded!!
        try {
            assertEquals("bredden er ikke den ombyttede kanten", 300, decoded.width)
            assertEquals("høyden er ikke den ombyttede kanten", 400, decoded.height)
            assertEquals(
                "øverst til venstre — pikslene kom ikke oppreist ut",
                "blue",
                cornerChannel(decoded, fromRight = false),
            )
            assertEquals(
                "øverst til høyre — pikslene kom ikke oppreist ut",
                "red",
                cornerChannel(decoded, fromRight = true),
            )
        } finally {
            decoded.close()
        }
    }

    /** Et bilde uten orienteringstag skal gå urørt gjennom, ikke roteres «for sikkerhets skyld». */
    @Test
    fun `decodeUpright leaves an untagged image alone`() {
        val decoded = decodeUpright(cornerJpegBytes(400, 300))
        assertNotNull(decoded)
        decoded!!
        try {
            assertEquals(400, decoded.width)
            assertEquals(300, decoded.height)
            assertEquals("red", cornerChannel(decoded, fromRight = false))
            assertEquals("green", cornerChannel(decoded, fromRight = true))
        } finally {
            decoded.close()
        }
    }

    /**
     * Punkt 2 i #901: at `close()` faktisk frigjør rasteret.
     *
     * `DecodedImage.close()` er `bitmap.recycle()` på Android, og den stien hadde ingen kjørende
     * test. Et 12-megapikslers ansikt er ~48 MB som ellers ligger til søppelsamleren kommer dit.
     */
    @Test
    fun `close recycles the underlying bitmap`() {
        val decoded = decodeUpright(cornerJpegBytes(64, 64))!!
        val bitmap = decoded.bitmap
        assertFalse("bitmappen var resirkulert allerede før close()", bitmap.isRecycled)
        decoded.close()
        assertTrue("close() frigjorde ikke rasteret", bitmap.isRecycled)
    }

    /**
     * Den andre halvdelen av punkt 2, og den som gjør rekkefølgen i `PersonScreen` til en regel og
     * ikke en smakssak: `toImageBitmap()` DELER rasteret, så et tegnekall etter `close()` er en
     * krasj og ikke en tom flate.
     *
     * Testen fanger `Throwable` framfor å pinne meldingsteksten: at det kaster er kontrakten,
     * «Canvas: trying to use a recycled bitmap» er bare måten dagens Android sier det på.
     */
    @Test
    fun `drawing a closed image throws rather than drawing nothing`() {
        val decoded = decodeUpright(cornerJpegBytes(64, 64))!!
        val shared = decoded.bitmap
        decoded.close()

        val target = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val threw = runCatching { Canvas(target).drawBitmap(shared, 0f, 0f, null) }.isFailure
        target.recycle()
        assertTrue("et tegnekall på et lukket bilde gikk stille gjennom", threw)
    }

    /**
     * `decodeUpright` skal svare null — ikke kaste — på noe som ikke er et bilde. Det er
     * kontrakten i `DecodedImage.kt`: brukeren skal møte «dette er ikke et bilde vi tar imot»,
     * ikke en krasj.
     */
    @Test
    fun `bytes that are not an image decode to null`() {
        assertEquals(null, decodeUpright(ByteArray(64) { 0x7F }))
        assertEquals(null, decodeUpright(ByteArray(0)))
    }
}

package no.stunor.origo.ui.components.image

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.jetbrains.skia.Image as SkiaImage

/**
 * Dekodingen baker inn rotasjonen. Det er hele fiksen: etter dette punktet finnes det ingen
 * metadata igjen å være uenig om.
 *
 * Dette er JVM-tester, og `jvm` er medlem av `skia`-alias-kildesettet — så alt her øver på
 * `DecodedImage.skia.kt`, aldri på `DecodedImage.android.kt`. `android.graphics.Bitmap` er en
 * ikke-mocket stub på ren JVM, så Android-stien lar seg ikke enhetsteste i DETTE kildesettet.
 *
 * Den er derimot ikke lenger udekket: `test@android` (#901) kjører de samme påstandene mot ekte
 * `android.graphics` under Robolectric i NATIVE-modus — se `DecodedImageAndroidTest` og
 * `PhotoNormalisationAndroidTest`. Særlig måles nå at `BitmapFactory.decodeByteArray` lar
 * EXIF-orienteringen stå urørt, i motsetning til Skias `Image.makeFromEncoded`, som er MÅLT her
 * til å rette den opp selv. Det er den asymmetrien de to filene er bygget rundt.
 *
 * Fortsatt UDEKKET, og verdt å vite når man leser begge sider: early-return-vakten i
 * `DecodedImage.android.kt` (`if (orientation !in 2..8) return DecodedImage(decoded)` — ingen
 * `else`-gren, bare denne ene betingelsen). `exifOrientation` klemmer til 1..8, så ingen fikstur
 * kan nå den grenen med en orientering utenfor 2..8 som ikke også er 1. Vakten finnes for et
 * tilfelle som bare oppstår hvis klemmingen brytes et annet sted.
 * Begge må verifiseres på en ekte Android-enhet.
 */
class DecodedImageTest {

    private fun jpegBytes(width: Int, height: Int): ByteArray {
        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        for (y in 0 until height) for (x in 0 until width) {
            img.setRGB(x, y, if (x < width / 2) 0xFF5000 else 0x2060C0)
        }
        val out = ByteArrayOutputStream()
        ImageIO.write(img, "jpg", out)
        return out.toByteArray()
    }

    // `cornerJpeg`, `withOrientation`, `dominantColor` og `cornerColor` er løftet ut i den delte
    // testhjelperen `PhotoTestFixtures.kt` (samme pakke, samme kildesett) — også brukt av
    // `PhotoNormalisationTest`. Se den fila for kommentarene på hver av dem.

    /**
     * Finner SOF0-segmentet (`FF C0`) i en baseline-JPEG og overskriver høyde- og breddefeltene
     * med ei påstått, urealistisk størrelse. `Image.makeFromEncoded` er lat og leser bare headeren
     * — de forfalskede målene blir stående i `Image`s egne `width`/`height` helt til noe faktisk
     * tvinger fram rasteriseringen.
     */
    private fun withForgedDimensions(plain: ByteArray, width: Int, height: Int): ByteArray {
        var i = 0
        var sof0 = -1
        while (i + 1 < plain.size) {
            if ((plain[i].toInt() and 0xFF) == 0xFF && (plain[i + 1].toInt() and 0xFF) == 0xC0) {
                sof0 = i
                break
            }
            i++
        }
        check(sof0 >= 0) { "fant ikke SOF0 i testbildet" }
        val patched = plain.copyOf()
        // Etter FF C0: 2 byte lengde, 1 byte presisjon, så 2 byte høyde og 2 byte bredde.
        val heightOffset = sof0 + 5
        val widthOffset = sof0 + 7
        patched[heightOffset] = ((height ushr 8) and 0xFF).toByte()
        patched[heightOffset + 1] = (height and 0xFF).toByte()
        patched[widthOffset] = ((width ushr 8) and 0xFF).toByte()
        patched[widthOffset + 1] = (width and 0xFF).toByte()
        return patched
    }

    /**
     * MÅLT (ikke antatt). `assertEquals` under beviser at spleisingen faktisk tok: `SkiaImage`
     * (`org.jetbrains.skia.Image.makeFromEncoded`, samme lat-lesende kall som `decodeUpright` selv
     * bruker) rapporterer 30000, ikke de sanne 400, for bredden. Uten den sjekken kunne
     * `withForgedDimensions` ha patchet feil sted i fila (se KDoc-en der) og latt testen bestå av en
     * helt annen grunn.
     *
     * 30000×30000 er 900 megapiksler, godt over `decodeUpright`s 100-megapiksel-tak (se kommentaren
     * i `DecodedImage.skia.kt`). MÅLT: det er NÅ dimensjonstaket som avviser bildet, ikke
     * `allocPixels`/`readPixels` — de nås ikke i dette tilfellet lenger. Testnavnet er derfor snevret
     * inn til å nevne taket eksplisitt: denne testen beviser at en forfalsket header med et
     * urealistisk stort oppgitt mål blir avvist, IKKE at enhver forfalsket SOF0-størrelse gir `null`.
     * En moderat forfalskning under taket (f.eks. 400×300 → 4000×3000, 12 MP) ville trolig dekodet
     * greit, med garantert søppelinnhold i pikslene siden dataene bak SOF0-headeren fortsatt bare
     * dekker de sanne 400×300 — det er ikke dekket av denne testen.
     */
    @Test
    fun `a jpeg with a forged sof0 size over the megapixel cap decodes to nothing`() {
        val forged = withForgedDimensions(cornerJpeg(400, 300), width = 30000, height = 30000)
        assertEquals(30000, SkiaImage.makeFromEncoded(forged).width, "spleisingen av forfalsket SOF0 tok ikke")
        assertNull(decodeUpright(forged))
    }

    /**
     * MÅLT (ikke antatt): en JPEG kuttet midt i skanndataene dekoder likevel fullt ut her — Skias
     * JPEG-dekoder er lenient om for lite entropikodet data og fyller resten selv, uten å feile.
     * Dette er IKKE et udekodbart tilfelle, så kontrakten sier ikke-null, og testen bekrefter det
     * faktiske utfallet framfor å gjette på `null`.
     *
     * Denne testen er en endringsdetektor mot Skias dekoder-lenienshet, ikke en kontrakt vi lover
     * brukeren: `decodeUpright`s egen kontrakt er «gyldig bilde eller `null`, aldri kast», og den
     * holder uansett om en framtidig skiko-oppgradering blir strengere og begynner å gi `null` her.
     * Rykker testen ved en oppgradering, er det Skia som har endret oppførsel, ikke en regresjon i
     * denne funksjonen — se etter i skiko sin endringslogg før noe rettes.
     */
    @Test
    fun `a jpeg truncated halfway through scan data still decodes`() {
        val plain = jpegBytes(400, 300)
        val truncated = plain.copyOfRange(0, plain.size / 2)
        val decoded = decodeUpright(truncated)
        assertEquals(400, decoded!!.width)
        assertEquals(300, decoded.height)
    }

    @Test
    fun `an image without orientation keeps its own dimensions`() {
        val decoded = decodeUpright(jpegBytes(400, 300))
        assertEquals(400, decoded!!.width)
        assertEquals(300, decoded.height)
    }

    @Test
    fun `bytes that are not an image decode to nothing`() {
        assertNull(decodeUpright(ByteArray(64) { 0x7F }))
    }

    @Test
    fun `an empty array decodes to nothing`() {
        assertNull(decodeUpright(ByteArray(0)))
    }

    /**
     * Alle åtte EXIF-orienteringene, mot dimensjoner og hjørnefarger målt uavhengig (se
     * fiksrunde 2 i `sdd/task-2-report.md`).
     * Skia retter selv opp orienteringen ved dekoding, så `decodeUpright` på jvm/skia skal nå
     * verken rotere eller speile videre — bare gi videre det Skia allerede leverte rett vei.
     */
    @Test
    fun `decodeUpright gives correct dimensions and corners for all eight exif orientations`() {
        data class Case(val orientation: Int, val width: Int, val height: Int, val topLeft: String, val topRight: String)

        val cases = listOf(
            Case(1, 400, 300, "red", "green"),
            Case(2, 400, 300, "green", "red"),
            Case(3, 400, 300, "white", "blue"),
            Case(4, 400, 300, "blue", "white"),
            Case(5, 300, 400, "red", "blue"),
            Case(6, 300, 400, "blue", "red"),
            Case(7, 300, 400, "white", "green"),
            Case(8, 300, 400, "green", "white"),
        )

        val plain = cornerJpeg(400, 300)
        for (case in cases) {
            val bytes = withOrientation(plain, case.orientation)
            // Bekreft at spleisingen faktisk tok, før vi stoler på den til å drive dekodingen.
            assertEquals(case.orientation, exifOrientation(bytes), "exif splice for orientation ${case.orientation}")

            val decoded = decodeUpright(bytes)
            assertEquals(case.width, decoded!!.width, "width for orientation ${case.orientation}")
            assertEquals(case.height, decoded.height, "height for orientation ${case.orientation}")
            assertEquals(case.topLeft, cornerColor(decoded, fromRight = false), "top left for orientation ${case.orientation}")
            assertEquals(case.topRight, cornerColor(decoded, fromRight = true), "top right for orientation ${case.orientation}")
        }
    }
}

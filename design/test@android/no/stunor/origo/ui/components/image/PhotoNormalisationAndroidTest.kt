package no.stunor.origo.ui.components.image

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Måler antakelsene i `PhotoNormalisation.android.kt` (#901, opprinnelig #876).
 *
 * Begge påstandene her sto som kommentarer i koden merket «ANTATT, ikke målt» og «Ikke separat
 * målt på Android», med begrunnelsen at prosjektet ikke hadde noe Android-testkildesett. Det har
 * det nå — se KDoc-en på [DecodedImageAndroidTest] for hvorfor Robolectric i NATIVE-modus, og
 * hvorfor 4.17 og ikke 4.14.1.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PhotoNormalisationAndroidTest {

    /**
     * «At `Bitmap.compress(JPEG, ...)` ikke skriver noen EXIF/APP1-blokk til strømmen, slik at
     * fila blir enig med seg selv.»
     *
     * Hvorfor det betyr noe: rotasjonen bakes inn i PIKSLENE før opplasting. Ble en
     * orienteringstag skrevet ved siden av, ville neste forbruker rotert et bilde som allerede
     * står rett vei — samme forvrengning som #871, bare ett hakk senere i kjeden. Kilden her
     * BÆRER en orienteringstag, så en `compress` som førte EXIF videre ville blitt tatt.
     */
    @Test
    fun `the encoded photo carries no exif at all`() {
        val decoded = decodeUpright(withOrientationTag(cornerJpegBytes(400, 300), 6))!!
        val out = try {
            encodeSquareJpeg(decoded, centredSquare(decoded.width, decoded.height), 512, 85)
        } finally {
            decoded.close()
        }
        assertNotNull("kodingen ga null", out)
        assertFalse("resultatet bærer fortsatt en APP1-blokk", carriesExif(out!!))
        assertEquals("resultatet bærer fortsatt en orienteringstag", 1, exifOrientation(out))
    }

    /** Resultatet er kvadratisk og på den bestilte kanten — lest med ImageIO, ikke av vår egen kode. */
    @Test
    fun `the encoded photo is square at the requested side`() {
        val decoded = decodeUpright(cornerJpegBytes(400, 300))!!
        val out = try {
            encodeSquareJpeg(decoded, centredSquare(decoded.width, decoded.height), 512, 85)
        } finally {
            decoded.close()
        }
        assertEquals(512 to 512, dimensionsOfBytes(out!!))
    }

    /**
     * «ARGB_8888 starter gjennomsiktig, og JPEG har ingen alfakanal — alfa 0 blir SVART uten
     * `eraseColor(WHITE)`.»
     *
     * Målt på Skia-siden med nøyaktig dette fiksturet, og bare ANTATT å gjelde likt her. Nå målt:
     * kilden er halvt hvit, halvt helt gjennomsiktig, og den gjennomsiktige halvdelen skal komme
     * ut HVIT. Kommer den ut svart, er hvitfyllet borte — et profilbilde med gjennomsiktig
     * bakgrunn ville fått en svart flate rundt ansiktet.
     */
    @Test
    fun `transparent pixels are flattened onto white and not black`() {
        val decoded = decodeUpright(halfTransparentPng(400, 400))!!
        val out = try {
            encodeSquareJpeg(decoded, CropRect(x = 0, y = 0, side = 400), 200, 90)
        } finally {
            decoded.close()
        }
        assertNotNull("kodingen ga null", out)
        val result = decodeUpright(out!!)!!
        try {
            assertEquals(
                "venstre halvdel — den ugjennomsiktige — endret seg",
                "white",
                dominantChannel(result.bitmap.getPixel(40, 100)),
            )
            assertEquals(
                "høyre halvdel — den gjennomsiktige — ble ikke flatet ut mot hvitt",
                "white",
                dominantChannel(result.bitmap.getPixel(160, 100)),
            )
        } finally {
            result.close()
        }
    }

    /**
     * Utsnittet skal treffe der det peker. Kilden har fire fargede kvadranter; et utsnitt lagt
     * helt i øvre venstre kvadrant skal gi et rent rødt resultat, ikke en nedskalert utgave av
     * hele bildet.
     *
     * Dette er den samme forskjellen «beskåret vs. strukket» som fiksturet i
     * `docs/superpowers/findings/2026-09-17-profilbilde-wasm-verifisering.md` måtte bygges om for
     * å kunne skille i det hele tatt.
     */
    @Test
    fun `the crop rect selects the region it names`() {
        val decoded = decodeUpright(cornerJpegBytes(400, 400))!!
        val out = try {
            encodeSquareJpeg(decoded, CropRect(x = 0, y = 0, side = 180), 128, 95)
        } finally {
            decoded.close()
        }
        val result = decodeUpright(out!!)!!
        try {
            assertEquals("midten av utsnittet", "red", dominantChannel(result.bitmap.getPixel(64, 64)))
            assertEquals("nær høyre kant av utsnittet", "red", dominantChannel(result.bitmap.getPixel(120, 64)))
        } finally {
            result.close()
        }
    }
}

package no.stunor.origo.ui.components.image

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * #902 punkt 3: et bilde over pikseltaket ble avvist som «ikke et bildeformat vi tar imot».
 *
 * Skillet krever at noen kan lese målene UTEN å dekode — et bilde som er for stort til å allokeres
 * har likevel en lesbar header, og det er nøyaktig den forskjellen [imageDimensions] finnes for.
 */
class ImageHeaderTest {

    @Test
    fun `png dimensions are read from IHDR`() {
        assertEquals(400 to 300, imageDimensions(cornerPng(400, 300)))
    }

    @Test
    fun `jpeg dimensions are read from the sof segment`() {
        assertEquals(400 to 300, imageDimensions(cornerJpeg(400, 300)))
    }

    /** En `eXIf`-chunk foran IHDR-lesningen skal ikke forstyrre den. */
    @Test
    fun `a tagged png still reports the dimensions in the file`() {
        assertEquals(400 to 300, imageDimensions(pngWithOrientation(cornerPng(400, 300), 6)))
    }

    @Test
    fun `an unknown container has no dimensions`() {
        assertNull(imageDimensions(ByteArray(64) { 0x7F }))
        assertNull(imageDimensions(ByteArray(0)))
    }

    /** En kuttet header skal gi null, ikke et indeksbrudd. Bytene kommer fra en fil brukeren valgte. */
    @Test
    fun `a truncated header gives null rather than crashing`() {
        val png = cornerPng(400, 300)
        assertNull(imageDimensions(png.copyOfRange(0, 20)))
        val jpeg = cornerJpeg(400, 300)
        assertNull(imageDimensions(jpeg.copyOfRange(0, 6)))
    }

    // --- Taket ---------------------------------------------------------------------------------

    @Test
    fun `an ordinary photo is not too many pixels`() {
        assertFalse(isImageTooManyPixels(cornerJpeg(400, 300)))
        assertFalse(isImageTooManyPixels(cornerPng(400, 300)))
    }

    /**
     * Et forfalsket IHDR: 30000×30000 er 900 megapiksler, altså over taket, men fila har ingen
     * piksler bak seg. Det er nettopp den formen tilfellet har i praksis — #902 påpeker at et
     * ekte kamera ikke leverer så store filer (200 MP-sensorer binner til 12 MP), så det som
     * faktisk treffer taket er en forfalsket header.
     */
    @Test
    fun `a forged png header over the cap is reported as too many pixels`() {
        val forged = pngWithForgedSize(cornerPng(40, 20), 30_000, 30_000)
        assertEquals(30_000 to 30_000, imageDimensions(forged))
        assertTrue(isImageTooManyPixels(forged))
    }

    /**
     * Og koblingen som er hele saken: den samme fila skal IKKE kunne dekodes — det er det som gjør
     * at brukeren ellers ville fått «ikke et format vi tar imot» om en helt gyldig PNG-container.
     */
    @Test
    fun `the same file does not decode - which is why the message was wrong`() {
        val forged = pngWithForgedSize(cornerPng(40, 20), 30_000, 30_000)
        assertNull(decodeUpright(forged), "den forfalskede fila dekodet likevel")
        assertTrue(isImageTooManyPixels(forged), "og da må kalleren kunne si HVORFOR")
    }

    /** Noe som verken dekoder eller har lesbare mål skal fortsatt være «ikke et bilde vi tar imot». */
    @Test
    fun `junk is not reported as too many pixels`() {
        val junk = ByteArray(64) { 0x7F }
        assertNull(decodeUpright(junk))
        assertFalse(isImageTooManyPixels(junk), "søppel ble meldt som for stort")
    }
}

/** Skriver nye mål inn i en PNGs IHDR, med CRC-en rettet opp så chunken fortsatt er velformet. */
private fun pngWithForgedSize(plain: ByteArray, width: Int, height: Int): ByteArray {
    val out = plain.copyOf()
    fun putBe32(at: Int, value: Int) {
        out[at] = (value ushr 24).toByte()
        out[at + 1] = (value ushr 16).toByte()
        out[at + 2] = (value ushr 8).toByte()
        out[at + 3] = value.toByte()
    }
    putBe32(16, width)
    putBe32(20, height)
    // IHDR: type på 12..15, data på 16..28. CRC-en dekker type + data.
    val crc = java.util.zip.CRC32().apply { update(out, 12, 4 + 13) }.value.toInt()
    putBe32(29, crc)
    return out
}

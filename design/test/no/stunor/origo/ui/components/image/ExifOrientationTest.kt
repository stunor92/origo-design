package no.stunor.origo.ui.components.image

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Orienteringen leses her og ikke av plattformen, fordi plattformene er UENIGE om den — og den
 * uenigheten er hele grunnen til at profilbilder ble forvrengt på web. Coil meldte målene fra før
 * rotasjonen mens bitmappen hadde den anvendt, så ContentScale regnet mot omvendt sideforhold.
 */
class ExifOrientationTest {

    /**
     * Minste gyldige JPEG med en APP1/Exif-blokk som bærer én tag: Orientation.
     * IFD0 med ett felt, ingen bildedata — parseren skal aldri trenge dem.
     *
     * Byte-ordenen er en parameter, ikke hardkodet "MM": iPhone skriver big-endian, mange
     * Android-kamera skriver little-endian, og `orientationInApp1` har egne u16/u32-formler
     * for hver. Uten denne parameteren kjører hele testsuiten kun gjennom MM-grenen, og en
     * forbytt indeks i II-formlene ville aldri blitt fanget.
     *
     * u16/u32 her er speilbildet av parserens egne — samme skift, motsatt byteretning for
     * little-endian — så et felt som stemmer for MM stemmer automatisk for II også.
     */
    private fun jpegWithOrientation(value: Int, bigEndian: Boolean = true): ByteArray {
        val tiff = mutableListOf<Byte>()
        fun u16(v: Int) {
            if (bigEndian) {
                tiff += (v ushr 8).toByte(); tiff += v.toByte()
            } else {
                tiff += v.toByte(); tiff += (v ushr 8).toByte()
            }
        }
        fun u32(v: Int) {
            if (bigEndian) {
                tiff += (v ushr 24).toByte(); tiff += (v ushr 16).toByte(); tiff += (v ushr 8).toByte(); tiff += v.toByte()
            } else {
                tiff += v.toByte(); tiff += (v ushr 8).toByte(); tiff += (v ushr 16).toByte(); tiff += (v ushr 24).toByte()
            }
        }
        if (bigEndian) {
            tiff += 'M'.code.toByte(); tiff += 'M'.code.toByte()
        } else {
            tiff += 'I'.code.toByte(); tiff += 'I'.code.toByte()
        }
        u16(42)
        u32(8)
        u16(1)
        u16(0x0112)
        u16(3)
        u32(1)
        u16(value); u16(0)
        u32(0)
        val exif = byteArrayOf(0x45, 0x78, 0x69, 0x66, 0, 0) + tiff.toByteArray()
        val segLen = exif.size + 2
        return byteArrayOf(0xFF.toByte(), 0xD8.toByte()) +
            byteArrayOf(0xFF.toByte(), 0xE1.toByte(), (segLen ushr 8).toByte(), segLen.toByte()) +
            exif +
            byteArrayOf(0xFF.toByte(), 0xD9.toByte())
    }

    @Test
    fun `every orientation the standard defines is read back in both byte orders`() {
        for (bigEndian in listOf(true, false)) {
            for (value in 1..8) {
                assertEquals(
                    value,
                    exifOrientation(jpegWithOrientation(value, bigEndian)),
                    "bigEndian $bigEndian value $value"
                )
            }
        }
    }

    @Test
    fun `a file with no exif block is upright`() {
        val plain = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte())
        assertEquals(1, exifOrientation(plain))
    }

    @Test
    fun `a png is upright because png carries no orientation`() {
        val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        assertEquals(1, exifOrientation(png))
    }

    /**
     * En avkuttet fil skal aldri koste brukeren bildet. Kaster parseren, mister hen en fil som
     * ellers hadde vist seg fint — orienteringen er dekorasjon, ikke en forutsetning.
     *
     * Påstanden er «kaster ikke, og finner ikke på en ulovlig verdi», ikke «svarer alltid 1»:
     * kuttes fila etter at hele IFD-oppføringen ligger der, ER orienteringen lesbar, og da er 6
     * et riktig svar. En test som krevde 1 også der ville tvunget fram en parser som kaster bort
     * data den faktisk har.
     */
    @Test
    fun `a truncated exif block never throws and never invents a value`() {
        val full = jpegWithOrientation(6)
        for (cut in 0..full.size) {
            val value = exifOrientation(full.copyOfRange(0, cut))
            assertTrue(value in 1..8, "avkuttet ved $cut ga $value")
        }
    }

    /**
     * En IFD-offset med høyeste bit satt blir et dypt negativt tall. Uten en egen sjekk mot
     * negative ville indekseringen gått utenfor arrayet — og bytene her kommer fra en fil
     * brukeren valgte, så en ødelagt eller ondsinnet JPEG ville tatt ned appen.
     */
    @Test
    fun `an out of range ifd offset is upright instead of crashing`() {
        val full = jpegWithOrientation(6)
        // 0xFFFFFFFF.toInt() er samme bitmønster som -1 (alle bit satt) og testet ingenting nytt.
        // 0x80000000.toInt() har bare det øverste bitet satt og alle andre null — det ordet
        // motsatte hjørnet av det samme fortegnsproblemet. -1 og 0x7FFFFFFF (alle lavbit satt)
        // sjekker om formen "mange bit satt" gir feil fortegn; 0x80000000 sjekker om ETT bit er
        // nok, uavhengig av dem.
        for (offset in intArrayOf(-1, 0x7FFFFFFF, 0x80000000.toInt(), 0x40000000)) {
            val tampered = full.copyOf()
            // IFD-offseten ligger fire byte inn i TIFF-hodet, som starter etter "Exif\0\0".
            val tiff = 4 + 2 + 6
            tampered[tiff + 4] = (offset ushr 24).toByte()
            tampered[tiff + 5] = (offset ushr 16).toByte()
            tampered[tiff + 6] = (offset ushr 8).toByte()
            tampered[tiff + 7] = offset.toByte()
            assertEquals(1, exifOrientation(tampered), "offset $offset")
        }
    }

    @Test
    fun `a value outside the standard range is upright`() {
        assertEquals(1, exifOrientation(jpegWithOrientation(0)))
        assertEquals(1, exifOrientation(jpegWithOrientation(9)))
    }

    @Test
    fun `an empty array is upright`() {
        assertEquals(1, exifOrientation(ByteArray(0)))
    }
}

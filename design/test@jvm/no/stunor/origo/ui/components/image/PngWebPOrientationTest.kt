package no.stunor.origo.ui.components.image

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * #902 punkt 2: en PNG med en ekte `eXIf`-chunk og en WebP med en ekte `EXIF`-chunk skal rettes
 * opp, på samme måte som en JPEG med APP1.
 *
 * ## Hvorfor dette er to endringer og ikke én
 *
 * Det opplagte grepet — «lær `exifOrientation` to containere til» — ville vært FEIL alene, og det
 * er den fella denne testfila først og fremst vokter:
 *
 * * Android roterer manuelt basert på `exifOrientation`, uansett container.
 * * Skia-siden stolte på at dekoderen orienterte selv. Den gjør det for JPEG (MÅLT), men **ikke**
 *   for PNG (også MÅLT, #902: en 400×200 med `eXIf`-orientering 6 kommer ut som 400×200 — urørt).
 *
 * En utvidet parser uten den tilhørende grenen i skias dekodesti ville altså byttet ut én feil med
 * en verre: den samme PNG-logoen rettet opp på Android og stående skjev på web. Testen
 * [a png without an orientation tag is not rotated] og JPEG-testene under er der for den andre
 * retningen — at JPEG ikke plutselig roteres to ganger.
 */
class PngWebPOrientationTest {

    // --- Parseren: finner den taggen i de tre containerne? ------------------------------------

    @Test
    fun `a png eXIf chunk is read`() {
        assertEquals(6, exifOrientation(pngWithOrientation(cornerPng(40, 20), 6)))
        assertEquals(8, exifOrientation(pngWithOrientation(cornerPng(40, 20), 8)))
    }

    @Test
    fun `a png without an eXIf chunk reads as 1`() {
        assertEquals(1, exifOrientation(cornerPng(40, 20)))
    }

    @Test
    fun `a jpeg app1 block still reads`() {
        assertEquals(6, exifOrientation(withOrientation(cornerJpeg(40, 20), 6)))
        assertEquals(1, exifOrientation(cornerJpeg(40, 20)))
    }

    /**
     * WebP-en bygges for hånd som en utvidet RIFF (`VP8X`) med en `EXIF`-chunk. Den dekoder ikke
     * til piksler — vi har ingen WebP-koder å lage bildedata med, skia kan ikke kode WebP tapsfritt
     * i det hele tatt (se `LogoNormalisation.skia.kt`) — så dette dekker parseren, ikke rotasjonen.
     * Det står også i KDoc-en på `uprightOrientationFor`: WebP-grenen der er ikke målt ende til
     * ende, bare PNG-grenen er.
     */
    @Test
    fun `a webp EXIF chunk is read`() {
        assertEquals(6, exifOrientation(webpWithOrientation(6)))
        assertEquals(3, exifOrientation(webpWithOrientation(3)))
    }

    @Test
    fun `a container we do not know reads as 1`() {
        assertEquals(1, exifOrientation(ByteArray(64) { 0x7F }))
        assertEquals(1, exifOrientation(ByteArray(0)))
        assertNull(exifContainer(ByteArray(64) { 0x7F }))
    }

    /**
     * En chunk-lengde som peker ut av fila skal gi 1, ikke et indeksbrudd. Bytene kommer fra en
     * fil brukeren valgte, så dette er en vakt mot ekte input.
     */
    @Test
    fun `a png with a truncated eXIf chunk reads as 1 rather than crashing`() {
        val full = pngWithOrientation(cornerPng(40, 20), 6)
        assertEquals(1, exifOrientation(full.copyOfRange(0, 40)))
    }

    // --- Dekodestien: blir pikslene faktisk rettet opp? ---------------------------------------

    /**
     * Den egentlige saken. Kilden er 400×300 (liggende) med `eXIf`-orientering 6, altså en 90°
     * dreining — et korrekt oppreist resultat er 300×400, med blå øverst til venstre og rød
     * øverst til høyre. Nøyaktig de samme to fargene som JPEG-siden måler for samme kilde og samme
     * orientering; at de to containerne lander likt er hele poenget.
     */
    @Test
    fun `a png with an orientation tag is rotated on decode`() {
        val decoded = decodeUpright(pngWithOrientation(cornerPng(400, 300), 6))
        assertNotNull(decoded, "PNG-en dekodet ikke i det hele tatt")
        try {
            assertEquals(300, decoded.width, "bredden er ikke den ombyttede kanten")
            assertEquals(400, decoded.height, "høyden er ikke den ombyttede kanten")
            assertEquals(
                "blue",
                cornerColor(decoded, fromRight = false),
                "øverst til venstre — pikslene kom ikke oppreist ut",
            )
            assertEquals(
                "red",
                cornerColor(decoded, fromRight = true),
                "øverst til høyre — pikslene kom ikke oppreist ut",
            )
        } finally {
            decoded.close()
        }
    }

    /** Orientering 3 er 180° og bytter ikke om målene — men skal likevel flytte hjørnene. */
    @Test
    fun `a png tagged 180 degrees keeps its dimensions and moves its corners`() {
        val decoded = decodeUpright(pngWithOrientation(cornerPng(400, 300), 3))!!
        try {
            assertEquals(400, decoded.width)
            assertEquals(300, decoded.height)
            assertEquals("white", cornerColor(decoded, fromRight = false))
            assertEquals("blue", cornerColor(decoded, fromRight = true))
        } finally {
            decoded.close()
        }
    }

    @Test
    fun `a png without an orientation tag is not rotated`() {
        val decoded = decodeUpright(cornerPng(400, 300))!!
        try {
            assertEquals(400, decoded.width)
            assertEquals(300, decoded.height)
            assertEquals("red", cornerColor(decoded, fromRight = false))
            assertEquals("green", cornerColor(decoded, fromRight = true))
        } finally {
            decoded.close()
        }
    }

    /**
     * Den andre retningen, og den som ville gått rød om noen «forenklet» ved å rotere uansett
     * container: Skia orienterer JPEG selv, så en ekstra rotasjon her ville dobbeltrotert — feilen
     * fra #871, gjeninnført.
     */
    @Test
    fun `a jpeg is still rotated exactly once`() {
        val decoded = decodeUpright(withOrientation(cornerJpeg(400, 300), 6))!!
        try {
            assertEquals(300, decoded.width)
            assertEquals(400, decoded.height)
            assertEquals("blue", cornerColor(decoded, fromRight = false))
            assertEquals("red", cornerColor(decoded, fromRight = true))
        } finally {
            decoded.close()
        }
    }

    /**
     * Og den tredje: at det faktisk ER en forskjell mellom containerne å speile. Er denne rød,
     * har skia begynt å orientere PNG selv, og da skal grenen i `uprightOrientationFor` fjernes
     * framfor å la den dobbeltrotere.
     */
    @Test
    fun `skia still does not orient a png on its own`() {
        val tagged = pngWithOrientation(cornerPng(400, 200), 6)
        val raw = org.jetbrains.skia.Image.makeFromEncoded(tagged)
        try {
            assertEquals(400, raw.width, "skia roterte PNG-en selv — fjern vår egen rotasjon")
            assertEquals(200, raw.height, "skia roterte PNG-en selv — fjern vår egen rotasjon")
        } finally {
            raw.close()
        }
    }

    /** Logoen: en rotert PNG skal nå faktisk rettes, og komme ut som PNG med taggen borte. */
    @Test
    fun `a rotated png logo is corrected rather than passed through`() {
        val original = pngWithOrientation(cornerPng(400, 300), 6)
        val out = normaliseOrganisationLogo(original, "image/png")
        assertTrue(!out.contentEquals(original), "logoen gikk urørt gjennom")
        assertEquals(ExifContainer.Png, exifContainer(out), "logoen kom ikke ut som PNG")
        assertEquals(1, exifOrientation(out), "resultatet bærer fortsatt en orienteringstag")
        val decoded = decodeUpright(out)!!
        try {
            assertEquals(300, decoded.width)
            assertEquals(400, decoded.height)
        } finally {
            decoded.close()
        }
    }
}

/**
 * En utvidet WebP (`VP8X`) med en `EXIF`-chunk. Bærer ingen bildedata — den finnes for å måle
 * parseren, ikke dekodingen. Se KDoc-en på testen som bruker den.
 */
private fun webpWithOrientation(orientation: Int): ByteArray {
    fun chunk(type: String, data: ByteArray): ByteArray {
        val len = data.size
        val header = type.toByteArray(Charsets.US_ASCII) + byteArrayOf(
            len.toByte(), (len ushr 8).toByte(), (len ushr 16).toByte(), (len ushr 24).toByte(),
        )
        return header + data + if (len and 1 == 1) byteArrayOf(0) else byteArrayOf()
    }
    // VP8X: flags(1) + reserved(3) + (bredde-1)(3, LE) + (høyde-1)(3, LE). Bit 3 = EXIF til stede.
    val vp8x = chunk("VP8X", byteArrayOf(0x08, 0, 0, 0, 0x27, 0, 0, 0x17, 0, 0))
    val exif = chunk("EXIF", orientationTiff(orientation))
    val body = "WEBP".toByteArray(Charsets.US_ASCII) + vp8x + exif
    val size = body.size
    return "RIFF".toByteArray(Charsets.US_ASCII) + byteArrayOf(
        size.toByte(), (size ushr 8).toByte(), (size ushr 16).toByte(), (size ushr 24).toByte(),
    ) + body
}

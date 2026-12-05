package no.stunor.origo.ui.components.image

import androidx.compose.ui.graphics.asSkiaBitmap
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

/**
 * Delt testoppsett for [PhotoNormalisationTest] og [DecodedImageTest]. Begge trenger JPEG-bytes
 * med en ekte, dekodbar EXIF-orientering (ikke bare en løsrevet EXIF-blokk, som ikke dekoder til
 * noe bilde i det hele tatt) og hjørnefargede kilder, for å bevise at pikslene faktisk havner rett
 * vei — ikke bare at dimensjonene ble kvadratiske eller at et tall stemte.
 */

/** Hvert kvadrant får sin egen farge, så vi kan se hvor hjørnene havner etter dekoding/beskjæring. */
internal fun cornerJpeg(width: Int, height: Int): ByteArray {
    val img = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
    for (y in 0 until height) for (x in 0 until width) {
        val left = x < width / 2
        val top = y < height / 2
        img.setRGB(
            x,
            y,
            when {
                left && top -> 0xFF0000
                !left && top -> 0x00FF00
                left && !top -> 0x0000FF
                else -> 0xFFFFFF
            },
        )
    }
    val out = ByteArrayOutputStream()
    ImageIO.write(img, "jpg", out)
    return out.toByteArray()
}

/**
 * Spleiser en APP1/Exif-blokk med orienteringstaggen inn rett etter SOI i en ekte JPEG.
 * `ExifOrientationTest` bygger EXIF for hånd uten pikseldata, og duger ikke her: den blokka
 * dekoder ikke til noe bilde i det hele tatt. Denne varianten dekoder faktisk.
 */
internal fun withOrientation(plain: ByteArray, orientation: Int): ByteArray {
    val tiff = mutableListOf<Byte>()
    fun u16(v: Int) { tiff += (v ushr 8).toByte(); tiff += v.toByte() }
    fun u32(v: Int) {
        tiff += (v ushr 24).toByte(); tiff += (v ushr 16).toByte()
        tiff += (v ushr 8).toByte(); tiff += v.toByte()
    }
    tiff += 'M'.code.toByte(); tiff += 'M'.code.toByte()
    u16(42)
    u32(8)
    u16(1)
    u16(0x0112)
    u16(3)
    u32(1)
    u16(orientation); u16(0)
    u32(0)
    val app1Body = byteArrayOf(0x45, 0x78, 0x69, 0x66, 0, 0) + tiff.toByteArray()
    val segLen = app1Body.size + 2
    val app1 = byteArrayOf(0xFF.toByte(), 0xE1.toByte(), (segLen ushr 8).toByte(), segLen.toByte()) +
        app1Body

    // Rett etter SOI (de to første bytene) er en gyldig posisjon for APP1 uansett hva
    // ImageIO selv skrev der (typisk en JFIF/APP0) — leseren vår går sekvensielt gjennom
    // segmentene og bryr seg ikke om rekkefølgen.
    return plain.copyOfRange(0, 2) + app1 + plain.copyOfRange(2, plain.size)
}

/**
 * Dominerende kanal, ikke eksakt RGB: JPEG er tapsbasert, så en piksel som ble skrevet som ren
 * rød kommer ikke nødvendigvis tilbake som (255,0,0).
 */
internal fun dominantColor(rgb: Int): String {
    val r = (rgb shr 16) and 0xFF
    val g = (rgb shr 8) and 0xFF
    val b = rgb and 0xFF
    return when {
        r > 128 && g < 128 && b < 128 -> "red"
        r < 128 && g > 128 && b < 128 -> "green"
        r < 128 && g < 128 && b > 128 -> "blue"
        r > 128 && g > 128 && b > 128 -> "white"
        else -> "unknown($r,$g,$b)"
    }
}

/**
 * Leser fargen et stykke inn fra et hjørne av det dekodede bildet — via `toImageBitmap()`, ikke
 * `decoded.image` direkte. Det er `toImageBitmap()` (cachet `ImageBitmap`, bygget fra
 * `readPixels`-rasteret) brukeren faktisk ser; `decoded.image` er en annen Skia-sti
 * (`Image.makeFromBitmap` av samme raster). Å lese fra `decoded.image` her ville bevist
 * dimensjoner og hjørnefarger for en sti ingen visning bruker, uten å dekke at den viste stien
 * anvender EXIF-orienteringen likt.
 */
internal fun cornerColor(decoded: DecodedImage, fromRight: Boolean): String {
    val bitmap = decoded.toImageBitmap().asSkiaBitmap()
    val x = if (fromRight) decoded.width - 10 else 10
    return dominantColor(bitmap.getColor(x, 10))
}

/** Hjørnefarget PNG — samme kvadranter som [cornerJpeg], men tapsfritt og i en annen container. */
internal fun cornerPng(width: Int, height: Int): ByteArray {
    val img = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
    for (y in 0 until height) for (x in 0 until width) {
        val left = x < width / 2
        val top = y < height / 2
        img.setRGB(
            x,
            y,
            when {
                left && top -> 0xFF0000
                !left && top -> 0x00FF00
                left && !top -> 0x0000FF
                else -> 0xFFFFFF
            },
        )
    }
    val out = ByteArrayOutputStream()
    ImageIO.write(img, "png", out)
    return out.toByteArray()
}

/** TIFF-strukturen med bare orienteringstaggen i — det PNG-ens `eXIf` og WebP-ens `EXIF` bærer. */
internal fun orientationTiff(orientation: Int): ByteArray {
    val tiff = mutableListOf<Byte>()
    fun u16(v: Int) { tiff += (v ushr 8).toByte(); tiff += v.toByte() }
    fun u32(v: Int) {
        tiff += (v ushr 24).toByte(); tiff += (v ushr 16).toByte()
        tiff += (v ushr 8).toByte(); tiff += v.toByte()
    }
    tiff += 'M'.code.toByte(); tiff += 'M'.code.toByte()
    u16(42)
    u32(8)
    u16(1)
    u16(0x0112)
    u16(3)
    u32(1)
    u16(orientation); u16(0)
    u32(0)
    return tiff.toByteArray()
}

/**
 * Spleiser en ekte `eXIf`-chunk med orienteringstaggen inn i en PNG, rett etter IHDR.
 *
 * En ekte chunk og ikke en løsrevet blokk: lengde, type, data og CRC32 slik PNG-spesifikasjonen
 * krever, så fila fortsatt dekoder. En fikstur som ikke dekoder ville bare bevist at parseren
 * finner noe, ikke at rotasjonen faktisk skjer.
 */
internal fun pngWithOrientation(plain: ByteArray, orientation: Int): ByteArray {
    val data = orientationTiff(orientation)
    val type = "eXIf".toByteArray(Charsets.US_ASCII)
    val crc = java.util.zip.CRC32().apply { update(type); update(data) }.value.toInt()
    val length = data.size
    val chunk = byteArrayOf(
        (length ushr 24).toByte(), (length ushr 16).toByte(),
        (length ushr 8).toByte(), length.toByte(),
    ) + type + data + byteArrayOf(
        (crc ushr 24).toByte(), (crc ushr 16).toByte(), (crc ushr 8).toByte(), crc.toByte(),
    )
    // 8 byte signatur + IHDR (4 lengde + 4 type + 13 data + 4 crc) = 33.
    val insertAt = 33
    return plain.copyOfRange(0, insertAt) + chunk + plain.copyOfRange(insertAt, plain.size)
}

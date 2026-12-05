package no.stunor.origo.ui.components.image

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

/**
 * Testoppsett for Android-siden av bildekoden.
 *
 * Bevisst en KOPI av `test@jvm/PhotoTestFixtures.kt` og ikke en delt fil. De to kildesettene
 * deler ingen kode i denne verktøykjeden, og viktigere: fiksturene her må lages av noe ANNET enn
 * koden som testes. `ImageIO` og `java.awt` kjører på verts-JVM-en også under Robolectric, og er
 * uavhengige av `android.graphics` — så når en påstand om `BitmapFactory` går rød, er det
 * `BitmapFactory` som er feil, ikke fiksturet.
 */

/** Hvert kvadrant får sin egen farge, så vi kan se hvor hjørnene havner etter dekoding. */
internal fun cornerJpegBytes(width: Int, height: Int): ByteArray {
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

/** En PNG der venstre halvdel er ugjennomsiktig hvit og høyre halvdel er helt gjennomsiktig. */
internal fun halfTransparentPng(width: Int, height: Int): ByteArray {
    val img = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
    for (y in 0 until height) for (x in 0 until width) {
        img.setRGB(x, y, if (x < width / 2) 0xFFFFFFFF.toInt() else 0x00000000)
    }
    val out = ByteArrayOutputStream()
    ImageIO.write(img, "png", out)
    return out.toByteArray()
}

/**
 * Spleiser en APP1/Exif-blokk med orienteringstaggen inn rett etter SOI i en ekte JPEG, slik at
 * bytene både bærer taggen OG dekoder til et bilde.
 */
internal fun withOrientationTag(plain: ByteArray, orientation: Int): ByteArray {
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
    return plain.copyOfRange(0, 2) + app1 + plain.copyOfRange(2, plain.size)
}

/**
 * Dominerende kanal, ikke eksakt RGB: JPEG er tapsbasert, så en piksel som ble skrevet som ren
 * rød kommer ikke nødvendigvis tilbake som (255,0,0).
 */
internal fun dominantChannel(argb: Int): String {
    val r = (argb shr 16) and 0xFF
    val g = (argb shr 8) and 0xFF
    val b = argb and 0xFF
    return when {
        r > 128 && g < 128 && b < 128 -> "red"
        r < 128 && g > 128 && b < 128 -> "green"
        r < 128 && g < 128 && b > 128 -> "blue"
        r > 128 && g > 128 && b > 128 -> "white"
        r < 128 && g < 128 && b < 128 -> "black"
        else -> "unknown($r,$g,$b)"
    }
}

/** Leser hjørnefargen et stykke inn, via den bitmappen visningen faktisk deler. */
internal fun cornerChannel(image: DecodedImage, fromRight: Boolean): String {
    val x = if (fromRight) image.width - 10 else 10
    return dominantChannel(image.bitmap.getPixel(x, 10))
}

/** Om bytene bærer en APP1/Exif-blokk i det hele tatt. */
internal fun carriesExif(bytes: ByteArray): Boolean {
    var i = 2
    while (i + 3 < bytes.size) {
        if (bytes[i] != 0xFF.toByte()) return false
        val marker = bytes[i + 1].toInt() and 0xFF
        if (marker == 0xDA || marker == 0xD9) return false
        val length = ((bytes[i + 2].toInt() and 0xFF) shl 8) or (bytes[i + 3].toInt() and 0xFF)
        if (marker == 0xE1) return true
        i += 2 + length
    }
    return false
}

/** Dimensjonene til ferdige bytes, lest med ImageIO — altså ikke av koden som produserte dem. */
internal fun dimensionsOfBytes(bytes: ByteArray): Pair<Int, Int> {
    val img = ImageIO.read(bytes.inputStream()) ?: error("bytene dekoder ikke til et bilde")
    return img.width to img.height
}

/** Hjørnefarget PNG — samme kvadranter som [cornerJpegBytes], men tapsfritt og i en annen container. */
internal fun cornerPngBytes(width: Int, height: Int): ByteArray {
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

/**
 * Spleiser en ekte `eXIf`-chunk med orienteringstaggen inn i en PNG, rett etter IHDR — med lengde,
 * type, data og CRC32 slik spesifikasjonen krever, så fila fortsatt dekoder.
 */
internal fun pngWithOrientationTag(plain: ByteArray, orientation: Int): ByteArray {
    val tiff = mutableListOf<Byte>()
    fun u16(v: Int) { tiff += (v ushr 8).toByte(); tiff += v.toByte() }
    fun u32(v: Int) {
        tiff += (v ushr 24).toByte(); tiff += (v ushr 16).toByte()
        tiff += (v ushr 8).toByte(); tiff += v.toByte()
    }
    tiff += 'M'.code.toByte(); tiff += 'M'.code.toByte()
    u16(42); u32(8); u16(1); u16(0x0112); u16(3); u32(1); u16(orientation); u16(0); u32(0)

    val data = tiff.toByteArray()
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
    return plain.copyOfRange(0, 33) + chunk + plain.copyOfRange(33, plain.size)
}

package no.stunor.origo.ui.components

import androidx.compose.ui.graphics.asSkiaBitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

/**
 * [renderRoundFlag] as PNG bytes, or null when the country has no flag. The iOS organiser app turns them
 * into the image its SwiftUI screens show.
 */
fun roundFlagPng(countryCode: String, sizePx: Int): ByteArray? {
    val bitmap = renderRoundFlag(countryCode, sizePx)?.asSkiaBitmap() ?: return null
    val image = Image.makeFromBitmap(bitmap)
    try {
        return image.encodeToData(EncodedImageFormat.PNG)?.bytes
    } finally {
        image.close()
        bitmap.close()
    }
}

package no.stunor.origo.ui.components.image

import androidx.compose.runtime.Composable

/**
 * `image/png`, `image/jpeg` eller `image/webp`, eller null når [bytes] ikke er et slikt bilde. De første bytene
 * avgjør, for plattformenes egen mening om filtypen er ofte tom eller feil. HEIC er ikke med: ingenting utenfor
 * Apples plattformer kan vise det, og bildebiblioteket på iOS gir uansett PNG eller JPEG.
 */
fun imageMimeType(bytes: ByteArray): String? {
    fun starts(offset: Int, vararg expected: Int) =
        bytes.size >= offset + expected.size && expected.indices.all { bytes[offset + it].toInt() and 0xFF == expected[it] }
    return when {
        starts(0, 0x89, 0x50, 0x4E, 0x47) -> "image/png"
        starts(0, 0xFF, 0xD8, 0xFF) -> "image/jpeg"
        starts(0, 0x52, 0x49, 0x46, 0x46) && starts(8, 0x57, 0x45, 0x42, 0x50) -> "image/webp"
        else -> null
    }
}

internal fun imageOrNull(bytes: ByteArray?): ByteArray? = bytes?.takeIf { imageMimeType(it) != null }

/** Hvor [rememberImagePicker] leter. Bare iOS skiller mellom de to; de andre har én velger som når begge. */
enum class ImagePickerSource {
    /** Filer: riktig for en logo, som noen har lastet ned. */
    Document,

    /** Bildebiblioteket: riktig for et profilbilde. */
    PhotoLibrary,
}

/**
 * Åpner plattformens bildevelger. [onImagePicked] får bytene til et PNG-, JPEG- eller WebP-bilde ([imageMimeType]),
 * og [onError] kalles både for en fil som ikke kunne leses og en som ikke er et slikt bilde. Avbryter brukeren,
 * skjer ingenting. En composable, fordi Android må registrere velgeren i komposisjonen.
 */
@Composable
expect fun rememberImagePicker(
    onImagePicked: (ByteArray) -> Unit,
    onError: () -> Unit,
    source: ImagePickerSource = ImagePickerSource.Document,
): () -> Unit

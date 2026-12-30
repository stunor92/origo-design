package no.stunor.origo.ui.components.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface ImagePickResult {
    class Success(val image: ByteArray) : ImagePickResult
    data object Cancelled : ImagePickResult
    data object Failed : ImagePickResult
}

/** Filvelgeren til systemet. Desktop har ikke noe bildebibliotek, så `source` betyr ingenting her. */
@Composable
actual fun rememberImagePicker(
    onImagePicked: (ByteArray) -> Unit,
    onError: () -> Unit,
    source: ImagePickerSource,
): () -> Unit {
    val scope = rememberCoroutineScope()
    return remember(onImagePicked, onError) {
        {
            scope.launch {
                when (val result = withContext(Dispatchers.IO) { chooseAndReadImage() }) {
                    is ImagePickResult.Success -> onImagePicked(result.image)
                    ImagePickResult.Failed -> onError()
                    ImagePickResult.Cancelled -> Unit
                }
            }
        }
    }
}

private fun chooseAndReadImage(): ImagePickResult {
    val dialog = FileDialog(null as Frame?, "", FileDialog.LOAD)
    // Endelsen filtrerer bare hva dialogen VISER. Om fila faktisk er et bilde avgjøres av bytene.
    dialog.setFilenameFilter { _, name -> hasImageExtension(name) }
    dialog.isVisible = true

    val fileName = dialog.file ?: return ImagePickResult.Cancelled
    val file = File(dialog.directory, fileName)

    val bytes = runCatching { file.readBytes() }.getOrNull()
    return imageOrNull(bytes)
        ?.let { ImagePickResult.Success(it) }
        ?: ImagePickResult.Failed
}

private fun hasImageExtension(name: String): Boolean =
    name.endsWith(".png", ignoreCase = true) ||
        name.endsWith(".jpg", ignoreCase = true) ||
        name.endsWith(".jpeg", ignoreCase = true) ||
        name.endsWith(".webp", ignoreCase = true)

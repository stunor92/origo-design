package no.stunor.origo.ui.components.image

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberImagePicker(
    onImagePicked: (ByteArray) -> Unit,
    onError: () -> Unit,
    source: ImagePickerSource,
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()
        // Typen leses av bytene og ikke av contentResolver.getType(): enkelte dokumentleverandører
        // svarer application/octet-stream på en helt vanlig PNG.
        val image = imageOrNull(bytes)
        if (image == null) onError() else onImagePicked(image)
    }

    // «image/*» og ikke bare de tre vi tar imot: en fil leverandøren oppgir feil type for skal
    // kunne velges, og så avvises på innholdet med en beskjed som stemmer.
    return remember(launcher) { { launcher.launch(arrayOf("image/*")) } }
}

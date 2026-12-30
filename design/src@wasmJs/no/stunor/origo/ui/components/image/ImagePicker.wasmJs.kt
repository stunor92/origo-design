package no.stunor.origo.ui.components.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.js.ExperimentalWasmJsInterop

@OptIn(ExperimentalWasmJsInterop::class)
@Composable
actual fun rememberImagePicker(
    onImagePicked: (ByteArray) -> Unit,
    onError: () -> Unit,
    source: ImagePickerSource,
): () -> Unit = remember(onImagePicked, onError) {
    {
        openImageFilePicker(
            { base64 -> handleBase64(base64, onImagePicked, onError) },
            { reason ->
                println("Bildevelger: klarte ikke lese fila — $reason")
                onError()
            },
        )
    }
}

/**
 * Bildet kommer som base64, for `@JsFun` kan ikke sende en `ByteArray` over grensen. Bytene avgjør typen, ikke den
 * fila påstår å ha ([imageOrNull]).
 */
@OptIn(ExperimentalEncodingApi::class)
private fun handleBase64(
    base64: String,
    onImagePicked: (ByteArray) -> Unit,
    onError: () -> Unit,
) {
    val bytes = runCatching { Base64.decode(base64) }
        .onFailure { println("Bildevelger: klarte ikke dekode fila (${it.message})") }
        .getOrNull()
    val image = imageOrNull(bytes)
    if (image == null) {
        println("Bildevelger: fila er ikke et PNG-, JPEG- eller WebP-bilde (${bytes?.size ?: 0} B)")
        onError()
    } else {
        onImagePicked(image)
    }
}

/**
 * `file.arrayBuffer()` og ikke `FileReader`, som feiler for enkelte filer. Kodingen til base64 går i biter, for
 * `String.fromCharCode` tar et begrenset antall argumenter.
 */
@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """
(onBase64, onError) => {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'image/png,image/jpeg,image/webp,.png,.jpg,.jpeg,.webp';
    input.style.display = 'none';
    input.onchange = () => {
        const file = input.files && input.files[0];
        if (!file) {
            input.remove();
            return;
        }
        file.arrayBuffer()
            .then((buffer) => {
                const bytes = new Uint8Array(buffer);
                let binary = '';
                const chunkSize = 0x8000;
                for (let i = 0; i < bytes.length; i += chunkSize) {
                    binary += String.fromCharCode.apply(null, bytes.subarray(i, i + chunkSize));
                }
                onBase64(btoa(binary));
            })
            .catch((err) => { if (onError) onError(String(err)); })
            .finally(() => input.remove());
    };
    document.body.appendChild(input);
    input.click();
}
"""
)
private external fun openImageFilePicker(
    onBase64: (String) -> Unit,
    onError: (String) -> Unit,
)

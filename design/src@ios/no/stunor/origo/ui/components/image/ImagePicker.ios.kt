package no.stunor.origo.ui.components.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIModalPresentationFormSheet
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.UniformTypeIdentifiers.UTTypeJPEG
import platform.UniformTypeIdentifiers.UTTypePNG
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy

/**
 * Filer ([UIDocumentPickerViewController]) eller bildebiblioteket ([PHPickerViewController]), etter [source].
 *
 * Delegatene er keyet på [Unit]: velgeren holder dem bare svakt, så en ny instans ved en rekomposisjon mens velgeren
 * er åpen, ville gjort at det valgte bildet ble borte. [rememberUpdatedState] holder callbackene ferske.
 */
@Composable
actual fun rememberImagePicker(
    onImagePicked: (ByteArray) -> Unit,
    onError: () -> Unit,
    source: ImagePickerSource,
): () -> Unit {
    val presenter = LocalUIViewController.current
    val currentOnImagePicked = rememberUpdatedState(onImagePicked)
    val currentOnError = rememberUpdatedState(onError)
    val photoLibraryDelegate = remember(Unit) {
        PhotoLibraryPickerDelegate(
            onImagePicked = { currentOnImagePicked.value(it) },
            onError = { currentOnError.value() },
        )
    }

    val documentDelegate = remember(Unit) {
        ImageDocumentPickerDelegate(
            onImagePicked = { currentOnImagePicked.value(it) },
            onError = { currentOnError.value() },
        )
    }

    return remember(presenter, documentDelegate, photoLibraryDelegate, source) {
        {
            when (source) {
                ImagePickerSource.Document -> {
                    // Velgeren viser alle bilder, og bytene avgjør hvilke vi tar imot.
                    val picker = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeImage), asCopy = true)
                    picker.delegate = documentDelegate
                    picker.modalPresentationStyle = UIModalPresentationFormSheet
                    presenter.presentViewController(picker, animated = true, completion = null)
                }

                ImagePickerSource.PhotoLibrary -> {
                    val configuration = PHPickerConfiguration().apply {
                        filter = PHPickerFilter.imagesFilter()
                        selectionLimit = 1L
                    }
                    val picker = PHPickerViewController(configuration = configuration)
                    picker.delegate = photoLibraryDelegate
                    presenter.presentViewController(picker, animated = true, completion = null)
                }
            }
        }
    }
}

private class ImageDocumentPickerDelegate(
    private val onImagePicked: (ByteArray) -> Unit,
    private val onError: () -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>,
    ) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL ?: run {
            onError()
            return
        }

        val accessed = url.startAccessingSecurityScopedResource()
        try {
            // NSFileManager og ikke NSData.dataWithContentsOfURL: `contentsAtPath` er en vanlig
            // instansmetode, mens klassemetodene på NSData ligger i en kategori og må importeres
            // hver for seg. Med `asCopy = true` over peker uansett url-en på en kopi appen eier.
            val bytes = url.path?.let { NSFileManager.defaultManager.contentsAtPath(it) }?.toByteArray()
            // Bytene avgjør typen, ikke endelsen: en logo lagret uten endelse er fortsatt en PNG.
            val image = imageOrNull(bytes)
            if (image == null) onError() else onImagePicked(image)
        } finally {
            if (accessed) {
                url.stopAccessingSecurityScopedResource()
            }
        }
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        // Avbrudd er ikke en feil. Ingenting skal skje, og ingen melding skal vises.
    }
}

/**
 * PHPickerViewController leverer resultatet gjennom en `NSItemProvider`, ikke en fil-URL —
 * bildet kan ligge i iCloud og må lastes ned først, og originalen kan være heic.
 *
 * Løsningen er å BE om en type provideren ikke nødvendigvis har: `loadDataRepresentation` for
 * `public.png` (eller `public.jpeg` som reserve) utløser Photos-rammeverkets egen
 * on-the-fly-konvertering når originalen er noe annet — det er dette som gjør at heic
 * også virker, uten at appen selv må dekode eller re-enkode noe.
 * `hasItemConformingToTypeIdentifier` avgjør hvilken av de to vi ber om, siden ikke alle
 * originaler støtter PNG-transkodering.
 *
 * Fullføringen kommer på Photos-rammeverkets egen kø, ikke hovedkøen, så den hopper eksplisitt
 * tilbake til `dispatch_get_main_queue()` før den kaller [onImagePicked]/[onError] — begge ender
 * opp i Compose-tilstand, og det er ikke trygt fra en bakgrunnskø.
 */
private class PhotoLibraryPickerDelegate(
    private val onImagePicked: (ByteArray) -> Unit,
    private val onError: () -> Unit,
) : NSObject(), PHPickerViewControllerDelegateProtocol {
    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        // Velgeren dismisser ikke seg selv - det er delegatens jobb.
        picker.dismissViewControllerAnimated(true, completion = null)

        val result = didFinishPicking.firstOrNull() as? PHPickerResult ?: run {
            // Tom liste er brukeren som avbrøt — ikke en feil, samme regel som for dokumentleseren.
            return
        }
        val provider = result.itemProvider

        val typeIdentifier = when {
            provider.hasItemConformingToTypeIdentifier(UTTypePNG.identifier) -> UTTypePNG.identifier
            provider.hasItemConformingToTypeIdentifier(UTTypeJPEG.identifier) -> UTTypeJPEG.identifier
            else -> null
        }
        if (typeIdentifier == null) {
            dispatch_async(dispatch_get_main_queue()) { onError() }
            return
        }

        provider.loadDataRepresentationForTypeIdentifier(typeIdentifier) { data, _ ->
            val image = imageOrNull(data?.toByteArray())
            dispatch_async(dispatch_get_main_queue()) {
                if (image == null) onError() else onImagePicked(image)
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    if (size == 0) return ByteArray(0)
    val out = ByteArray(size)
    out.usePinned { pinned ->
        memcpy(pinned.addressOf(0), this@toByteArray.bytes, this@toByteArray.length.convert())
    }
    return out
}

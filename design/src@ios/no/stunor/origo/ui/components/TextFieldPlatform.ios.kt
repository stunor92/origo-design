package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PlatformImeOptions
import platform.UIKit.UITextContentTypeOneTimeCode

@Composable
actual fun textFieldSizeModifier(): Modifier = Modifier

@OptIn(ExperimentalComposeUiApi::class)
internal actual val NativeTextInputOptions: PlatformImeOptions? = PlatformImeOptions {
    usingNativeTextInput(true)
}

@OptIn(ExperimentalComposeUiApi::class)
internal actual val OneTimeCodeTextInputOptions: PlatformImeOptions? = PlatformImeOptions {
    usingNativeTextInput(true)
    textContentType(UITextContentTypeOneTimeCode)
}

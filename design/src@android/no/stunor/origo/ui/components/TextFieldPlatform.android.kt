package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PlatformImeOptions

@Composable
actual fun textFieldSizeModifier(): Modifier = Modifier

internal actual val NativeTextInputOptions: PlatformImeOptions? = null

internal actual val OneTimeCodeTextInputOptions: PlatformImeOptions? = null

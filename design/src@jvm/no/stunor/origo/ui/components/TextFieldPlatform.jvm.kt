package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.unit.dp

@Composable
actual fun textFieldSizeModifier(): Modifier = Modifier.heightIn(max = 48.dp)

internal actual val NativeTextInputOptions: PlatformImeOptions? = null

internal actual val OneTimeCodeTextInputOptions: PlatformImeOptions? = null

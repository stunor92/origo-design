package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable

/** Desktop has no shared reduced-motion setting, so motion is always allowed. */
@Composable
actual fun rememberReducedMotion(): Boolean = false

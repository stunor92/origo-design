package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable

/**
 * No-op boundary on desktop. Route-level Escape/back behaviour is owned by the
 * desktop application shell, not by shared screens.
 */
@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Desktop: no-op
}

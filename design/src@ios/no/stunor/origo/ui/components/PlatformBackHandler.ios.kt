package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS: back navigation handled natively via NavigationStack / swipe gesture
}

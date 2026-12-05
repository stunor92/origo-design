package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable

/**
 * True when the user has asked the system for less motion. Animations that only decorate
 * (illustrations that loop) stay still when this is true.
 */
@Composable
expect fun rememberReducedMotion(): Boolean

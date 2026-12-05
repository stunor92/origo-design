package no.stunor.origo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
expect fun Modifier.screenScrollableContainer(): Modifier

/**
 * Bottom clearance for screens that own their scrolling and so cannot use
 * [screenScrollableContainer] — pass it as a `LazyColumn` `contentPadding` to scroll the trailing rows
 * clear of whatever overlays the bottom of the window. On iOS that is the floating tab bar the SwiftUI
 * shell lays over the Compose surface; on web it is the browser safe area. Zero on Android and desktop,
 * which reserve that space in their own scaffolds.
 */
@Composable
expect fun screenBottomInset(): Dp

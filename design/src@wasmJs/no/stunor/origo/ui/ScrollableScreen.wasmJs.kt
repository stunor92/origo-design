package no.stunor.origo.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Breathing room below the last row, on top of whatever the browser overlays.
private val WebBottomScrollInset = 24.dp

@Composable
actual fun Modifier.screenScrollableContainer(): Modifier {
    val safeArea = rememberSafeAreaInsets()
    // Padding sits inside the scroll container, so this is trailing content
    // padding: the last row can still be scrolled up clear of the browser
    // toolbar, and the page keeps painting behind it.
    return fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(
            start = safeArea.left,
            end = safeArea.right,
            bottom = WebBottomScrollInset + safeArea.bottom,
        )
}

@Composable
actual fun screenBottomInset(): Dp = rememberSafeAreaInsets().bottom

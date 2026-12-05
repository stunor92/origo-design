package no.stunor.origo.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Apple shell strategy: the SwiftUI shell lets Compose run edge to edge under the floating tab bar
// (`ignoresSafeArea(.container, edges: .bottom)`), so every scrolling screen has to carry enough
// bottom inset for its trailing content to scroll clear of that tab chrome.
private val IosBottomScrollInset = 96.dp

@Composable
actual fun Modifier.screenScrollableContainer(): Modifier =
    fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(bottom = IosBottomScrollInset)

@Composable
actual fun screenBottomInset(): Dp = IosBottomScrollInset

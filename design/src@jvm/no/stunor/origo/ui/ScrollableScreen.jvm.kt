package no.stunor.origo.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
actual fun Modifier.screenScrollableContainer(): Modifier =
    fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)

@Composable
actual fun screenBottomInset(): Dp = 0.dp

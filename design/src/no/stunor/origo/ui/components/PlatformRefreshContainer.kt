package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable

@Composable
expect fun PlatformRefreshContainer(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    content: @Composable () -> Unit,
)


package no.stunor.origo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_ok
import origo.design.generated.resources.admin_save_error

/**
 * Surfaces a failed write so the operator isn't left staring at a dismissed form. The message is a
 * parameter because the screens legitimately say different things — a failed entry edit and a dropped
 * eScan link are not the same problem — while the structure and the action label live here.
 */
@Composable
fun SaveErrorBanner(
    onDismiss: () -> Unit,
    message: String = stringResource(Res.string.admin_save_error),
    modifier: Modifier = Modifier,
) {
    ErrorActionBanner(
        message = message,
        actionLabel = stringResource(Res.string.admin_ok),
        onAction = onDismiss,
        modifier = modifier.testTag("saveErrorBanner"),
    )
}

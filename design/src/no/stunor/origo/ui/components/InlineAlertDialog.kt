package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * En [AlertDialog] med et lite skjema i — som tegnes på stedet inne i et ark som allerede er en ramme
 * ([LocalInlineFormContainer], iOS-appens native ark med «Lukk» i tittellinja). Der står tittelen,
 * innholdet og bekreft-knappen rett i arket, og avbryt-knappen er borte: arkets «Lukk» er veien ut.
 * [keepDismissInSheet] beholder avbryt-sporet i arket også (foran bekreft-knappen), for dialoger der det
 * er et ekte valg og ikke bare «lukk». Uten en slik ramme er det en vanlig dialog. En dialog uten tittel
 * sender `title = null`, som [AlertDialog] selv.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InlineAlertDialog(
    onDismissRequest: () -> Unit,
    title: (@Composable () -> Unit)?,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    keepDismissInSheet: Boolean = false,
) {
    if (LocalInlineFormContainer.current) {
        Column(
            modifier = modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (title != null) ProvideTextStyle(MaterialTheme.typography.titleLarge) { title() }
            text()
            if (keepDismissInSheet) {
                // Avbryt-sporet er et ekte valg (ikke bare «lukk»), så det blir stående; flere knapper
                // flyter heller over flere linjer enn å presses ut av arket.
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                ) {
                    dismissButton?.invoke()
                    confirmButton()
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { confirmButton() }
            }
        }
        return
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    )
}

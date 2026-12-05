package no.stunor.origo.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_cancel

/**
 * Den enkleste velgeren: en tittel, én rad per valg, og avbryt. Flyttet hit fra arrangørmodulen
 * da lisensoversikten (#145) trengte den i begge produktlinjene; [optionTag] fordi Compose-tester
 * finner et valg på testTag, aldri på den maskinavhengige teksten.
 */
@Composable
fun <T> PickerDialog(
    title: String,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    optionTag: ((T) -> String)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.admin_cancel)) } },
        title = { Text(title) },
        text = {
            Column {
                options.forEach { option ->
                    Text(
                        text = optionLabel(option),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(optionTag?.let { tag -> Modifier.testTag(tag(option)) } ?: Modifier)
                            .clickable { onSelect(option); onDismiss() }
                            .padding(vertical = 12.dp),
                    )
                }
            }
        },
    )
}

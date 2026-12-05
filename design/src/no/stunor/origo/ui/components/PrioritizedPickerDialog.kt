package no.stunor.origo.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_cancel

@Composable
fun <T> PrioritizedPickerDialog(
    title: String,
    options: List<T>,
    priorityOptions: List<T>,
    priorityHeader: String,
    allHeader: String,
    optionKey: (T) -> Any,
    optionMatchesQuery: (T, String) -> Boolean,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    clearRow: (@Composable (() -> Unit))? = null,
    optionContent: @Composable (T) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val priorityKeys = remember(priorityOptions) { priorityOptions.map(optionKey).toSet() }
    val filteredPriority = remember(priorityOptions, query) {
        priorityOptions.filter { query.isBlank() || optionMatchesQuery(it, query) }
    }
    val filteredRest = remember(options, priorityKeys, query) {
        options
            .filter { optionKey(it) !in priorityKeys }
            .filter { query.isBlank() || optionMatchesQuery(it, query) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.admin_cancel)) } },
        title = { Text(title) },
        text = {
            Column(modifier = modifier) {
                PlatformSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = title,
                )
                LazyColumn {
                    clearRow?.let { row ->
                        item { row() }
                    }
                    if (filteredPriority.isNotEmpty()) {
                        item { PickerSectionHeader(priorityHeader) }
                        items(filteredPriority, key = { optionKey(it) }) { option ->
                            PickerOptionRow(
                                onClick = { onSelect(option); onDismiss() },
                                content = { optionContent(option) },
                            )
                        }
                    }
                    if (filteredRest.isNotEmpty()) {
                        item { PickerSectionHeader(allHeader) }
                        items(filteredRest, key = { optionKey(it) }) { option ->
                            PickerOptionRow(
                                onClick = { onSelect(option); onDismiss() },
                                content = { optionContent(option) },
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun PickerSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun PickerOptionRow(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        content = { content() },
    )
}

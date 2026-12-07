package no.stunor.origo.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_ok
import origo.design.generated.resources.picker_clear_selection

/** Testtag på OK i [MultiPickerDialog]. */
const val MULTI_PICKER_OK_TAG = "multi-picker-ok"

/**
 * Flervalg i en dialog. [optionMatchesQuery] legger et søkefelt over lista, for lange lister, og
 * [onClear] en «Nullstill»-knapp ved siden av OK, for en velger der ingen valgte betyr noe eget (alle
 * klasser når ingen er valgt).
 */
@Composable
fun <T> MultiPickerDialog(
    title: String,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    isSelected: (T) -> Boolean,
    onToggle: (T) -> Unit,
    onDismiss: () -> Unit,
    optionKey: (T) -> Any = { it.toString() },
    optionMatchesQuery: ((T, String) -> Boolean)? = null,
    onClear: (() -> Unit)? = null,
    optionTag: ((T) -> String)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag(MULTI_PICKER_OK_TAG)) {
                Text(stringResource(Res.string.admin_ok))
            }
        },
        dismissButton = onClear?.let { clear ->
            { TextButton(onClick = clear) { Text(stringResource(Res.string.picker_clear_selection)) } }
        },
        title = { Text(title) },
        text = {
            MultiPickerList(
                options = options,
                optionLabel = optionLabel,
                isSelected = isSelected,
                onToggle = onToggle,
                searchPlaceholder = title,
                optionKey = optionKey,
                optionMatchesQuery = optionMatchesQuery,
                optionTag = optionTag,
            )
        },
    )
}

/**
 * Avkrysningslista i [MultiPickerDialog], med søkefeltet over når [optionMatchesQuery] er gitt. Brukes
 * også alene, på en side som viser valgene i stedet for en dialog.
 */
@Composable
fun <T> MultiPickerList(
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    isSelected: (T) -> Boolean,
    onToggle: (T) -> Unit,
    searchPlaceholder: String,
    modifier: Modifier = Modifier,
    optionKey: (T) -> Any = { it.toString() },
    optionMatchesQuery: ((T, String) -> Boolean)? = null,
    optionTag: ((T) -> String)? = null,
) {
    var query by remember { mutableStateOf("") }
    val shown = remember(options, query, optionMatchesQuery) {
        if (optionMatchesQuery == null || query.isBlank()) options else options.filter { optionMatchesQuery(it, query.trim()) }
    }
    Column(modifier = modifier) {
        if (optionMatchesQuery != null) {
            PlatformSearchBar(query = query, onQueryChange = { query = it }, placeholder = searchPlaceholder)
        }
        LazyColumn {
            items(shown, key = optionKey) { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(option) }
                        .padding(vertical = 8.dp)
                        .then(optionTag?.let { Modifier.testTag(it(option)) } ?: Modifier),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = isSelected(option), onCheckedChange = { onToggle(option) })
                    Text(optionLabel(option), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

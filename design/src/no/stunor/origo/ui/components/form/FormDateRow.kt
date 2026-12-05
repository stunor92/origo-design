package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import no.stunor.origo.ui.toLocalizedShortDateWithYearText
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_cancel
import origo.design.generated.resources.confirm
import origo.design.generated.resources.form_date_clear
import kotlin.time.Instant
import androidx.compose.material3.DatePickerDialog as Material3DatePickerDialog

/**
 * En ren dato i et skjema: raden viser verdien og åpner velgeren, og [allowClear] gir en knapp som
 * tømmer den. [placeholder] er det som står når verdien er tom — «Ingen sluttdato», og ikke en
 * strek, fordi en tom dato her BETYR noe.
 *
 * Skilt fra arrangørappens `DateTimePickerDialog`, som løser et annet problem (dato *og*
 * klokkeslett for et løpstidspunkt, med `Instant` som type). Å slå dem sammen ville gitt én
 * komponent med to moduser.
 */
@Composable
fun FormDateRow(
    label: String,
    value: LocalDate?,
    placeholder: String,
    onValueChange: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    allowClear: Boolean = false,
    divider: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    FormDisclosureRow(
        label = label,
        value = value?.toLocalizedShortDateWithYearText() ?: placeholder,
        divider = divider,
        modifier = modifier,
        onClick = { open = true },
    )
    if (open) {
        DatePickerDialog(
            initial = value,
            allowClear = allowClear,
            onConfirm = { onValueChange(it); open = false },
            onDismiss = { open = false },
        )
    }
}

/**
 * Material3-velgeren regner i millisekunder tolket som UTC, mens verdien her er en dato uten sone.
 * Begge veier går derfor gjennom [TimeZone.UTC] — datoen skal aldri innom enhetens sone, ellers
 * ville en bruker vest for Greenwich fått dagen før tilbake.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    initial: LocalDate?,
    allowClear: Boolean,
    onConfirm: (LocalDate?) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds(),
    )
    Material3DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onConfirm(
                            Instant.fromEpochMilliseconds(millis)
                                .toLocalDateTime(TimeZone.UTC).date,
                        )
                    }
                },
                enabled = state.selectedDateMillis != null,
            ) { Text(stringResource(Res.string.confirm)) }
        },
        dismissButton = {
            Column {
                if (allowClear) {
                    TextButton(onClick = { onConfirm(null) }) { Text(stringResource(Res.string.form_date_clear)) }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(Res.string.admin_cancel)) }
            }
        },
    ) {
        DatePicker(state = state)
    }
}

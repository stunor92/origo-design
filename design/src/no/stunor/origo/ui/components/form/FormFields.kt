package no.stunor.origo.ui.components.form

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import no.stunor.origo.ui.components.AppBasicTextField
import no.stunor.origo.ui.components.ColorPickerDialog
import no.stunor.origo.ui.components.SelectMenu
import no.stunor.origo.ui.components.SelectorOption
import no.stunor.origo.ui.display.parseBrandColor
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_cancel
import origo.design.generated.resources.admin_ok
import origo.design.generated.resources.form_clear_field

/**
 * Read-only key/value row. Tappable (with chevron) when [onClick] is set. A value too long to share
 * the line falls onto its own line below the label — see [FormLabelValue].
 */
@Composable
fun FormValueRow(
    label: String,
    value: String?,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    onClick: (() -> Unit)? = null,
    // Optional tag/modifier for the value text itself, distinct from [modifier] (which
    // sits on the whole row). Lets a caller assert on the CURRENT value of an editable field
    // without also matching the row's own testTag — e.g. a compose test confirming a value
    // changed after a choice, not just that the row exists.
    valueModifier: Modifier = Modifier,
) {
    FormRow(
        modifier = modifier,
        onClick = onClick,
        showChevron = onClick != null,
        divider = divider,
    ) {
        FormLabelValue(label = label, value = value, valueModifier = valueModifier)
    }
}

/**
 * Testtag on the button that empties a [FormTextRow]. A screen can hold several, so tests match all
 * nodes with the tag rather than expecting one.
 */
const val FORM_CLEAR_FIELD_TAG = "form-clear-field"

/**
 * The keyboard a plain text row asks for: sentence case and a Done key — what a native iOS text
 * field does with no configuration at all. A row that only ever takes digits should never open the
 * full alphabetic keyboard, so it passes [FormNumberKeyboard] or [FormDecimalKeyboard] instead.
 */
val FormTextKeyboard: KeyboardOptions = KeyboardOptions(
    capitalization = KeyboardCapitalization.Sentences,
    imeAction = ImeAction.Done,
)

/** The keyboard for a name — every word capitalised, the way iOS fills in a contact. */
val FormNameKeyboard: KeyboardOptions = KeyboardOptions(
    capitalization = KeyboardCapitalization.Words,
    imeAction = ImeAction.Done,
)

/**
 * The keyboard for a secret — an API key, a token. No autocapitalisation: the first character is
 * part of the secret, not the start of a sentence.
 */
val FormSecretKeyboard: KeyboardOptions = KeyboardOptions(
    capitalization = KeyboardCapitalization.None,
    imeAction = ImeAction.Done,
)

/** The keyboard for a whole number: ages, birth years, bibs, chip numbers, counts, seconds. */
val FormNumberKeyboard: KeyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Number,
    imeAction = ImeAction.Done,
)

/**
 * The keyboard for a number that may carry decimals — amounts, course lengths, percentages. iOS
 * gives this pad the separator of the user's own locale, which is a comma in the Nordic locales,
 * so whatever parses the text has to accept both — see `toDoubleInput` in `NumberInput.kt`.
 */
val FormDecimalKeyboard: KeyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Decimal,
    imeAction = ImeAction.Done,
)

/**
 * Editable text row: label left, right-aligned inline field, with [trailing] rendering a small marker
 * after the field and outside the input. [fieldModifier] lands on the input rather than the row, so a
 * caller can tag the field without also matching the row, and [enabled]/[visualTransformation] exist
 * for secret entry — a key is masked while typed and locks while the save is in flight.
 *
 * Two details are here for the sake of a finger rather than a mouse. The input owns the row's full
 * [FormRowMinHeight] instead of just its line of text, so a tap lands where it was aimed — placing
 * the caret between two letters of a name used to mean hitting a 24 dp-tall strip. And while the
 * field holds focus it offers the clear button iOS puts in its own text fields, so fixing a typo
 * does not have to mean backspacing past letters too small to count; pass `showClearButton = false`
 * where a row cannot spare the width.
 *
 * [singleLine] keeps the field to one line that scrolls sideways, which is right for a name or a
 * number. A list someone has to read back — the control codes of a course — passes `false`: the text
 * wraps and the row grows, instead of scrolling its first entries out of sight.
 */
@Composable
fun FormTextRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    divider: Boolean = true,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = FormTextKeyboard,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    showClearButton: Boolean = true,
    fieldModifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    /** Står foran etiketten, som [FormRow]s `leading` (Gaflings nummermønster foran varianten). */
    leading: (@Composable () -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    val clearVisible = showClearButton && focused && enabled && value.isNotEmpty()

    // The row keeps no padding of its own: the field has to reach the row's edges to be worth its
    // height. The label carries the padding instead, so a label that wraps still breathes.
    FormRow(modifier = modifier, divider = divider, verticalPadding = 0.dp, leading = leading, trailing = trailing) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(vertical = FormRowVerticalPadding),
        )
        // AppBasicTextField og ikke BasicTextField: teksten står høyrejustert i et felt som fyller
        // raden, så fingeren treffer nesten alltid tomrommet til venstre for den — og der la Compose
        // markøren, foran teksten. Se [AppBasicTextField].
        AppBasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            // Done closes the keyboard AND drops the caret: leaving the field focused behind a
            // dismissed keyboard is the state that makes a form feel like it is still holding on.
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            visualTransformation = visualTransformation,
            modifier = fieldModifier
                .weight(1f)
                .padding(start = 12.dp)
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.isFocused },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = FormRowMinHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            // Wrapped lines get the label's breathing room, so they do not touch the
                            // divider. Around the text only, not the clear button: around the whole row
                            // the button, already a row tall, made it 22 dp taller while the field had
                            // focus — and a click right after typing landed beside the button it aimed
                            // at once the row shrank under it (#1379).
                            .padding(vertical = if (singleLine) 0.dp else FormRowVerticalPadding),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.End),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        inner()
                    }
                    if (clearVisible) {
                        ClearFieldButton(
                            onClick = {
                                onValueChange("")
                                // Clicking the button is a click on something focusable, which on a
                                // pointer platform would hand focus over and close the keyboard mid-edit.
                                focusRequester.requestFocus()
                            },
                        )
                    }
                }
            },
        )
    }
}

/**
 * The clear affordance inside a field — 32 x [FormRowMinHeight] of touch. The same ✕ empties a focused
 * [FormTextRow], a search ([FormSearchField], [no.stunor.origo.ui.components.PlatformSearchBar]) and a
 * choice ([FormChosenRow]), so «empty this» looks the same wherever it is.
 */
@Composable
internal fun ClearFieldButton(
    onClick: () -> Unit,
    contentDescription: String = stringResource(Res.string.form_clear_field),
    testTag: String = FORM_CLEAR_FIELD_TAG,
) {
    Box(
        modifier = Modifier
            .height(FormRowMinHeight)
            .width(32.dp)
            .testTag(testTag)
            // clickable gjør boksen fokuserbar. Uten dette tar et trykk fokus fra tekstfeltet
            // allerede på trykk-ned, knappen vises bare mens feltet har fokus, og den forsvinner
            // dermed ut av komposisjonen før trykket slippes: gestusen avbrytes og onClick skjer
            // aldri. Feltet ble ikke tømt, og fokuset gikk uansett tapt.
            .focusProperties { canFocus = false }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = OrigoIcons.Clear,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * Toggle row using a themed Material Switch. [enabled] = false dims the switch and blocks clicks.
 * [supportingText] is a short line under the label that says what the answer does.
 */
@Composable
fun FormToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    enabled: Boolean = true,
    supportingText: String? = null,
    /** Et symbol foran teksten — parkering i påmeldingen. */
    leading: (@Composable () -> Unit)? = null,
) {
    FormRow(
        modifier = modifier,
        divider = divider,
        leading = leading,
        trailing = {
            FormSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
    ) {
        if (supportingText == null) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        } else {
            Column {
                Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag(FORM_TOGGLE_SUPPORTING_TAG),
                )
            }
        }
    }
}

/** Testtag on [FormToggleRow]'s supporting line. */
const val FORM_TOGGLE_SUPPORTING_TAG = "form-toggle-supporting"

/**
 * Rad med et valg bak en nedtrekksmeny: etiketten til venstre, verdien og en pil til høyre.
 * Standardraden for «denne innstillingen har to eller flere svar» — den avrundede segmentpillen
 * ([no.stunor.origo.ui.components.OptionSelector] i `Segmented`) er dagvelgeren og betyr «bytt dag».
 *
 * [placeholder] står i verdiens plass når ingen av [options] er valgt, slik at en blandet tilstand
 * fortsatt har en meny å gå ut av.
 */
@Composable
fun <T> FormSelectRow(
    label: String,
    options: List<SelectorOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    placeholder: String? = null,
    enabled: Boolean = true,
) {
    // Raden holder ingen egen luft: menyankeret eier høyden sin for å være verdt å trykke på.
    FormRow(
        modifier = modifier,
        divider = divider,
        verticalPadding = 0.dp,
    ) {
        LabelAndMenuLayout(
            label = {
                Text(
                    label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = FormRowVerticalPadding),
                )
            },
            menu = {
                SelectMenu(
                    options = options,
                    selected = selected,
                    onSelect = onSelect,
                    placeholder = placeholder,
                    enabled = enabled,
                )
            },
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Etiketten til venstre og menyen til høyre. Etiketten får aldri mindre enn sitt lengste ord, så en
 * lang verdi i menyen ikke brekker den midt i («Publi / ceras»). Menyen får resten og bryter teksten
 * sin på ordgrenser; får begge plass på én linje, står de det.
 */
@Composable
private fun LabelAndMenuLayout(
    label: @Composable () -> Unit,
    menu: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(contents = listOf(label, menu), modifier = modifier) { (labelMeasurables, menuMeasurables), constraints ->
        val gap = LabelMenuGap.roundToPx()
        val labelMeasurable = labelMeasurables.single()
        val available = constraints.maxWidth
        val labelMin = labelMeasurable.minIntrinsicWidth(constraints.maxHeight).coerceAtMost(available)
        val menuPlaceables = menuMeasurables.map {
            it.measure(Constraints(maxWidth = (available - labelMin - gap).coerceAtLeast(0), maxHeight = constraints.maxHeight))
        }
        val menuWidth = menuPlaceables.maxOfOrNull { it.width } ?: 0
        val labelWidth = (available - menuWidth - gap).coerceAtLeast(labelMin)
        val labelPlaceable = labelMeasurable.measure(Constraints(maxWidth = labelWidth, maxHeight = constraints.maxHeight))
        val height = maxOf(labelPlaceable.height, menuPlaceables.maxOfOrNull { it.height } ?: 0)
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        val width = if (constraints.hasBoundedWidth) available else labelPlaceable.width + gap + menuWidth
        layout(width, height) {
            labelPlaceable.placeRelative(0, (height - labelPlaceable.height) / 2)
            menuPlaceables.forEach { it.placeRelative(width - it.width, (height - it.height) / 2) }
        }
    }
}

/** Luften mellom etiketten og menyen i [FormSelectRow]. */
private val LabelMenuGap = 8.dp

/** Disclosure row: optional value + chevron, pushes a picker on click. [leading] is a status icon in front of the label. */
@Composable
fun FormDisclosureRow(
    label: String,
    value: String? = null,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    FormRow(
        modifier = modifier,
        onClick = onClick,
        showChevron = true,
        divider = divider,
        leading = leading,
    ) {
        FormLabelValue(label = label, value = value)
    }
}

/**
 * Editable time row: shows the current time-of-day and opens a Material3 time
 * picker. The date component of [value] is preserved (today's date if null), so
 * only hour/minute change. Time zone is the system default — consistent with how
 * start times are displayed elsewhere.
 *
 * Verdien vises med sekunder ([formatClockHms]), fordi et startintervall under minuttet ellers gir
 * to like rader. Velgeren har bare time og minutt, så et minutt som ikke ble rørt beholder sekundene
 * sine i stedet for å bli nullstilt av et trykk på OK.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FormTimeRow(
    label: String,
    value: Instant?,
    onValueChange: (Instant?) -> Unit,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    dateBasis: Instant? = null,
    nullLabel: String? = null,
) {
    val zone = TimeZone.currentSystemDefault()
    // Date + initial picker time come from the current value, else the supplied
    // basis (e.g. the race date), else now — so a newly-set time lands on the race
    // day rather than today.
    val local: LocalDateTime = (value ?: dateBasis ?: Clock.System.now()).toLocalDateTime(zone)
    var showDialog by remember { mutableStateOf(false) }

    FormDisclosureRow(
        label = label,
        value = if (value != null) formatClockHms(value, zone) else nullLabel,
        modifier = modifier,
        divider = divider,
        onClick = { showDialog = true },
    )

    if (showDialog) {
        val state = rememberTimePickerState(
            initialHour = local.hour,
            initialMinute = local.minute,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val unchanged = value != null && state.hour == local.hour && state.minute == local.minute
                        val newLocal = local.date.atTime(state.hour, state.minute)
                        onValueChange(if (unchanged) value else newLocal.toInstant(zone))
                        showDialog = false
                    },
                    modifier = Modifier.testTag("form-time-row-confirm"),
                ) { Text(stringResource(Res.string.admin_ok)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false },
                    modifier = Modifier.testTag("form-time-row-cancel"),
                ) { Text(stringResource(Res.string.admin_cancel)) }
            },
            text = {
                Column {
                    TimePicker(state = state, modifier = Modifier.testTag("form-time-row-picker"))
                    // A null time is a meaningful state (e.g. "fristart" / free start);
                    // offer an explicit way to clear back to it when a nullLabel is given.
                    if (nullLabel != null) {
                        TextButton(
                            onClick = { onValueChange(null); showDialog = false },
                            modifier = Modifier.testTag("form-time-row-clear"),
                        ) {
                            Text(nullLabel)
                        }
                    }
                }
            },
        )
    }
}

/**
 * Fargerad: navnet til venstre, hex-koden og en prøve av fargen til høyre, og fargevelgeren bak
 * trykket. Koden blir stående synlig — en klubb har som regel fargen sin skrevet ned som en hex-kode
 * og vil se at det er den — men ingen må skrive den inn for å sette en farge.
 *
 * [value] er `#RRGGBB` eller null, og null er et ekte valg: [nullLabel] navngir hva det betyr hos den
 * som kaller (OriGos farge, standarden), står i raden i stedet for koden, og blir dialogens vei
 * tilbake dit — samme kontrakt som [FormTimeRow] har for en tom tid.
 */
@Composable
fun FormColorRow(
    label: String,
    value: String?,
    onValueChange: (String?) -> Unit,
    dialogTitle: String,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    enabled: Boolean = true,
    nullLabel: String? = null,
    swatchModifier: Modifier = Modifier,
) {
    var showDialog by remember { mutableStateOf(false) }
    val color = parseBrandColor(value)

    FormRow(
        modifier = modifier,
        onClick = if (enabled) ({ showDialog = true }) else null,
        showChevron = enabled,
        divider = divider,
        trailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = value ?: nullLabel.orEmpty(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = swatchModifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(color ?: MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        },
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }

    if (showDialog) {
        ColorPickerDialog(
            title = dialogTitle,
            initial = color,
            onPick = { onValueChange(it); showDialog = false },
            onDismiss = { showDialog = false },
            clearLabel = nullLabel,
            onClear = nullLabel?.let { { onValueChange(null); showDialog = false } },
        )
    }
}

/**
 * Bryteren [FormToggleRow] tegner, som en frittstående komponent: en rad som bærer en bryter i en
 * navngitt feltkolonne ved siden av andre felt — ikke som hele radens ene kontroll — trenger
 * nettopp denne bryteren og ikke Materials egen, som er dobbelt så stor og trekker en annen
 * fargepalett med seg. Bruk [FormToggleRow] når raden bare har etiketten og bryteren.
 */
@Composable
fun FormSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val disabledAlpha = 0.4f
    val trackColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
    )
    // Bryteren er `checked`-flaten, ikke `onClick`-flaten: bare den setter `ToggleableState` i
    // semantikken. Uten den er av og på ikke til å skille for skjermlesere — og for testene, som
    // leser bryterens tilstand gjennom den samme semantikken.
    Surface(
        modifier = modifier.size(width = 36.dp, height = 20.dp),
        shape = RoundedCornerShape(percent = 50),
        color = if (enabled) trackColor else trackColor.copy(alpha = disabledAlpha),
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
    ) {
        Box(contentAlignment = Alignment.CenterStart) {
            Surface(
                modifier = Modifier
                    .offset(x = if (checked) 17.dp else 3.dp)
                    .size(16.dp)
                    .shadow(1.dp, CircleShape),
                shape = CircleShape,
                color = if (enabled) thumbColor else thumbColor.copy(alpha = disabledAlpha),
                content = {},
            )
        }
    }
}

/**
 * Centered destructive action row (e.g. "Slett …"). [enabled] = false viser teksten nedtonet og lar
 * raden stå uten trykk, som [FormActionRow].
 */
@Composable
fun FormDestructiveRow(
    text: String,
    modifier: Modifier = Modifier,
    divider: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    FormRow(
        modifier = if (enabled) modifier else modifier.semantics { disabled() },
        onClick = if (enabled) onClick else null,
        divider = divider,
        leading = leading,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            // Sentrert uten ikon, som før; med et ledende ikon står teksten ved siden av det.
            textAlign = if (leading == null) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * En handling som rad med tekst i aksentfargen — «Koble til», «Prøv igjen» — slik iOS-skjemaet viser en handling i en
 * seksjon. For de stille handlingene i et skjema, der en fylt knapp over hele bredden roper høyere enn innholdet rundt.
 * [enabled] = false viser teksten nedtonet og lar raden stå uten trykk.
 */
@Composable
fun FormActionRow(
    text: String,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    FormRow(
        modifier = if (enabled) modifier else modifier.semantics { disabled() },
        onClick = if (enabled) onClick else null,
        divider = divider,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) primaryColor() else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        )
    }
}

/**
 * Raden som legger til en ny i lista den står nederst i: et pluss i en sirkel med aksentfargen, og teksten i den samme.
 * [leadingSize] er bredden på bildene i radene over, så tekstene står på linje.
 */
@Composable
fun FormAddRow(
    text: String,
    modifier: Modifier = Modifier,
    leadingSize: Dp = 24.dp,
    divider: Boolean = false,
    onClick: () -> Unit,
) {
    FormRow(
        modifier = modifier,
        onClick = onClick,
        divider = divider,
        leading = {
            Box(Modifier.size(leadingSize), contentAlignment = Alignment.Center) {
                Box(Modifier.size(24.dp).background(primaryColor(), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = OrigoIcons.Plus,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        },
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = primaryColor())
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
internal fun FormFieldsPreview() {
    no.stunor.origo.ui.theme.OriGoTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            FormSection(header = "Felter") {
                FormValueRow("Navn", "H21")
                FormTextRow("Kortnavn", "H21", onValueChange = {})
                FormToggleRow("Bruk aldersgrense", checked = true, onCheckedChange = {})
                FormDisclosureRow("Kjønn", "Herre", onClick = {})
                FormSelectRow(
                    label = "Startform",
                    options = listOf(SelectorOption("drawn", "Trukket"), SelectorOption("free", "Fri start")),
                    selected = "drawn",
                    onSelect = {},
                )
                FormTimeRow(label = "Starttid", value = Instant.parse("2026-06-25T10:05:00Z"), onValueChange = {})
                FormDestructiveRow("Slett klasse", onClick = {})
            }
        }
    }
}

/**
 * Klokkeslettet som TT:MM:SS i [zone], samme format som `no.stunor.origo.finish.formatClockHms` i
 * `timing`. Designsystemet avhenger ikke av `timing`, så den lille formateringen står her også.
 */
private fun formatClockHms(instant: Instant, zone: TimeZone): String {
    val time = instant.toLocalDateTime(zone).time
    fun pad(n: Int) = n.toString().padStart(2, '0')
    return "${pad(time.hour)}:${pad(time.minute)}:${pad(time.second)}"
}

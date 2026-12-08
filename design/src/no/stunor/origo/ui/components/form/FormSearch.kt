package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.AppBasicTextField
import no.stunor.origo.ui.components.CompassSpinner
import no.stunor.origo.ui.components.PlatformSearchBar
import no.stunor.origo.ui.icons.OrigoIcons
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.search_choose_another
import origo.design.generated.resources.search_failed
import origo.design.generated.resources.search_more
import origo.design.generated.resources.search_no_hits
import origo.design.generated.resources.search_searching

/*
 * Søk og velg i et skjema: et søkefelt, treffene under det, og den valgte verdien når noe er valgt.
 * Delene er skilt fra hverandre fordi appene setter dem sammen ulikt — feltet og treffene i samme kort
 * når treffene står midt i et skjema, eller treffene i en egen seksjon under feltet — men tilstandene
 * (søker, feilet, ingen treff, for mange treff) tegnes alltid av [FormSearchResults], etter én regel.
 *
 * Søket er en rad, ikke en boks: forstørrelsesglasset står der en rad har bildet sitt, teksten der
 * raden har sin, og ✕ er den samme som tømmer et skjemafelt. Treffene er vanlige rader under, og et
 * valg står i søkets plass med samme ✕. Står søket alene over en liste, er det [PlatformSearchBar]:
 * den samme raden i sitt eget kort.
 */

/** Testtag på raden som sier at søket pågår. */
const val FORM_SEARCH_SEARCHING_TAG = "form-search-searching"

/** Testtag på raden som sier at søket feilet. */
const val FORM_SEARCH_FAILED_TAG = "form-search-failed"

/** Testtag på «Ingen treff». */
const val FORM_SEARCH_NO_HITS_TAG = "form-search-no-hits"

/** Testtag på «Viser 50 av 120 …» under en kuttet treffliste. */
const val FORM_SEARCH_MORE_TAG = "form-search-more"

/** Testtag på ✕ i [FormChosenRow]. */
const val FORM_CHOSEN_CLEAR_TAG = "form-chosen-clear"

/**
 * En liste kuttet til de første radene: [shown] er det som vises, [total] hvor mange det var. En stor
 * klubb har over tusen medlemmer, og ingen blar gjennom dem; de skriver mer i søket.
 */
data class LimitedList<T>(val shown: List<T>, val total: Int) {
    /** Hvor mange som ikke vises. */
    val hidden: Int get() = total - shown.size
}

/** De første [limit] elementene, med hvor mange det var i alt. */
fun <T> List<T>.limitedTo(limit: Int): LimitedList<T> = LimitedList(take(limit), size)

/**
 * Hvor et søk står. [Idle] er «ingen har spurt ennå» og tegner ingenting, slik at en tom liste aldri
 * leses som «ingen treff» før svaret faktisk har kommet.
 */
sealed interface SearchState<out T> {
    /** Ingenting å vise: søket er for kort, eller ingen har spurt. */
    data object Idle : SearchState<Nothing>

    /** Svaret står igjen. */
    data object Searching : SearchState<Nothing>

    /** Søket feilet. */
    data object Failed : SearchState<Nothing>

    /** Svaret: [hits] er treffene som vises, [total] hvor mange det var før listen ble kuttet. */
    data class Found<T>(val hits: List<T>, val total: Int = hits.size) : SearchState<T>
}

/**
 * Tilstanden til et søk fra det kalleren vet: [hits] er `null` mens svaret står igjen. Under
 * [minLength] tegn er det ikke et søk ([SearchState.Idle]); `0` viser treffene også med tomt felt,
 * for en liste som filtreres mens man skriver. [limit] kutter treffene, og [SearchState.Found.total]
 * husker hvor mange det var.
 */
fun <T> searchState(
    query: String,
    hits: List<T>?,
    minLength: Int = 1,
    limit: Int = Int.MAX_VALUE,
): SearchState<T> = when {
    query.trim().length < minLength -> SearchState.Idle
    hits == null -> SearchState.Searching
    else -> hits.limitedTo(limit).let { SearchState.Found(it.shown, it.total) }
}

/**
 * Søkefeltet som en rad i en [FormSection], over treffene i samme kort. Står feltet alene over en
 * liste, er det [PlatformSearchBar], som er den samme raden i sitt eget kort.
 *
 * [divider] er linja under feltet. Den står så snart det er skrevet noe, for da står treffene under
 * i samme kort; står treffene i et eget kort, eller ingenting under feltet, sendes `false`.
 */
@Composable
fun FormSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    divider: Boolean = query.isNotEmpty(),
) {
    SearchFieldRow(
        query = query,
        onQueryChange = onQueryChange,
        placeholder = placeholder,
        divider = divider,
        modifier = modifier,
    )
}

/**
 * Raden både [FormSearchField] og [PlatformSearchBar] tegner: glasset i rad-bildets plass, teksten
 * venstrestilt der radteksten står, og [ClearFieldButton] når det står noe i feltet. Målene er
 * [FormRow]s, men raden er tegnet av feltet selv: [modifier] havner på tekstfeltet, så en testtag
 * kallstedet setter er feltet man skriver i, og et trykk hvor som helst på raden gir feltet fokus.
 */
@Composable
internal fun SearchFieldRow(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    divider: Boolean,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    AppBasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // Treffene kommer mens man skriver; søketasten legger bare bort tastaturet, så de synes.
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        decorationBox = { inner ->
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = FormRowMinHeight)
                        .padding(start = FormRowHorizontalPadding, end = FormRowHorizontalPadding - 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FormRowSlotSpacing),
                ) {
                    Icon(
                        imageVector = OrigoIcons.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(SearchIconSize),
                    )
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        inner()
                    }
                    if (query.isNotEmpty()) {
                        ClearFieldButton(
                            onClick = {
                                onQueryChange("")
                                // Som iOS: et tømt søk er et nytt søk, så feltet beholder (eller får) fokus.
                                focusRequester.requestFocus()
                            },
                        )
                    }
                }
                if (divider) {
                    // Rykket inn til teksten, som i [FormRow] med et bilde foran.
                    HorizontalDivider(
                        modifier = Modifier.padding(start = FormRowHorizontalPadding + SearchIconSize + FormRowSlotSpacing),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
        },
    )
}

/** Glasset i søkeraden, og snurren som står i samme plass mens svaret står igjen. */
private val SearchIconSize = 20.dp

/**
 * Treffene i et søk, som rader i den [FormSection] de står i: en snurr mens svaret står igjen, en
 * melding når søket feilet, «Ingen treff» når svaret kom tomt, og «Viser 50 av 120 …» under en kuttet
 * liste. [row] tegner ett treff og får vite om raden skal ha skillelinje. [dividerAfter] gir siste rad
 * linje når det står flere rader etter treffene i samme kort.
 */
@Composable
fun <T> FormSearchResults(
    state: SearchState<T>,
    noHitsText: String = stringResource(Res.string.search_no_hits),
    failedText: String = stringResource(Res.string.search_failed),
    dividerAfter: Boolean = false,
    row: @Composable (hit: T, divider: Boolean) -> Unit,
) {
    when (state) {
        SearchState.Idle -> Unit
        SearchState.Searching -> FormRow(
            divider = dividerAfter,
            leading = {
                Box(Modifier.size(SearchIconSize), contentAlignment = Alignment.Center) { CompassSpinner(size = 16.dp) }
            },
            modifier = Modifier.testTag(FORM_SEARCH_SEARCHING_TAG),
        ) { SearchNote(stringResource(Res.string.search_searching)) }
        SearchState.Failed -> FormRow(
            divider = dividerAfter,
            modifier = Modifier.testTag(FORM_SEARCH_FAILED_TAG),
        ) { SearchNote(failedText, color = MaterialTheme.colorScheme.error) }
        is SearchState.Found -> {
            if (state.hits.isEmpty()) {
                FormRow(divider = dividerAfter, modifier = Modifier.testTag(FORM_SEARCH_NO_HITS_TAG)) {
                    SearchNote(noHitsText)
                }
                return
            }
            val more = state.total > state.hits.size
            state.hits.forEachIndexed { index, hit ->
                row(hit, index < state.hits.lastIndex || more || dividerAfter)
            }
            if (more) {
                FormRow(divider = dividerAfter, modifier = Modifier.testTag(FORM_SEARCH_MORE_TAG)) {
                    SearchNote(stringResource(Res.string.search_more, state.hits.size, state.total))
                }
            }
        }
    }
}

/**
 * Ett treff som kan velges: en vanlig [FormRow] med chevron, så treffene ser ut som resten av kortet
 * de står i. Uten [onClick] er treffet med i lista uten å kunne velges (alt påmeldt, alt lagt til),
 * og raden mister chevronen.
 */
@Composable
fun FormSearchHitRow(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    onClickLabel: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    FormRow(
        modifier = modifier,
        onClick = onClick,
        onClickLabel = onClickLabel,
        showChevron = onClick != null,
        divider = divider,
        leading = leading,
        trailing = trailing,
        content = content,
    )
}

/**
 * Det som er valgt, i søkets plass: et trykk på raden eller på ✕ tar valget bort og gir søket tilbake.
 * ✕ er den samme som tømmer søkefeltet, for det er det den gjør. [clearLabel] er hva skjermleseren
 * sier at det gjør. Står søket etter noe innenfor valget (medlemmene i den valgte klubben), hører
 * [FormSearchField] hjemme i samme kort, rett under.
 */
@Composable
fun FormChosenRow(
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    clearLabel: String = stringResource(Res.string.search_choose_another),
    divider: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    FormRow(
        modifier = modifier,
        onClick = onClear,
        onClickLabel = clearLabel,
        divider = divider,
        leading = leading,
        trailing = { ClearFieldButton(onClick = onClear, contentDescription = clearLabel, testTag = FORM_CHOSEN_CLEAR_TAG) },
        content = content,
    )
}

@Composable
private fun SearchNote(text: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = color)
}

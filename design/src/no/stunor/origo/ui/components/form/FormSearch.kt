package no.stunor.origo.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
 * Søkefeltet når det står inne i en [FormSection], over treffene i samme kort. Står feltet alene over
 * kortet, er det [PlatformSearchBar].
 */
@Composable
fun FormSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    PlatformSearchBar(
        query = query,
        onQueryChange = onQueryChange,
        placeholder = placeholder,
        modifier = modifier.fillMaxWidth().padding(8.dp),
    )
}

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
            leading = { CompassSpinner(size = 16.dp) },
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
 * Ett treff som kan velges. Bakgrunnen er tonet, så treffene skiller seg fra skjemaradene rundt dem
 * når de står i samme kort. Uten [onClick] er treffet med i lista uten å kunne velges (alt påmeldt,
 * alt lagt til), og raden mister chevronen.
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
    // Tonen ligger rundt raden og skillelinja sammen: linja er rykket inn, og med tonen bare på raden
    // skinte det hvite kortet gjennom under bildet foran.
    Column(Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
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
}

/**
 * Det som er valgt, i søkets plass: et trykk på raden eller på ✕ tar valget bort og gir søket tilbake.
 * [clearLabel] er hva skjermleseren sier at det gjør.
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
        trailing = {
            IconButton(onClick = onClear, modifier = Modifier.size(32.dp).testTag(FORM_CHOSEN_CLEAR_TAG)) {
                Icon(
                    imageVector = OrigoIcons.Close,
                    contentDescription = clearLabel,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        content = content,
    )
}

@Composable
private fun SearchNote(text: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = color)
}

package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.AdaptiveFormContainer
import no.stunor.origo.ui.components.PlatformBackHandler
import no.stunor.origo.ui.components.PlatformSearchBar
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.search_choose_another

/** Testtag på søkefeltet i første steg av [TwoStepSearchSheet], der gruppen søkes opp. */
const val TWO_STEP_GROUP_SEARCH_TAG = "two-step-group-search"

/** Testtag på søkefeltet i andre steg av [TwoStepSearchSheet], blant radene i den valgte gruppen. */
const val TWO_STEP_ITEM_SEARCH_TAG = "two-step-item-search"

/** Testtag på den valgte gruppen i andre steg av [TwoStepSearchSheet]. */
const val TWO_STEP_CHOSEN_GROUP_TAG = "two-step-chosen-group"

/**
 * Én seksjon med treff i første steg av [TwoStepSearchSheet]: en overskrift (eller ingen) over et søk.
 * Flere seksjoner gir for eksempel «Samme region» over «Alle klubber». En seksjon med
 * [SearchState.Idle], eller som svarte tomt mens en annen seksjon har treff, tegnes ikke.
 */
data class SearchSection<out T>(val header: String?, val state: SearchState<T>)

/**
 * Velg noe i to steg i et ark: først gruppen, så det som skal velges blant gruppens rader. Klubben
 * først og så personen blant medlemmene, når en løper meldes på eller en person får tilgang.
 * Komponenten vet ikke hva gruppene og radene er: appen gir treffene for hvert søk og tegner radene.
 * Hvor treffene kommer fra (ett løp, alle Eventor-ene), avgjør appen i [groupSections] og [itemState].
 *
 * Arket er en dialog på bred skjerm og et ark nederfra ellers ([AdaptiveFormContainer] med [wide]).
 * Første steg er søket alene øverst ([PlatformSearchBar]) og [groupSections] under, med [groupExtra]
 * nederst (for eksempel «Klubbløs»). I andre steg står den valgte gruppen i et eget kort der søket sto,
 * med søket blant radene i et kort under, og
 * [itemExtra] under kortet (for eksempel «Ikke i lista?»). ✕ på gruppen, eller tilbake, gir første
 * steg igjen. Søkefeltet får fokus når et steg åpnes, så man kan skrive med en gang.
 *
 * [groupSections] og [itemState] kalles i komposisjonen med det som står i søket, så de kan hente
 * asynkront (`LaunchedEffect`, `collectAsState`) og si [SearchState.Searching] mens svaret står igjen.
 * [groupContent] og [itemContent] tegner teksten for en gruppe og en rad, både i treffene og (for
 * gruppen) i raden med den valgte; [groupLeading] og [itemLeading] det som står foran (logo, bilde),
 * og [itemTrailing] det som står bak (et merke). En rad [itemSelectable] sier nei til, står i lista
 * uten å kunne velges (alt påmeldt). [groupTag] og [itemTag] gir treffene testtagger. [onSelect] får gruppen og raden som ble valgt; arket lukker seg ikke selv.
 * [initialGroup] og [initialQuery] åpner rett på andre steg, for den som kommer tilbake. Står søket i et
 * ark eller en side fra før, er det [TwoStepSearch].
 */
@Composable
fun <G, I> TwoStepSearchSheet(
    title: String,
    wide: Boolean,
    onDismiss: () -> Unit,
    groupPlaceholder: String,
    groupSections: @Composable (query: String) -> List<SearchSection<G>>,
    groupContent: @Composable RowScope.(group: G) -> Unit,
    itemPlaceholder: (group: G) -> String,
    itemState: @Composable (group: G, query: String) -> SearchState<I>,
    itemContent: @Composable RowScope.(item: I) -> Unit,
    onSelect: (group: G, item: I) -> Unit,
    groupLeading: (@Composable (group: G) -> Unit)? = null,
    itemLeading: (@Composable (item: I) -> Unit)? = null,
    itemTrailing: (@Composable (item: I) -> Unit)? = null,
    itemSelectable: (item: I) -> Boolean = { true },
    groupTag: ((group: G) -> String)? = null,
    itemTag: ((item: I) -> String)? = null,
    clearGroupLabel: String = stringResource(Res.string.search_choose_another),
    initialGroup: G? = null,
    initialQuery: String = "",
    groupExtra: (@Composable ColumnScope.() -> Unit)? = null,
    itemExtra: (@Composable ColumnScope.(group: G) -> Unit)? = null,
) {
    AdaptiveFormContainer(
        wide = wide,
        onDismiss = onDismiss,
        // Søket står fast øverst; treffene ruller under det.
        scrollContent = false,
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
    ) {
        TwoStepSearchContent(
            scrollHits = true,
            groupPlaceholder = groupPlaceholder,
            groupSections = groupSections,
            groupContent = groupContent,
            itemPlaceholder = itemPlaceholder,
            itemState = itemState,
            itemContent = itemContent,
            onSelect = onSelect,
            groupLeading = groupLeading,
            itemLeading = itemLeading,
            itemTrailing = itemTrailing,
            itemSelectable = itemSelectable,
            groupTag = groupTag,
            itemTag = itemTag,
            clearGroupLabel = clearGroupLabel,
            initialGroup = initialGroup,
            initialQuery = initialQuery,
            groupExtra = groupExtra,
            itemExtra = itemExtra,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Det samme søket som [TwoStepSearchSheet], uten arket rundt: for et søk som står i et ark eller en
 * side fra før, som stegene i en påmelding. Søket ruller med det som står rundt det, så det kan ligge i
 * en kolonne som ruller. Parameterne er de samme som i [TwoStepSearchSheet]; [autoFocus] gir søkefeltet
 * fokus når et steg åpnes.
 */
@Composable
fun <G, I> TwoStepSearch(
    groupPlaceholder: String,
    groupSections: @Composable (query: String) -> List<SearchSection<G>>,
    groupContent: @Composable RowScope.(group: G) -> Unit,
    itemPlaceholder: (group: G) -> String,
    itemState: @Composable (group: G, query: String) -> SearchState<I>,
    itemContent: @Composable RowScope.(item: I) -> Unit,
    onSelect: (group: G, item: I) -> Unit,
    modifier: Modifier = Modifier,
    groupLeading: (@Composable (group: G) -> Unit)? = null,
    itemLeading: (@Composable (item: I) -> Unit)? = null,
    itemTrailing: (@Composable (item: I) -> Unit)? = null,
    itemSelectable: (item: I) -> Boolean = { true },
    groupTag: ((group: G) -> String)? = null,
    itemTag: ((item: I) -> String)? = null,
    clearGroupLabel: String = stringResource(Res.string.search_choose_another),
    initialGroup: G? = null,
    initialQuery: String = "",
    groupExtra: (@Composable ColumnScope.() -> Unit)? = null,
    itemExtra: (@Composable ColumnScope.(group: G) -> Unit)? = null,
    autoFocus: Boolean = true,
) {
    TwoStepSearchContent(
        scrollHits = false,
        groupPlaceholder = groupPlaceholder,
        groupSections = groupSections,
        groupContent = groupContent,
        itemPlaceholder = itemPlaceholder,
        itemState = itemState,
        itemContent = itemContent,
        onSelect = onSelect,
        groupLeading = groupLeading,
        itemLeading = itemLeading,
        itemTrailing = itemTrailing,
        itemSelectable = itemSelectable,
        groupTag = groupTag,
        itemTag = itemTag,
        clearGroupLabel = clearGroupLabel,
        initialGroup = initialGroup,
        initialQuery = initialQuery,
        groupExtra = groupExtra,
        itemExtra = itemExtra,
        modifier = modifier,
        autoFocus = autoFocus,
    )
}

/**
 * Innholdet i [TwoStepSearchSheet] og [TwoStepSearch]. Med [scrollHits] står søket i første steg fast og
 * treffene ruller under det (i arket); uten ruller alt med det som står rundt.
 */
@Composable
internal fun <G, I> TwoStepSearchContent(
    scrollHits: Boolean,
    groupPlaceholder: String,
    groupSections: @Composable (query: String) -> List<SearchSection<G>>,
    groupContent: @Composable RowScope.(group: G) -> Unit,
    itemPlaceholder: (group: G) -> String,
    itemState: @Composable (group: G, query: String) -> SearchState<I>,
    itemContent: @Composable RowScope.(item: I) -> Unit,
    onSelect: (group: G, item: I) -> Unit,
    groupLeading: (@Composable (group: G) -> Unit)?,
    itemLeading: (@Composable (item: I) -> Unit)?,
    itemTrailing: (@Composable (item: I) -> Unit)?,
    itemSelectable: (item: I) -> Boolean,
    groupTag: ((group: G) -> String)?,
    itemTag: ((item: I) -> String)?,
    clearGroupLabel: String,
    initialGroup: G?,
    initialQuery: String,
    groupExtra: (@Composable ColumnScope.() -> Unit)?,
    itemExtra: (@Composable ColumnScope.(group: G) -> Unit)?,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = true,
) {
    // Boksen rundt gruppen skiller «ingen valgt» fra en gruppe som selv er null.
    var chosen by remember { mutableStateOf<Chosen<G>?>(initialGroup?.let { Chosen(it) }) }
    var groupQuery by remember { mutableStateOf("") }
    var itemQuery by remember { mutableStateOf(initialQuery) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(chosen != null) {
        // Feltet er nettopp komponert; et felt som ikke kan få fokus (ingen vindu ennå) er ikke en feil.
        if (autoFocus) runCatching { focus.requestFocus() }
    }
    PlatformBackHandler(enabled = chosen != null) {
        chosen = null
        itemQuery = ""
    }

    val group = chosen
    Column(modifier = modifier.fillMaxWidth()) {
        val hitsModifier = if (scrollHits) {
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)
        } else {
            Modifier.padding(bottom = 8.dp)
        }
        if (group == null) {
            PlatformSearchBar(
                query = groupQuery,
                onQueryChange = { groupQuery = it },
                placeholder = groupPlaceholder,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .focusRequester(focus)
                    .testTag(TWO_STEP_GROUP_SEARCH_TAG),
            )
            Column(modifier = hitsModifier) {
                val sections = groupSections(groupQuery)
                val anyHits = sections.any { (it.state as? SearchState.Found)?.hits?.isNotEmpty() == true }
                sections.forEach { section ->
                    val state = section.state
                    val empty = state is SearchState.Found && state.hits.isEmpty()
                    // «Ingen treff» én gang, ikke under hver overskrift, og bare når ingen seksjon har noe.
                    if (state == SearchState.Idle || (empty && anyHits)) return@forEach
                    SearchResults(
                        state = state,
                        onPick = { chosen = Chosen(it) },
                        header = section.header,
                        leading = groupLeading,
                        hitTag = groupTag,
                        content = groupContent,
                    )
                }
                groupExtra?.invoke(this)
            }
        } else {
            Column(modifier = hitsModifier) {
                val state = itemState(group.value, itemQuery)
                FormSection {
                    FormChosenRow(
                        onClear = {
                            chosen = null
                            itemQuery = ""
                        },
                        clearLabel = clearGroupLabel,
                        leading = if (groupLeading != null) ({ groupLeading(group.value) }) else null,
                        modifier = Modifier.testTag(TWO_STEP_CHOSEN_GROUP_TAG),
                        divider = false,
                    ) { groupContent(group.value) }
                }
                // Gruppen fra første steg i sitt eget kort, og søket blant radene i et eget under det.
                FormSection {
                    FormSearchField(
                        query = itemQuery,
                        onQueryChange = { itemQuery = it },
                        placeholder = itemPlaceholder(group.value),
                        divider = state != SearchState.Idle,
                        modifier = Modifier.focusRequester(focus).testTag(TWO_STEP_ITEM_SEARCH_TAG),
                    )
                    SearchHits(
                        state = state,
                        onPick = { onSelect(group.value, it) },
                        leading = itemLeading,
                        trailing = itemTrailing,
                        selectable = itemSelectable,
                        hitTag = itemTag,
                        content = itemContent,
                    )
                }
                itemExtra?.invoke(this, group.value)
            }
        }
    }
}

private class Chosen<G>(val value: G)

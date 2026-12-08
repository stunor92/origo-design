package no.stunor.origo.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import no.stunor.origo.ui.icons.OrigoIcons
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.search_choose_another
import origo.design.generated.resources.search_failed
import origo.design.generated.resources.search_no_hits

/** Testtag på søkefeltet i laget som legger seg over skjemaet når [FormSearchPicker] søker. */
const val FORM_SEARCH_PICKER_INPUT_TAG = "form-search-picker-input"

/** Testtag på det dempede bak laget; et trykk der lukker søket. */
const val FORM_SEARCH_PICKER_SCRIM_TAG = "form-search-picker-scrim"

/**
 * Søk og velg én ting i et skjema: en person, en klubb, et løp. Appen holder bare på det valgte
 * ([chosen]) og gir treffene for et søk ([search]); resten er komponentens.
 *
 * Uten noe valgt står en søkerad i kortet. Et trykk på den løfter søket opp over skjemaet: skjermen
 * bak dempes, feltet står der raden sto, og treffene legger seg i et kort rett under det, oppå
 * skjemaet i stedet for å skyve det ned. Et treff som velges, lukker laget og står i søkets plass med
 * ✕, som tar valget bort igjen. Et trykk på det dempede eller tilbake lukker laget uten å velge.
 *
 * [search] kalles i komposisjonen med det som står i feltet, så den kan hente asynkront
 * (`LaunchedEffect`, `collectAsState`) og si [SearchState.Searching] mens svaret står igjen; se
 * [searchState]. «Søker …», feil, «Ingen treff» og «Viser 50 av 120 …» tegnes etter én regel.
 *
 * [content] tegner teksten for en verdi, både i treffene og i raden med det valgte, og [leading] det
 * som står foran den (bilde, logo). [trailing] står bak teksten i treffene, for eksempel et merke.
 * Et treff [selectable] sier nei til, står i lista uten å kunne velges (alt påmeldt). [hitTag] gir
 * hvert treff en testtag. [modifier] og [divider] gjelder raden i kortet, som for en [FormRow].
 */
@Composable
fun <T> FormSearchPicker(
    chosen: T?,
    onChosenChange: (T?) -> Unit,
    placeholder: String,
    search: @Composable (query: String) -> SearchState<T>,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    leading: (@Composable (T) -> Unit)? = null,
    trailing: (@Composable (T) -> Unit)? = null,
    selectable: (T) -> Boolean = { true },
    clearLabel: String = stringResource(Res.string.search_choose_another),
    noHitsText: String = stringResource(Res.string.search_no_hits),
    failedText: String = stringResource(Res.string.search_failed),
    hitTag: ((T) -> String)? = null,
    content: @Composable RowScope.(T) -> Unit,
) {
    if (chosen != null) {
        FormChosenRow(
            onClear = { onChosenChange(null) },
            modifier = modifier,
            clearLabel = clearLabel,
            divider = divider,
            leading = if (leading != null) ({ leading(chosen) }) else null,
        ) { content(chosen) }
        return
    }

    var open by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var anchor by remember { mutableStateOf(Rect.Zero) }
    SearchRowLook(
        query = query,
        placeholder = placeholder,
        divider = divider,
        onClick = { open = true },
        modifier = modifier.onGloballyPositioned { anchor = it.boundsInWindow() },
    )
    if (open) {
        val close = { open = false }
        Popup(
            popupPositionProvider = WindowOrigin,
            onDismissRequest = close,
            properties = PopupProperties(focusable = true, dismissOnBackPress = true, dismissOnClickOutside = false),
        ) {
            SearchPickerOverlay(
                anchor = anchor,
                query = query,
                onQueryChange = { query = it },
                placeholder = placeholder,
                state = search(query),
                onClose = close,
                onPick = { hit ->
                    open = false
                    query = ""
                    onChosenChange(hit)
                },
                leading = leading,
                trailing = trailing,
                selectable = selectable,
                noHitsText = noHitsText,
                failedText = failedText,
                hitTag = hitTag,
                content = content,
                modifier = Modifier.fillMaxSize().imePadding(),
            )
        }
    }
}

/**
 * Laget over skjemaet mens [FormSearchPicker] søker: det dempede over hele [modifier]-flaten, og et
 * kort med feltet øverst der [anchor] sier at raden står, og treffene under. [anchor] er i flatens
 * egne koordinater. Egen funksjon så eksemplene kan tegne laget uten et eget vindu.
 */
@Composable
internal fun <T> SearchPickerOverlay(
    anchor: Rect,
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    state: SearchState<T>,
    onClose: () -> Unit,
    onPick: (T) -> Unit,
    leading: (@Composable (T) -> Unit)?,
    trailing: (@Composable (T) -> Unit)?,
    selectable: (T) -> Boolean,
    noHitsText: String,
    failedText: String,
    hitTag: ((T) -> String)?,
    content: @Composable RowScope.(T) -> Unit,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = true,
) {
    val density = LocalDensity.current
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        // Feltet er nettopp komponert; et vindu som ikke kan ta fokus ennå er ikke en feil.
        if (autoFocus) runCatching { focus.requestFocus() }
    }
    BoxWithConstraints(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = ScrimAlpha))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)
                .testTag(FORM_SEARCH_PICKER_SCRIM_TAG),
        )
        val top = with(density) { anchor.top.toDp() }
        // Kortet slutter over tastaturet (imePadding på flaten) og med luft til kanten.
        val room = (maxHeight - top - OverlayBottomMargin).coerceAtLeast(FormRowMinHeight * 3)
        Column(
            modifier = Modifier
                .offset { IntOffset(anchor.left.toInt(), anchor.top.toInt()) }
                .width(with(density) { anchor.width.toDp() })
                .heightIn(max = room)
                .clip(RoundedCornerShape(SectionCornerRadius))
                .background(MaterialTheme.colorScheme.surface)
                // Et trykk i kortet er ikke et trykk på det dempede. Uten semantikk: en clickable her ville
                // slått sammen radene som ikke kan velges, med kortet, og skjermleseren ville lest det som én knapp.
                .pointerInput(Unit) { detectTapGestures { } },
        ) {
            SearchFieldRow(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = placeholder,
                divider = state != SearchState.Idle,
                modifier = Modifier.focusRequester(focus).testTag(FORM_SEARCH_PICKER_INPUT_TAG),
            )
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                FormSearchResults(state, noHitsText = noHitsText, failedText = failedText) { hit, rowDivider ->
                    FormSearchHitRow(
                        onClick = if (selectable(hit)) ({ onPick(hit) }) else null,
                        divider = rowDivider,
                        leading = if (leading != null) ({ leading(hit) }) else null,
                        trailing = if (trailing != null) ({ trailing(hit) }) else null,
                        modifier = hitTag?.let { Modifier.testTag(it(hit)) } ?: Modifier,
                    ) { content(hit) }
                }
            }
        }
    }
}

/**
 * Søkeraden i kortet når laget ikke er oppe: ser ut som feltet (glasset, plassholderen eller det
 * som sist ble søkt på) og er like høy, så feltet i laget legger seg nøyaktig over den.
 */
@Composable
private fun SearchRowLook(
    query: String,
    placeholder: String,
    divider: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FormRow(
        modifier = modifier,
        onClick = onClick,
        onClickLabel = placeholder,
        divider = divider,
        verticalPadding = 0.dp,
        leading = {
            Icon(
                imageVector = OrigoIcons.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(SearchIconSize),
            )
        },
    ) {
        Text(
            text = query.ifEmpty { placeholder },
            style = MaterialTheme.typography.bodyLarge,
            color = if (query.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Laget dekker hele vinduet fra hjørnet, så [Rect]-ene fra `boundsInWindow` kan brukes rett. */
private object WindowOrigin : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset.Zero
}

/** Hvor mye det dempede skjuler av skjemaet bak: nok til at kortet står fram, ikke mer. */
private const val ScrimAlpha = 0.32f

/** Luften mellom kortet med treffene og bunnen av vinduet (eller tastaturet). */
private val OverlayBottomMargin = 16.dp

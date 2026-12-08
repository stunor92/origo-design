package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.search_failed
import origo.design.generated.resources.search_no_hits

/**
 * Treffene i et søk som står i et ark eller på en side, i et kort under søkefeltet ([PlatformSearchBar]):
 * personsøket i en påmelding, klubbene i et klubbsøk. Kortet viser hver tilstand av søket etter samme
 * regel som [FormSearchPicker]: «Søker …» mens svaret står igjen, en feil, «Ingen treff» først når et
 * svar kom tomt, og «Viser 50 av 120» under en liste kuttet med `searchState(limit = …)`. Før noe er
 * søkt ([SearchState.Idle]) tegnes ingenting.
 *
 * Et søk som velger en verdi i et skjema, er [FormSearchPicker]; klubben først og så personen er
 * [TwoStepSearch]. [header] står over kortet. Et trykk på et treff gir [onPick]; et treff [selectable]
 * sier nei til, står i lista uten å kunne velges (alt påmeldt). [content] tegner teksten, [leading] det
 * som står foran (bilde, logo) og [trailing] det som står bak (et merke). [hitTag] gir treffene testtagger.
 */
@Composable
fun <T> SearchResults(
    state: SearchState<T>,
    onPick: (T) -> Unit,
    modifier: Modifier = Modifier,
    header: String? = null,
    leading: (@Composable (T) -> Unit)? = null,
    trailing: (@Composable (T) -> Unit)? = null,
    selectable: (T) -> Boolean = { true },
    noHitsText: String = stringResource(Res.string.search_no_hits),
    failedText: String = stringResource(Res.string.search_failed),
    hitTag: ((T) -> String)? = null,
    content: @Composable RowScope.(T) -> Unit,
) {
    if (state == SearchState.Idle) return
    FormSection(header = header, modifier = modifier) {
        SearchHits(state, onPick, leading, trailing, selectable, noHitsText, failedText, hitTag, content)
    }
}

/** Treffene i [state] som rader, uten kortet rundt: i [SearchResults], [TwoStepSearch] og [FormSearchPicker]. */
@Composable
internal fun <T> SearchHits(
    state: SearchState<T>,
    onPick: (T) -> Unit,
    leading: (@Composable (T) -> Unit)?,
    trailing: (@Composable (T) -> Unit)?,
    selectable: (T) -> Boolean,
    noHitsText: String = stringResource(Res.string.search_no_hits),
    failedText: String = stringResource(Res.string.search_failed),
    hitTag: ((T) -> String)?,
    content: @Composable RowScope.(T) -> Unit,
) {
    FormSearchResults(state, noHitsText = noHitsText, failedText = failedText) { hit, divider ->
        FormSearchHitRow(
            onClick = if (selectable(hit)) ({ onPick(hit) }) else null,
            divider = divider,
            leading = if (leading != null) ({ leading(hit) }) else null,
            trailing = if (trailing != null) ({ trailing(hit) }) else null,
            modifier = hitTag?.let { Modifier.testTag(it(hit)) } ?: Modifier,
        ) { content(hit) }
    }
}

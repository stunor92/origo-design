// SearchPickerOverlay er intern i design. Bare på JVM: wasm-koden for et slikt kall blir ugyldig.
@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")

package no.stunor.origo.ui.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.InitialsAvatar
import no.stunor.origo.ui.components.ListPrimaryText
import no.stunor.origo.ui.components.ListSecondaryText
import no.stunor.origo.ui.components.form.SearchPickerOverlay
import no.stunor.origo.ui.components.form.SearchState

@Composable
internal actual fun ExamplePickerOverlay(anchor: Rect, people: List<Pair<String, String>>, modifier: Modifier) {
    SearchPickerOverlay(
        anchor = anchor,
        query = "nord",
        onQueryChange = {},
        placeholder = "Søk på navn",
        state = SearchState.Found(people),
        onClose = {},
        onPick = {},
        leading = { (name, _) -> InitialsAvatar(name, size = 32.dp) },
        trailing = null,
        selectable = { true },
        noHitsText = "Ingen treff",
        failedText = "Søket feilet",
        hitTag = null,
        content = { (name, club) ->
            Column {
                ListPrimaryText(name)
                ListSecondaryText(club)
            }
        },
        modifier = modifier,
        autoFocus = false,
    )
}

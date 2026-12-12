package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_select_item
import origo.design.generated.resources.back

const val LIST_DETAIL_BACK_TAG = "list-detail-back"

/** The list column when the list and the detail stand side by side. */
const val LIST_DETAIL_LIST_TAG = "list-detail-list"

/**
 * Sann når ingen toppfelt over skjermen har en tilbakepil, så [ListDetailLayout] må tegne sin egen
 * når den viser én rute om gangen. Arrangørskallet setter den i bred modus: der står sidemenyen fast
 * og toppfeltet finnes ikke, men ruta skjermen får kan likevel være smalere enn [TwoPaneMinWidth].
 * Tilbake-gesten er ingen erstatning — [PlatformBackHandler] gjør ingenting på iOS, web og desktop.
 */
val LocalInlineBackNavigation = staticCompositionLocalOf { false }

/**
 * Sann når et skall tegner lista selv ved siden av skjermen — iOS-arrangørappens native liste under
 * «Løpsdata», med Compose-skjermen i ruta til høyre for den. Da tegner [ListDetailLayout] bare
 * detaljen (eller [ListDetailLayout]s tomdetalj når ingenting er valgt), uansett bredde: lista står
 * allerede på skjermen, og to lister side om side ville bare vist det samme to ganger.
 */
val LocalListDetailPaneOnly = compositionLocalOf { false }

/**
 * A list and the detail of whatever is selected in it: side by side above [TwoPaneMinWidth], one at
 * a time below it, where the detail replaces the list and back clears the selection. Under
 * [LocalListDetailPaneOnly] only the detail is drawn.
 *
 * Side by side the list takes 40 % of the width, and at most [listMaxWidth]: a detail that needs
 * the room, such as a map, sets it so the list stays as wide as its rows need.
 */
@Composable
fun ListDetailLayout(
    hasSelection: Boolean,
    onClearSelection: () -> Unit,
    listContent: @Composable () -> Unit,
    detailContent: @Composable () -> Unit,
    emptyDetail: @Composable () -> Unit = { SelectItemPlaceholder() },
    listMaxWidth: Dp = Dp.Infinity,
) {
    PlatformBackHandler(enabled = hasSelection, onBack = onClearSelection)

    if (LocalListDetailPaneOnly.current) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasSelection) detailContent() else emptyDetail()
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLargeScreen = maxWidth >= TwoPaneMinWidth
        val listWidth = minOf(maxWidth * 0.4f, listMaxWidth)
        if (isLargeScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.width(listWidth).testTag(LIST_DETAIL_LIST_TAG)) {
                    listContent()
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                Column(modifier = Modifier.weight(1f)) {
                    if (hasSelection) detailContent() else emptyDetail()
                }
            }
        } else {
            // Compact: the top-bar back arrow (and hardware/gesture back, via the
            // PlatformBackHandler above) clears the selection. Without a top bar there is
            // no arrow to lean on, so the detail gets its own back row.
            if (!hasSelection) {
                listContent()
            } else if (LocalInlineBackNavigation.current) {
                Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
                    TextButton(
                        onClick = onClearSelection,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp).testTag(LIST_DETAIL_BACK_TAG),
                    ) {
                        Icon(OrigoIcons.CaretLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(stringResource(Res.string.back), modifier = Modifier.padding(start = 8.dp))
                    }
                    Box(modifier = Modifier.weight(1f)) { detailContent() }
                }
            } else {
                detailContent()
            }
        }
    }
}

/**
 * Det detaljruta viser når ingenting er valgt: «Velg …», midtstilt. Er forvalget for [emptyDetail],
 * men er navngitt så en kaller som velger tomdetalj betinget kan falle tilbake på den eksplisitt i
 * stedet for å duplisere hele [ListDetailLayout]-kallet.
 */
@Composable
fun SelectItemPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.admin_select_item),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

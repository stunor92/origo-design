package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.errorRed
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.shortcut_tiles_more

/**
 * En snarvei i [ShortcutTiles]. Med [attention] får den en rød prikk, og skjermleseren leser teksten, for
 * eksempel «2 ubetalte».
 */
data class ShortcutTile(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
    val attention: String? = null,
    val tag: String? = null,
)

const val SHORTCUT_TILES_MORE_TAG = "shortcut-tiles-more"

/**
 * Snarveier side om side, med symbolet over navnet, [columns] i bredden. Med [onMore] er det én rad, og den
 * siste plassen er «Mer» når ikke alle får plass: da vises de første, og [onMore] åpner resten. Sett dem som
 * trenger noe av brukeren, først.
 */
@Composable
fun ShortcutTiles(
    tiles: List<ShortcutTile>,
    modifier: Modifier = Modifier,
    columns: Int = 4,
    onMore: (() -> Unit)? = null,
) {
    val cut = onMore != null && tiles.size > columns
    val shown = if (cut) tiles.take(columns - 1) else tiles
    val more = if (cut) {
        ShortcutTile(OrigoIcons.More, stringResource(Res.string.shortcut_tiles_more), onMore ?: {}, tag = SHORTCUT_TILES_MORE_TAG)
    } else {
        null
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        (shown + listOfNotNull(more)).chunked(columns).forEach { row ->
            // Like høye i samme rad, også når ett navn går over to linjer.
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { Tile(it, Modifier.weight(1f).fillMaxHeight()) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Tile(tile: ShortcutTile, modifier: Modifier) {
    Surface(
        onClick = tile.onClick,
        modifier = modifier.then(tile.tag?.let { Modifier.testTag(it) } ?: Modifier),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            Modifier.heightIn(min = 64.dp).padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Box {
                Icon(tile.icon, contentDescription = null, tint = primaryColor(), modifier = Modifier.size(24.dp))
                tile.attention?.let { text ->
                    Surface(
                        Modifier.align(Alignment.TopEnd).size(9.dp).semantics { contentDescription = text },
                        shape = CircleShape,
                        color = errorRed(),
                    ) {}
                }
            }
            Text(
                tile.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

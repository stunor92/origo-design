package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.bronzeColor
import no.stunor.origo.ui.theme.goldColor
import no.stunor.origo.ui.theme.silverColor

sealed interface PlacementDisplay {
    data class Medal(val position: Int) : PlacementDisplay
    data class Number(val position: Long) : PlacementDisplay
    data object None : PlacementDisplay
}

/** Podium (1-3) → medal icon, 4+ → plain number, null/<=0 → nothing. */
fun placementDisplay(position: Long?): PlacementDisplay = when {
    position == null || position <= 0 -> PlacementDisplay.None
    position <= 3 -> PlacementDisplay.Medal(position.toInt())
    else -> PlacementDisplay.Number(position)
}

/**
 * [size] is the medal's diameter and [style] the plain number's text style; both default to the
 * list-row look, and the arena screens scale them with the row height so a medal reads from the
 * same distance as the name next to it.
 */
@Composable
fun PlacementIcon(
    position: Long?,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    style: TextStyle = LocalTextStyle.current,
) {
    when (val display = placementDisplay(position)) {
        is PlacementDisplay.Medal -> Icon(
            modifier = modifier.size(size),
            imageVector = when (display.position) {
                1 -> OrigoIcons.Place1Filled
                2 -> OrigoIcons.Place2Filled
                else -> OrigoIcons.Place3Filled
            },
            tint = when (display.position) {
                1 -> goldColor()
                2 -> silverColor()
                else -> bronzeColor()
            },
            contentDescription = null,
        )
        is PlacementDisplay.Number -> Text(
            text = "${display.position}.",
            style = style,
            fontWeight = FontWeight.Bold,
            modifier = modifier,
        )
        PlacementDisplay.None -> Unit
    }
}

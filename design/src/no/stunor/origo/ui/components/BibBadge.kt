package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_bib

/**
 * Small pill: hash icon + bib (start) number, shown inline after the name. [scale] grows the whole
 * pill — icon, text and padding — for a surface read from a distance (the arena displays); 1 is the
 * size the apps use.
 */
@Composable
fun BibBadge(bib: String, modifier: Modifier = Modifier, scale: Float = 1f) {
    val fontSize = MaterialTheme.typography.labelSmall.fontSize * scale
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 6.dp * scale, vertical = 2.dp * scale),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = OrigoIcons.Hash,
            contentDescription = stringResource(Res.string.admin_bib),
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(12.dp * scale),
        )
        Text(
            text = bib,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = fontSize, lineHeight = fontSize),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 1,
            modifier = Modifier.padding(start = 2.dp * scale),
        )
    }
}

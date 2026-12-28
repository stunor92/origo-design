package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Lite skilt med et symbol og en kort tekst, som et linjenummer på en holdeplass: i en liste, eller på et
 * kart der det må stå mot hva som helst. Uten [text] er det bare symbolet, med like mye luft rundt.
 *
 * [selected] fyller skiltet med merkevarens dype farge, så de valgte skiltene skiller seg klart fra de
 * andre, som er hvite med omriss (mørke i mørkt tema). Størrelsen er den samme, så ingenting flytter seg
 * når noe velges.
 *
 * Et skilt sier hva noe er, og kan stå valgt sammen med det det hører til. Et merke som sier hvordan det står
 * til med en rad («Betalt», «Anbefalt»), er [LabelBadge].
 *
 * [contentDescription] er det symbolet betyr, og leses foran teksten («Trikk 1 & 2»). At skiltet er valgt,
 * sier raden eller knappen det står i.
 */
@Composable
fun IconTag(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    text: String? = null,
    selected: Boolean = false,
    contentDescription: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface
    val shape = RoundedCornerShape(5.dp)
    Row(
        modifier = modifier
            .semantics(mergeDescendants = true) {}
            .background(if (selected) colors.secondaryContainer else colors.surface, shape)
            .then(if (selected) Modifier else Modifier.border(1.dp, colors.outline, shape))
            .defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
            .padding(horizontal = if (text == null) 4.dp else 7.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(15.dp),
        )
        if (text != null) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

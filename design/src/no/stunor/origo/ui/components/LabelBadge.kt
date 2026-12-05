package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.onSuccessContainerColor
import no.stunor.origo.ui.theme.successContainerColor

/**
 * Small text pill for a fact a row carries, shown inline under or after its label — the text-only
 * sibling of [BibBadge], for rows that carry more than one such fact at once, where a section would
 * have to repeat the row to say two things about it. [muted] draws the quieter surface variant, for a
 * fact that is context rather than a state worth pointing at.
 *
 * [emphasised] draws the error ramp instead, for the one kind of fact that is a call to action
 * rather than context: a count of things waiting to be handled (rød sone i sidemenyen).
 * [accent] draws the brand colour solid (primary fill, onPrimary text), for «the recommended
 * choice» — a pointer that says «this one», not a state or a warning.
 * [success] draws the green ramp, for the opposite: en tilstand som er i orden akkurat nå, og som
 * skal kunne leses uten å lese teksten — «Aktiv» på en lisens. Grønt betyr allerede det i appen
 * ([no.stunor.origo.ui.theme.successColor] er haken ved siden av nettopp den lisensraden), så det
 * hadde vært rarere å la merket være nøytralt enn å ta fargen i bruk.
 *
 * Hver av dem er et navngitt utseende med én betydning, ikke en fri fargeparameter — et merke som
 * kan være hvilken som helst farge slutter å bety noe. Utseendene utelukker hverandre; settes flere,
 * vinner det mest påtrengende.
 *
 * [icon] står foran teksten, i tekstens farge — for et merke som også skal kjennes igjen på formen,
 * som lynet på «Lyntrening» i løpslista.
 */
@Composable
fun LabelBadge(
    text: String,
    modifier: Modifier = Modifier,
    muted: Boolean = false,
    emphasised: Boolean = false,
    accent: Boolean = false,
    success: Boolean = false,
    icon: ImageVector? = null,
) {
    // Grønnfargene hentes ubetinget, ikke inne i grenene: de er selv composables, og et betinget
    // kall ville gjort merket til et eget rekomposisjonsvalg uten å spare noe.
    val successSurface = successContainerColor()
    val onSuccess = onSuccessContainerColor()
    val contentColor = when {
        emphasised -> MaterialTheme.colorScheme.onErrorContainer
        accent -> MaterialTheme.colorScheme.onPrimary
        success -> onSuccess
        muted -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val pill = modifier
        .clip(RoundedCornerShape(50))
        .background(
            when {
                emphasised -> MaterialTheme.colorScheme.errorContainer
                accent -> MaterialTheme.colorScheme.primary
                success -> successSurface
                muted -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.secondaryContainer
            },
        )
    if (icon == null) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = pill.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    } else {
        Row(
            modifier = pill.padding(start = 6.dp, end = 8.dp, top = 2.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(11.dp))
            Text(text = text, style = MaterialTheme.typography.labelSmall, color = contentColor)
        }
    }
}

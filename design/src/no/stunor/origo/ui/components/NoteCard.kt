package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.alertColor

/** Én knapp i et [NoteCard]. [busy] viser at handlingen pågår og stenger knappen så lenge. */
data class NoteAction(
    val label: String,
    val onClick: () -> Unit,
    val testTag: String? = null,
    val busy: Boolean = false,
)

/**
 * Et lite kort med noe arrangøren bør vite, og det hen kan gjøre med det: ikon, en kort tittel, én
 * eller to setninger, og knappene under teksten. Bannergulen, bare svakt — det skal ses, men ikke
 * leses som at noe er galt. «Hentet fra Eventor» ([EventorSourceNote]) er det første; veiviserens
 * tilbud om å opprette klasser fra løypefila det neste. Legg det i innholdet som scroller, ikke i en
 * festet bannerplass.
 */
@Composable
fun NoteCard(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = OrigoIcons.StatusWarning,
    actions: List<NoteAction> = emptyList(),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(alertColor().copy(alpha = 0.22f))
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = if (actions.isEmpty()) 8.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 1.dp).size(18.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // Knappene står under teksten, ikke til høyre for den: der klemte de teksten ned i en
            // smal stripe på fire linjer på en telefon. Forskjøvet så knappeteksten står rett under.
            if (actions.isNotEmpty()) {
                Row(
                    modifier = Modifier.offset(x = (-8).dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actions.forEach { action ->
                        TextButton(
                            onClick = action.onClick,
                            enabled = !action.busy,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = action.testTag?.let { Modifier.testTag(it) } ?: Modifier,
                        ) {
                            if (action.busy) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(action.label)
                        }
                    }
                }
            }
        }
    }
}

package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.backgroundColor
import no.stunor.origo.ui.theme.primaryColor

const val PROMPT_CARD_ACTION_TAG = "prompt-card-action"

/**
 * Kortet på en side som ikke har noe å vise ennå, med det ene brukeren kan gjøre med det: [icon] i en sirkel,
 * [title], en setning om hvorfor, knappen i full bredde og [note] med liten skrift under. Uten [actionLabel]
 * forteller kortet bare hva som mangler.
 *
 * Det er for en tom side, ikke for en beskjed over innhold: den er [NoteCard] eller [ActionBanner], og en tom
 * liste er [EmptyListMessage].
 */
@Composable
fun PromptCard(
    icon: ImageVector,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
    note: String? = null,
) {
    Surface(
        modifier = modifier.widthIn(max = 480.dp).fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 3.dp,
    ) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(84.dp).background(primaryColor().copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = primaryColor(), modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null) {
                Spacer(Modifier.height(16.dp))
                AppButton(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth().testTag(PROMPT_CARD_ACTION_TAG),
                    // Merkevarens egen farge, som resten av kortet; temaets knappefarge i OriGo er en annen.
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor(), contentColor = backgroundColor()),
                ) { Text(actionLabel) }
            }
            if (note != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

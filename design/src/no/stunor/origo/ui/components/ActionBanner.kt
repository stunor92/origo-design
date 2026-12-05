package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A full-width banner that states one thing and offers one way to act on it — a failed save to
 * dismiss, unresolved chip reads to open. Kept as a bar rather than a dialog because it has to stay
 * visible while the operator keeps working.
 *
 * [actionTag] tags the action button so a test can click it without asserting on its text
 * (compose-resources resolve against the JVM's `Locale.getDefault()`, so text assertions are
 * machine-dependent). A banner type that can appear alongside another one has to pass its own:
 * the finish screen shows the save error, the ambiguous and the overwrite banner from three
 * independent states, and a screen-level `onNodeWithTag` would otherwise match all three.
 */
@Composable
fun ActionBanner(
    message: String,
    /** Uten [actionLabel] og [onAction] er banneret en ren beskjed, uten knapp. */
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    actionTag: String = "actionBannerAction",
    containerColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onTertiaryContainer,
    /**
     * The action's text colour: the same as the message by default. The accent colour does not hold
     * 4.5:1 on the tinted grounds (orange on peach, orange on dark red), the message colour does.
     */
    actionColor: Color = contentColor,
) {
    val hasAction = actionLabel != null && onAction != null
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .padding(start = 12.dp, end = if (hasAction) 4.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium,
            // Knappen setter høyden når den finnes; uten den må teksten ha egen luft over og under.
            modifier = Modifier.weight(1f).padding(vertical = if (hasAction) 0.dp else 12.dp),
        )
        if (actionLabel != null && onAction != null) {
            TextButton(
                onClick = onAction,
                modifier = Modifier.testTag(actionTag),
                colors = ButtonDefaults.textButtonColors(contentColor = actionColor),
            ) {
                // Same colour as the message, so the weight is what says «this is the button».
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** [ActionBanner] in the error palette, for a write that did not go through. */
@Composable
fun ErrorActionBanner(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionTag: String = "actionBannerAction",
) {
    ActionBanner(
        message = message,
        actionLabel = actionLabel,
        onAction = onAction,
        modifier = modifier,
        actionTag = actionTag,
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    )
}

package no.stunor.origo.ui.components.image

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.avatarFontSize

const val AVATAR_STACK_ITEM_TAG = "avatar-stack-item"
const val AVATAR_STACK_MORE_TAG = "avatar-stack-more"

/** Ett bilde i [AvatarStack]: adressen, og navnet initialene lages av når bildet mangler. */
data class StackedAvatar(val imageUrl: String?, val name: String)

/**
 * Bilder av flere, delvis over hverandre, og «+2» når det er flere enn [maxCount]. Ett bilde alene står som det er.
 * Ringen som skiller dem har fargen til flaten under, [ringColor].
 */
@Composable
fun AvatarStack(
    avatars: List<StackedAvatar>,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    maxCount: Int = 4,
    ringColor: Color = MaterialTheme.colorScheme.surfaceContainer,
) {
    val hidden = avatars.size - maxCount
    val ring = size / 24
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(-size * 0.2f)) {
        avatars.take(maxCount).forEach { avatar ->
            Box(Modifier.background(ringColor, CircleShape).padding(ring).testTag(AVATAR_STACK_ITEM_TAG)) {
                ImageAvatar(avatar.imageUrl, avatar.name, size = size)
            }
        }
        if (hidden > 0) {
            Box(Modifier.background(ringColor, CircleShape).padding(ring).testTag(AVATAR_STACK_MORE_TAG)) {
                Box(
                    modifier = Modifier.size(size).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    val text = "+$hidden"
                    Text(text, fontSize = avatarFontSize(size, text), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

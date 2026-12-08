package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.backgroundColor

/** Hvor sterkt kortets farge tones inn bak ikonet og bak knappene i et [AccentCard]. */
const val AccentCardTint = 0.12f

/**
 * Én knapp nederst i et [AccentCard]: ikon, tekst og en pil, tonet i kortets farge. [prominent] fyller
 * knappen med fargen, for den ene handlingen kortet finnes for («Meld deg på»). Teksten sier hva
 * knappen gjør, så ikonet og pila er pynt for skjermleseren.
 */
data class AccentCardAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val prominent: Boolean = false,
    val testTag: String? = null,
)

/**
 * Et kort med en egen farge: en lys flate med en stripe i fargen langs venstre kant, [icon] i en tonet
 * sirkel og [title] i fargen. Fargen og ikonet sier hvilket kort det er (start, påmelding, resultat …);
 * alt annet står i vanlig tekstfarge, så kortet leses like lett i lyst og mørkt tema. Bruk en av
 * fargehjelperne i `Color.kt` som [color]. [subtitle] står under tittelen, [content] under den igjen
 * på linje med tittelen, og [actions] nederst i hele bredden. Kortet fyller bredden og har ingen ytre
 * marg; avstanden mellom kortene gir den som legger dem ut.
 */
@Composable
fun AccentCard(
    color: Color,
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: List<AccentCardAction> = emptyList(),
    content: @Composable ColumnScope.() -> Unit = {},
) {
    AccentCard(
        color = color,
        title = title,
        icon = { Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp)) },
        modifier = modifier,
        subtitle = subtitle?.let { text -> { Text(text = text, color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        actions = actions,
        content = content,
    )
}

/**
 * Det samme kortet for det et ikon og en tekst ikke dekker: [icon] er det som står i den tonede
 * sirkelen (for eksempel en [LiveDot]), og [subtitle] det som står under tittelen.
 */
@Composable
fun AccentCard(
    color: Color,
    title: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: (@Composable ColumnScope.() -> Unit)? = null,
    actions: List<AccentCardAction> = emptyList(),
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(modifier = Modifier.width(5.dp).fillMaxHeight().background(color))
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(color.copy(alpha = AccentCardTint)),
                        contentAlignment = Alignment.Center,
                    ) { icon() }
                    Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = color,
                        )
                        subtitle?.invoke(this)
                    }
                }
                // Under tittelen, ikke under ikonet: sirkelen (40) og mellomrommet (12).
                Column(modifier = Modifier.padding(start = 52.dp), content = content)
                if (actions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    actions.forEach { AccentCardButton(it, color) }
                }
            }
        }
    }
}

@Composable
private fun AccentCardButton(action: AccentCardAction, color: Color) {
    val container = if (action.prominent) color else color.copy(alpha = AccentCardTint)
    val content = if (action.prominent) backgroundColor() else color
    AppButton(
        onClick = action.onClick,
        modifier = action.testTag?.let { Modifier.testTag(it) } ?: Modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
    ) {
        Icon(imageVector = action.icon, contentDescription = null, tint = content)
        Spacer(modifier = Modifier.padding(start = 10.dp))
        Text(text = action.label, color = content, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.weight(1.0f))
        Icon(imageVector = OrigoIcons.ArrowRight, contentDescription = null, tint = content)
    }
}

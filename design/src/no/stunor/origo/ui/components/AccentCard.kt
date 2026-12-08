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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.backgroundColor

/** Hvor sterkt kortets farge tones inn bak ikonet i [AccentCard] og bak [AccentCardButton]. */
const val AccentCardTint = 0.12f

/**
 * Et kort med en egen farge: en lys flate med en stripe i fargen langs venstre kant, ikonet i en
 * tonet sirkel og tittelen i fargen. Fargen sier hvilket kort det er (start, påmelding, resultat …);
 * undertittelen og innholdet står i vanlig tekstfarge, så kortet leses like lett i lyst og mørkt tema.
 * Bruk en av fargehjelperne i `Color.kt` som [color], [AccentCardIcon] i [icon] og [AccentCardButton]
 * for knappene i [content]. Kortet fyller bredden og har ingen ytre marg; avstanden mellom kortene
 * gir den som legger dem ut.
 */
@Composable
fun AccentCard(
    color: Color,
    title: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    subtitle: (@Composable ColumnScope.() -> Unit)? = null,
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
                content()
            }
        }
    }
}

/** Ikonet i sirkelen på et [AccentCard], i kortets farge. */
@Composable
fun AccentCardIcon(icon: ImageVector, color: Color, contentDescription: String? = null) {
    Icon(imageVector = icon, contentDescription = contentDescription, tint = color, modifier = Modifier.size(22.dp))
}

/**
 * Knappen på et [AccentCard]: ikon, tekst og en pil, tonet i kortets farge. [prominent] fyller knappen
 * med fargen, for den ene handlingen kortet finnes for («Meld deg på»); de andre, som lista kortet
 * åpner, er tonet. Teksten sier hva knappen gjør, så ikonet og pila er pynt for skjermleseren med
 * mindre [iconDescription] er gitt.
 */
@Composable
fun AccentCardButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconDescription: String? = null,
    prominent: Boolean = false,
) {
    val container = if (prominent) color else color.copy(alpha = AccentCardTint)
    val content = if (prominent) backgroundColor() else color
    AppButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
    ) {
        Icon(imageVector = icon, contentDescription = iconDescription, tint = content)
        Spacer(modifier = Modifier.padding(start = 10.dp))
        Text(text = label, color = content, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.weight(1.0f))
        Icon(imageVector = OrigoIcons.ArrowRight, contentDescription = null, tint = content)
    }
}

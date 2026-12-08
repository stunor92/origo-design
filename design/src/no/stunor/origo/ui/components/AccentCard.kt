package no.stunor.origo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.backgroundColor

/** Hvor sterkt kortets farge tones inn bak ikonene og bak knappene i et [AccentCard]. */
const val AccentCardTint = 0.12f

/** Hvordan et [AccentCard] bærer fargen sin. */
enum class AccentCardStyle {
    /** En lys flate med en stripe i fargen langs venstre kant; tittel, ikoner og knapper i fargen. */
    Stripe,

    /** Hele kortet i fargen, med tekst, ikoner og knapper i kortets `onColor`. */
    Filled,
}

/** Ett av ikonene foran tittelen i et [AccentCard]. */
sealed interface AccentCardIcon {
    /** Et symbol fra [OrigoIcons], i kortets farge og i en tonet ring hvis kortet har `iconHalo`. */
    class Symbol(val vector: ImageVector, val contentDescription: String? = null) : AccentCardIcon

    /**
     * Et bilde, som en logo, i sine egne farger og aldri i en ring. [height] er høyden; bredden følger
     * bildets eget forhold, så en bred logo blir bred.
     */
    class Picture(val painter: Painter, val contentDescription: String?, val height: Dp = 28.dp) : AccentCardIcon

    /** Det et symbol og et bilde ikke dekker, som en [LiveDot]. Står i ringen som et symbol. */
    class Custom(val content: @Composable () -> Unit) : AccentCardIcon
}

/**
 * Én knapp nederst i et [AccentCard]: ikon, tekst og en pil, tonet i kortets farge. [prominent] fyller
 * knappen, for den ene handlingen kortet finnes for («Meld deg på»). Teksten sier hva knappen gjør,
 * så ikonet og pila er pynt for skjermleseren.
 */
data class AccentCardAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val prominent: Boolean = false,
    val testTag: String? = null,
)

/**
 * Det ene fargede kortet: start, påmelding, resultat, været, kollektivtransport … Fargen og ikonene sier
 * hvilket kort det er; alt annet er likt. [color] er en av fargehjelperne i `Color.kt`, og [style] sier
 * om den står som en stripe langs venstre kant eller fyller kortet. [onColor] er tekst og ikoner oppå
 * fargen når kortet er fylt, og innholdet i en fylt knapp på et stripekort; standarden passer til
 * kortfargene, som er mørke i lyst tema og lyse i mørkt.
 *
 * [icons] står foran tittelen, ett eller flere. Med [iconHalo] står symbolene i en tonet ring; et bilde
 * står aldri i en ring. [subtitle] står under tittelen ([subtitleContent] når en tekst ikke er nok, som
 * en nedtelling), [content] under den igjen på linje med tittelen, og [actions] nederst i hele bredden.
 * Kortet fyller bredden og har ingen ytre marg; avstanden mellom kortene gir den som legger dem ut.
 */
@Composable
fun AccentCard(
    color: Color,
    title: String,
    icons: List<AccentCardIcon>,
    modifier: Modifier = Modifier,
    style: AccentCardStyle = AccentCardStyle.Stripe,
    onColor: Color = backgroundColor(),
    iconHalo: Boolean = true,
    subtitle: String? = null,
    subtitleContent: (@Composable ColumnScope.() -> Unit)? = null,
    actions: List<AccentCardAction> = emptyList(),
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val filled = style == AccentCardStyle.Filled
    val accent = if (filled) onColor else color
    val textColor = if (filled) onColor else MaterialTheme.colorScheme.onSurface
    val secondaryColor = if (filled) onColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (filled) color else MaterialTheme.colorScheme.surface,
        contentColor = textColor,
    ) {
        Column(
            modifier = Modifier
                .drawBehind { if (!filled) drawRect(color, size = Size(StripeWidth.toPx(), size.height)) }
                .padding(start = if (filled) 14.dp else StripeWidth + 12.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        ) {
            HeaderLayout(
                icons = {
                    if (icons.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) { icons.forEach { CardIcon(it, accent, iconHalo) } }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                        )
                        if (subtitle != null) Text(text = subtitle, color = secondaryColor)
                        subtitleContent?.invoke(this)
                    }
                },
                content = { Column(content = content) },
            )
            if (actions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                actions.forEach { AccentCardButton(it, accent = accent, onAccent = if (filled) color else onColor) }
            }
        }
    }
}

private val StripeWidth = 5.dp
private val IconGap = 12.dp

/**
 * Ikonene til venstre, tittelen midt for dem, og innholdet under tittelen på linje med den, uansett
 * hvor brede ikonene er.
 */
@Composable
private fun HeaderLayout(
    icons: @Composable () -> Unit,
    title: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Layout(contents = listOf(icons, title, content)) { (iconMeasurables, titleMeasurables, contentMeasurables), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val iconPlaceables = iconMeasurables.map { it.measure(loose) }
        val iconsWidth = iconPlaceables.maxOfOrNull { it.width } ?: 0
        val iconsHeight = iconPlaceables.maxOfOrNull { it.height } ?: 0
        val gap = if (iconsWidth > 0) IconGap.roundToPx() else 0
        val textWidth = (constraints.maxWidth - iconsWidth - gap).coerceAtLeast(0)
        val textConstraints = Constraints(maxWidth = textWidth)
        val titlePlaceables = titleMeasurables.map { it.measure(textConstraints) }
        val titleHeight = titlePlaceables.maxOfOrNull { it.height } ?: 0
        val contentPlaceables = contentMeasurables.map { it.measure(textConstraints) }
        val contentHeight = contentPlaceables.sumOf { it.height }
        val headHeight = maxOf(iconsHeight, titleHeight)
        layout(constraints.maxWidth, headHeight + contentHeight) {
            iconPlaceables.forEach { it.place(0, (headHeight - it.height) / 2) }
            titlePlaceables.forEach { it.place(iconsWidth + gap, (headHeight - it.height) / 2) }
            var y = headHeight
            contentPlaceables.forEach { it.place(iconsWidth + gap, y); y += it.height }
        }
    }
}

@Composable
private fun CardIcon(icon: AccentCardIcon, accent: Color, halo: Boolean) {
    when (icon) {
        is AccentCardIcon.Picture -> {
            // Size.Unspecified er NaN, og et bilde uten egen størrelse blir kvadratisk.
            val ratio = icon.painter.intrinsicSize.let { size ->
                if (size.width.isFinite() && size.height.isFinite() && size.height > 0f) size.width / size.height else 1f
            }
            Image(
                painter = icon.painter,
                contentDescription = icon.contentDescription,
                modifier = Modifier.height(icon.height).aspectRatio(ratio),
            )
        }
        is AccentCardIcon.Symbol -> Haloed(halo, accent) {
            Icon(
                imageVector = icon.vector,
                contentDescription = icon.contentDescription,
                tint = accent,
                modifier = Modifier.size(if (halo) 22.dp else 28.dp),
            )
        }
        is AccentCardIcon.Custom -> Haloed(halo, accent) { icon.content() }
    }
}

@Composable
private fun Haloed(halo: Boolean, accent: Color, content: @Composable () -> Unit) {
    if (halo) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(accent.copy(alpha = AccentCardTint)),
            contentAlignment = Alignment.Center,
        ) { content() }
    } else {
        content()
    }
}

/** [accent] er knappens farge, [onAccent] innholdet i en fylt ([AccentCardAction.prominent]) knapp. */
@Composable
private fun AccentCardButton(action: AccentCardAction, accent: Color, onAccent: Color) {
    val container = if (action.prominent) accent else accent.copy(alpha = AccentCardTint)
    val content = if (action.prominent) onAccent else accent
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

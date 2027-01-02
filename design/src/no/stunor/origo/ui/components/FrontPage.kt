package no.stunor.origo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.brandSurfaceColor
import no.stunor.origo.ui.theme.backgroundColor
import no.stunor.origo.ui.theme.primaryColor
import no.stunor.origo.ui.web.brandPhoto
import org.jetbrains.compose.resources.painterResource

const val FRONT_PAGE_HERO_TAG = "front-page-hero"
const val FRONT_PAGE_HIGHLIGHT_ACTION_TAG = "front-page-highlight-action"

/** Fra denne bredden står hovedinnholdet og det til siden i hver sin spalte, som på et nettbrett på tvers. */
val FrontPageColumnsMinWidth = 900.dp

private val FrontPageMaxWidth = 1120.dp

/** Så langt det øverste kortet går opp i bildet. */
private val Overlap = 56.dp

/**
 * Forsiden i en app på telefon og nettbrett: merkevarens hovedbilde under statuslinja med logoen og [actions]
 * (kontoknappen, [FrontPageAction]), [highlight] som går opp i bildet, [side] og så [content]. På nett er
 * forsiden `WebLanding`.
 *
 * [highlight] er det ene brukeren mest sannsynlig skal til nå ([FrontPageHighlight]), eller kortet når det ikke er
 * noe å vise ([PromptCard]). [side] er en kort liste, som det som sist var åpent. Begge kan utelates.
 *
 * På telefon står alt under hverandre. Fra [TwoPaneMinWidth] står [highlight] og [side] ved siden av hverandre
 * over [content], og fra [FrontPageColumnsMinWidth] i en spalte til høyre for det. Sida ruller selv, og [notice]
 * står over bildet. [bottomPadding] er plassen til en pluss-knapp.
 */
@Composable
fun FrontPage(
    modifier: Modifier = Modifier,
    brand: OriBrand = LocalOriBrand.current,
    actions: @Composable RowScope.() -> Unit = {},
    highlight: (@Composable () -> Unit)? = null,
    side: (@Composable () -> Unit)? = null,
    notice: (@Composable () -> Unit)? = null,
    bottomPadding: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
        val columns = maxWidth >= FrontPageColumnsMinWidth
        val wide = maxWidth >= TwoPaneMinWidth
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = bottomPadding)) {
            notice?.invoke()
            FrontPageHero(brand, if (wide) 200.dp else 168.dp, actions)
            val page = Modifier.align(Alignment.CenterHorizontally).widthIn(max = FrontPageMaxWidth).fillMaxWidth()
            val top: @Composable (Modifier) -> Unit = { m -> highlight?.let { Box(m.overlapUp(Overlap), contentAlignment = Alignment.TopCenter) { it() } } }
            when {
                columns && (highlight != null || side != null) -> Row(page.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1.4f), content = content)
                    Column(Modifier.weight(1f)) {
                        top(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                        side?.invoke()
                    }
                }
                wide && highlight != null && side != null -> Column(page) {
                    Row(Modifier.padding(horizontal = 8.dp)) {
                        top(Modifier.weight(1f).padding(horizontal = 16.dp))
                        Column(Modifier.weight(1f)) { side() }
                    }
                    content()
                }
                else -> Column(page) {
                    top(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                    side?.invoke()
                    content()
                }
            }
        }
    }
}

@Composable
private fun FrontPageHero(brand: OriBrand, height: Dp, actions: @Composable RowScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().testTag(FRONT_PAGE_HERO_TAG), contentAlignment = Alignment.TopCenter) {
        Image(
            painter = painterResource(brandPhoto(brand)),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
        )
        // Mørkest øverst, der statuslinja, logoen og knappene står.
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.6f), 0.6f to Color.Black.copy(alpha = 0.3f), 1f to Color.Transparent),
            ),
        )
        // Statuslinja telles bare med når ingenting over bildet, som en stripe med et varsel, alt har tatt plassen.
        Box(Modifier.windowInsetsPadding(WindowInsets.statusBars).height(height).widthIn(max = FrontPageMaxWidth).fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BrandLogo(Modifier.height(36.dp), brand = brand, onDark = true)
                Spacer(Modifier.weight(1f))
                actions()
            }
        }
    }
}

/** En rund knapp i bildet på [FrontPage], lesbar på alle hovedbildene. */
@Composable
fun FrontPageAction(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.size(44.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), contentColor = Color.White) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription, Modifier.size(24.dp)) }
    }
}

/**
 * Det ene brukeren mest sannsynlig skal til nå, øverst på [FrontPage], i en tone av merkevarefargen: [label]
 * sier når eller hvorfor («I morgen»), og knappen åpner det.
 */
@Composable
fun FrontPageHighlight(
    label: String,
    title: String,
    text: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier.fillMaxWidth(),
        color = lerp(brandSurfaceColor(), primaryColor(), 0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, primaryColor().copy(alpha = 0.25f)),
        shadowElevation = 4.dp,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = primaryColor())
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            AppButton(
                onClick = onAction,
                modifier = Modifier.fillMaxWidth().testTag(FRONT_PAGE_HIGHLIGHT_ACTION_TAG),
                // Merkevarens egen farge, som resten av kortet; temaets knappefarge i OriGo er en annen.
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor(), contentColor = backgroundColor()),
            ) { Text(actionLabel) }
        }
    }
}

/** Løfter innholdet [by] opp, og trekker det fra høyden, så det ikke blir stående et hull under det. */
internal fun Modifier.overlapUp(by: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val dy = by.roundToPx()
    layout(placeable.width, (placeable.height - dy).coerceAtLeast(0)) { placeable.place(0, -dy) }
}

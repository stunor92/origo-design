package no.stunor.origo.ui.web

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.web_beta

const val WEB_BETA_TAG = "web-beta"

/**
 * Om appen er i beta. Er den det, står «Beta» i en pille ved logoen i [WebTopBar] og i bildet på
 * [WebLanding]. Gi den rundt webappen, som regel med [isBetaVersion] av appens versjon, så forsvinner
 * pillen når appen kommer til 1.0.
 */
val LocalWebBeta = staticCompositionLocalOf { false }

/** En versjon før 1.0 (`0.x.y`) er beta. */
fun isBetaVersion(version: String): Boolean = version.trim().substringBefore('.').toIntOrNull() == 0

/**
 * «Beta» i en pille med kant, i merkevarens farge, eller hvit på [onDark], så den skiller seg fra den
 * fylte pillen for delen av appen. [small] er for toppmenyen på smal skjerm, der logoen tar det meste.
 */
@Composable
internal fun WebBetaPill(height: Dp, onDark: Boolean = false, small: Boolean = false) {
    val color = if (onDark) Color.White else primaryColor()
    Surface(
        modifier = Modifier.height(height).testTag(WEB_BETA_TAG),
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        contentColor = color,
        border = BorderStroke(1.5.dp, color),
    ) {
        Box(Modifier.padding(horizontal = if (small) 6.dp else 10.dp), contentAlignment = Alignment.Center) {
            Text(
                stringResource(Res.string.web_beta).uppercase(),
                style = if (small) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

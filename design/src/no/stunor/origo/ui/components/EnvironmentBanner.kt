package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.alertColor
import no.stunor.origo.ui.theme.onAlertColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.environment_banner_text

const val ENVIRONMENT_BANNER_TAG = "environment-banner"

/**
 * Den gule stripa øverst som sier at appen er koblet til et testmiljø og ikke til produksjon.
 * [label] er miljøet («staging», eller verten ved lokal utvikling); appen avgjør selv hva som er
 * produksjon. Stripa tar statuslinja under seg, så den står helt øverst på telefonen også.
 */
@Composable
fun EnvironmentBanner(label: String, modifier: Modifier = Modifier) {
    AlertStripe(
        text = stringResource(Res.string.environment_banner_text, label),
        modifier = modifier.testTag(ENVIRONMENT_BANNER_TAG),
        underStatusBar = true,
    )
}

/**
 * Den gule stripa med varseltegnet og [text] midt på, som [EnvironmentBanner] og testmiljøet i
 * `WebPageHeader` tegner. Med [underStatusBar] tar den statuslinja under seg.
 */
@Composable
internal fun AlertStripe(text: String, modifier: Modifier = Modifier, underStatusBar: Boolean = false) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(alertColor())
            .then(if (underStatusBar) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(OrigoIcons.StatusWarning, contentDescription = null, tint = onAlertColor(), modifier = Modifier.size(18.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = onAlertColor(),
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Legger [EnvironmentBanner] over [content] når [label] ikke er null, altså når appen ikke er koblet
 * til produksjon. I produksjon tegnes [content] alene, uten noe ekstra rundt, så oppsettet der er
 * urørt. Stripa har tatt statuslinja, så den er brukt opp for innholdet under.
 */
@Composable
fun EnvironmentBannerScaffold(label: String?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (label == null) {
        content()
        return
    }
    Column(modifier.fillMaxSize()) {
        EnvironmentBanner(label)
        Box(Modifier.weight(1f).fillMaxWidth().consumeWindowInsets(WindowInsets.statusBars)) {
            content()
        }
    }
}

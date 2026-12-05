package no.stunor.origo.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.PlatformBackHandler
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.screenScrollableContainer
import no.stunor.origo.ui.theme.primaryColor

/**
 * Bredden et skjema slutter å vokse ved. Et skjema er en kolonne av korte rader, og en rad som blir
 * 1400 px bred er ikke lettere å lese — den er verre: etiketten står i venstre kant og verdien i
 * høyre, med tomrom imellom. Lavere enn [no.stunor.origo.ui.components.TwoPaneMinWidth] sine
 * søskenverdier med vilje: dette er ikke en «når deler vi i to»-terskel, men «hvor bredt skal én
 * kolonne bli».
 */
val FormScreenMaxWidth: Dp = 640.dp

/**
 * En hel skjerm som er ett skjema: den varme `surfaceContainer`-flaten med en sentrert,
 * bredde-begrenset kolonne av [FormSection]-kort oppå — samme formspråk som arrangørsida, løftet ut
 * fordi deltakersida trenger nøyaktig det samme. [onBack] kobler systemtilbake, mens [backLabel] i
 * tillegg tegner en knapp: verten eier vanligvis chrome-en og har allerede en tilbakepil, så den
 * innebygde er opt-in. [maxWidth] slår inn først når vinduet er bredere, og [footer] tegnes nederst i
 * samme kolonne, der en innsendingsknapp hører hjemme.
 */
@Composable
fun FormScreen(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backLabel: String? = null,
    maxWidth: Dp = FormScreenMaxWidth,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    onBack?.let { PlatformBackHandler(enabled = true, onBack = it) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .screenScrollableContainer(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .testTag(FORM_SCREEN_CONTENT_TAG),
        ) {
            if (onBack != null && backLabel != null) {
                FormBackButton(
                    label = backLabel,
                    onClick = onBack,
                    modifier = Modifier.testTag(FORM_BACK_BUTTON_TAG),
                )
            }
            title?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                )
            }
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                )
            }
            content()
            footer?.let {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), content = it)
            }
        }
    }
}

/** Testtag på tilbakeknappen. Etiketten er lokalisert og duger ikke som velger i tester. */
const val FORM_BACK_BUTTON_TAG = "form-back-button"

/** Testtag på selve innholdskolonnen — den [FormScreenMaxWidth] gjelder for. */
const val FORM_SCREEN_CONTENT_TAG = "form-screen-content"

/**
 * Tilbakeknappen [FormScreen] tegner: pil og valgfri tekst i merkefargen, øverst til venstre, som egen
 * composable så en skjerm med sin egen ramme kan bruke den. En `TextButton` framfor en `IconButton`
 * fordi teksten sier hvor knappen fører der en naken pil bare sier at den fører et sted — og
 * treffområdet blir bredere enn en 24 dp-ikonflate.
 */
@Composable
fun FormBackButton(
    onClick: () -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.padding(start = 8.dp, top = 4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = OrigoIcons.CaretLeft,
                contentDescription = null,
                tint = primaryColor(),
                modifier = Modifier.size(18.dp),
            )
            label?.let {
                Text(text = it, style = MaterialTheme.typography.bodyLarge, color = primaryColor())
            }
        }
    }
}

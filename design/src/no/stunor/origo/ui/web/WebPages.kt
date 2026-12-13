package no.stunor.origo.ui.web

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.AlertStripe
import no.stunor.origo.ui.components.form.FormScreenMaxWidth
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.web_privacy_account
import origo.design.generated.resources.web_privacy_origo
import origo.design.generated.resources.web_privacy_pending
import origo.design.generated.resources.web_test_environment

const val WEB_PRIVACY_ORIGO_TAG = "web-privacy-origo"
const val WEB_TEST_ENVIRONMENT_TAG = "web-test-environment"

/** OriGos personvernerklæring, som også gjelder kontoen de andre appene logger inn med. */
const val ORIGO_PRIVACY_URL = "https://ori-go.app/privacy"

/** Bredden på innholdet i toppmenyen og sidetittelen, som i OriGo. */
private val WebPageMaxWidth = 1000.dp

/**
 * Sidetittelen under [WebTopBar], på merkevarens tonede flate. [parent] er lenken tilbake, for eksempel
 * fra én klubb til lista over dem, med [onParent] som går dit. Med [testEnvironment] står den gule
 * «Testmiljø»-stripa øverst; appen avgjør selv hva som er produksjon.
 */
@Composable
fun WebPageHeader(
    title: String,
    parent: String? = null,
    onParent: () -> Unit = {},
    testEnvironment: Boolean = false,
) {
    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onSurface) {
        Column {
            if (testEnvironment) {
                AlertStripe(stringResource(Res.string.web_test_environment), Modifier.testTag(WEB_TEST_ENVIRONMENT_TAG))
            }
            PageTitle(title, parent, onParent)
        }
    }
}

@Composable
private fun PageTitle(title: String, parent: String?, onParent: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = WebPageMaxWidth).fillMaxWidth().padding(horizontal = 16.dp)) {
            parent?.let {
                Row(Modifier.clickable(onClick = onParent), verticalAlignment = Alignment.CenterVertically) {
                    Icon(OrigoIcons.CaretLeft, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, textDecoration = TextDecoration.Underline)
                }
                Spacer(Modifier.height(4.dp))
            }
            Text(title, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

/**
 * Personvernerklæringen til en app som ikke har sin egen ennå. Sier at den kommer, og, i OriMap og
 * OriDrive, at innloggingen er OriGo-kontoen, med lenke til OriGos erklæring ([onOpenOriGoPrivacy]).
 * Titelen står i [WebPageHeader].
 */
@Composable
fun WebPrivacyPlaceholder(onOpenOriGoPrivacy: () -> Unit) {
    val brand = LocalOriBrand.current
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = FormScreenMaxWidth).fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(Res.string.web_privacy_pending, brand.displayName), style = MaterialTheme.typography.bodyLarge)
            if (brand != OriBrand.OriGo) {
                Text(
                    stringResource(Res.string.web_privacy_account),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onOpenOriGoPrivacy, modifier = Modifier.testTag(WEB_PRIVACY_ORIGO_TAG)) {
                    Text(stringResource(Res.string.web_privacy_origo), color = primaryColor())
                }
            }
        }
    }
}

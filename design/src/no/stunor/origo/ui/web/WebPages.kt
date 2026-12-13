package no.stunor.origo.ui.web

import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.AlertStripe
import no.stunor.origo.ui.icons.OrigoIcons
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.web_test_environment

const val WEB_TEST_ENVIRONMENT_TAG = "web-test-environment"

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

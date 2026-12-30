package no.stunor.origo.ui.web

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.form.FormScreenMaxWidth
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.profile_title

const val WEB_SHELL_SCROLL_TAG = "web-shell-scroll"

/** Høyden pluss-knappen tar nederst: 56 dp knapp og 16 dp marg, og litt luft over. */
private val FabClearance = 88.dp

/** Sidetittelen til en side i [WebShell]. [parent] er lenken tilbake, med [onParent] som går dit. */
class WebPage(val title: String, val parent: String? = null, val onParent: () -> Unit = {})

/**
 * Profilen i [WebShell]. Den har samme plass i alle appene: bak kontoknappen i toppmenyen, som kaller [onOpen].
 * [open] er om den vises nå. [subpageTitle] er tittelen til en side under profilen, som får lenken tilbake til den,
 * og null på forsiden. [content] er innholdet, i bredden til et skjema.
 */
class WebProfile(
    val open: Boolean,
    val onOpen: () -> Unit,
    val subpageTitle: String? = null,
    val content: @Composable ColumnScope.() -> Unit,
)

/**
 * Skjelettet webappene deler: toppmenyen, sidetittelen, rullingen og plassen til profilen. Appen eier adressene, og
 * sier hvilken side som vises med [page] og [content].
 *
 * [topBar] er appens [WebTopBar]. Den får det kontoknappen skal gjøre, som gis videre som `onOpenAccount`; null
 * uten [profile]. Er profilen åpen, vises den i stedet for [page] og [content].
 *
 * Uten [page] fyller [content] hele flaten under toppmenyen og ruller selv, som en [WebLanding]. Med den ruller
 * innholdet sammen med tittelen, og starter øverst når [scrollKey] endres: gi adressen til siden. [fab] ligger over
 * rullingen, og siden får plass under det siste kortet. [testEnvironment] er stripa over tittelen.
 */
@Composable
fun WebShell(
    page: WebPage?,
    scrollKey: Any?,
    topBar: @Composable (onOpenAccount: (() -> Unit)?) -> Unit,
    modifier: Modifier = Modifier,
    profile: WebProfile? = null,
    testEnvironment: Boolean = false,
    fab: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val openProfile = profile?.takeIf { it.open }
    val shownPage = if (openProfile == null) page else profilePage(openProfile)
    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
        topBar(profile?.onOpen)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (shownPage == null) {
                Column(Modifier.fillMaxSize(), content = content)
            } else {
                // Bare rullingen er bundet til siden: innholdet beholder tilstanden sin.
                val scroll = key(scrollKey) { rememberScrollState() }
                Column(Modifier.fillMaxSize().testTag(WEB_SHELL_SCROLL_TAG).verticalScroll(scroll)) {
                    WebPageHeader(shownPage.title, shownPage.parent, shownPage.onParent, testEnvironment)
                    if (openProfile != null) WebPageColumn(content = openProfile.content) else content()
                    if (fab != null) Spacer(Modifier.height(FabClearance))
                }
            }
            fab?.invoke(this)
        }
    }
}

@Composable
private fun profilePage(profile: WebProfile): WebPage {
    val title = stringResource(Res.string.profile_title)
    return profile.subpageTitle?.let { WebPage(it, parent = title, onParent = profile.onOpen) } ?: WebPage(title)
}

/** Innholdet på en side i [WebShell], midtstilt og høyst [maxWidth] bredt. */
@Composable
fun WebPageColumn(
    modifier: Modifier = Modifier,
    maxWidth: Dp = FormScreenMaxWidth,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = maxWidth).fillMaxWidth().padding(bottom = 32.dp), content = content)
    }
}

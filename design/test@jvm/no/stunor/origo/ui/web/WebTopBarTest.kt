package no.stunor.origo.ui.web

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Toppmenyen på bred skjerm. Tag-påstander, aldri tekst — se AGENTS.md. */
@OptIn(ExperimentalTestApi::class)
class WebTopBarTest {
    private var language: WebLanguage? = null
    private var openedApp: OriApp? = null
    private var privacy = 0
    private var help = 0
    private var home = 0
    private var accountOpened = 0

    private fun androidx.compose.ui.test.ComposeUiTest.showBar(
        languages: List<WebLanguage>,
        account: Boolean = true,
        width: Dp = 1000.dp,
    ) = setContent {
        OriGoTheme(brand = OriBrand.OriMap) {
            Box(Modifier.requiredWidth(width)) {
                WebTopBar(
                    destinations = listOf(WebDestination("Hjem", OrigoIcons.Overview) { home++ }),
                    languages = languages,
                    language = languages.first(),
                    onLanguage = { language = it },
                    darkMode = null,
                    onDarkMode = {},
                    onOpenHelp = { help++ },
                    onOpenPrivacy = { privacy++ },
                    onOpenApp = { openedApp = it },
                    onOpenAccount = if (account) { { accountOpened++ } } else null,
                )
            }
        }
    }

    @Test
    fun theLanguagePickerIsThereWithOneLanguage() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal))
        onNodeWithTag(WEB_LANGUAGE_TAG).assertIsDisplayed().performClick()
        waitForIdle()
        onAllNodesWithTag(webLanguageItemTag("nb")).assertCountEquals(1)
        onNodeWithTag(webLanguageItemTag("nb")).performClick()
        waitForIdle()
        assertEquals(WebLanguages.Bokmal, language)
    }

    @Test
    fun theAppSwitcherOpensTheOtherApps() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal))
        onNodeWithTag(WEB_APP_SWITCHER_TAG).assertIsDisplayed().performClick()
        waitForIdle()
        OriApps.all.forEach { onNodeWithTag(webAppItemTag(it.brand)).assertIsDisplayed() }
        onNodeWithTag(webAppItemTag(OriBrand.OriGo)).performClick()
        waitForIdle()
        assertEquals(OriBrand.OriGo, openedApp?.brand)
    }

    @Test
    fun helpPrivacyAndThePagesAreButtons() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal))
        onNodeWithTag(WEB_HELP_TAG).performClick()
        onNodeWithTag(WEB_PRIVACY_TAG).performClick()
        onNodeWithTag(webDestinationTag(0)).performClick()
        waitForIdle()
        assertEquals(listOf(1, 1, 1), listOf(help, privacy, home))
    }

    @Test
    fun theAccountButtonOpensTheAccount() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal))
        onNodeWithTag(WEB_ACCOUNT_TAG).assertIsDisplayed().performClick()
        waitForIdle()
        assertEquals(1, accountOpened)
    }

    @Test
    fun noAccountButtonWithoutACallback() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), account = false)
        onAllNodesWithTag(WEB_ACCOUNT_TAG).assertCountEquals(0)
    }

    @Test
    fun theAccountButtonIsVisibleOnANarrowScreen() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), width = 400.dp)
        onNodeWithTag(WEB_ACCOUNT_TAG).assertIsDisplayed()
    }
}

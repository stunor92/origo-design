package no.stunor.origo.ui.web

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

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
        brand: OriBrand = OriBrand.Maps,
        apps: List<OriApp> = OriApps.all,
        currentApp: OriApp? = null,
        beta: Boolean = false,
    ) = setContent {
        OriGoTheme(brand = brand) {
            CompositionLocalProvider(LocalWebBeta provides beta) {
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
                        apps = apps,
                        currentApp = currentApp,
                    )
                }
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

    @Test
    fun theMainAppHasNoSectionPill() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), brand = OriBrand.OriGo, apps = origoApps)
        onAllNodesWithTag(WEB_APP_SECTION_TAG).assertCountEquals(0)
    }

    @Test
    fun theSectionStandsInThePillBesideTheLogo() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), brand = OriBrand.OriGo, apps = origoApps, currentApp = organiser)
        val switcher = onNodeWithTag(WEB_APP_SWITCHER_TAG).getUnclippedBoundsInRoot()
        val pill = onNodeWithTag(WEB_APP_SECTION_TAG, useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()
        val firstPage = onNodeWithTag(webDestinationTag(0)).getUnclippedBoundsInRoot()
        assertTrue(pill.left >= switcher.left && pill.right <= switcher.right, "the pill is part of the app switcher")
        assertTrue(switcher.right <= firstPage.left, "the switcher comes before the pages")
    }

    @Test
    fun noBetaPillOutsideBeta() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal))
        onAllNodesWithTag(WEB_BETA_TAG).assertCountEquals(0)
    }

    @Test
    fun theBetaPillStandsBesideTheLogo() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), beta = true)
        val switcher = onNodeWithTag(WEB_APP_SWITCHER_TAG).getUnclippedBoundsInRoot()
        val pill = onNodeWithTag(WEB_BETA_TAG, useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(pill.left >= switcher.left && pill.right <= switcher.right, "the pill is part of the app switcher")
    }

    @Test
    fun theBetaPillIsVisibleOnANarrowScreen() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), width = 360.dp, brand = OriBrand.Course, beta = true)
        onNodeWithTag(WEB_BETA_TAG, useUnmergedTree = true).assertIsDisplayed()
        val switcher = onNodeWithTag(WEB_APP_SWITCHER_TAG).getUnclippedBoundsInRoot()
        val account = onNodeWithTag(WEB_ACCOUNT_TAG).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(switcher.right <= account.left, "the switcher stays clear of the account button")
    }

    @Test
    fun theSectionPillIsVisibleOnANarrowScreen() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), width = 320.dp, brand = OriBrand.OriGo, apps = origoApps, currentApp = organiser)
        onNodeWithTag(WEB_APP_SECTION_TAG, useUnmergedTree = true).assertIsDisplayed()
        val switcher = onNodeWithTag(WEB_APP_SWITCHER_TAG).getUnclippedBoundsInRoot()
        val account = onNodeWithTag(WEB_ACCOUNT_TAG).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(switcher.right <= account.left, "the switcher stays clear of the account button")
    }

    @Test
    fun theMenuOffersBothPartsOfTheBrand() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), brand = OriBrand.OriGo, apps = origoApps)
        onNodeWithTag(WEB_APP_SWITCHER_TAG).performClick()
        waitForIdle()
        onNodeWithTag(webAppItemTag(OriBrand.OriGo)).assertIsDisplayed()
        onNodeWithTag(webAppItemTag(OriBrand.Maps)).assertIsDisplayed()
        onNodeWithTag(webAppItemTag(OriBrand.OriGo, section = true)).performClick()
        waitForIdle()
        assertEquals(organiser, openedApp)
    }

    @Test
    fun theSectionYouAreInOpensNothing() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), brand = OriBrand.OriGo, apps = origoApps, currentApp = organiser)
        onNodeWithTag(WEB_APP_SWITCHER_TAG).performClick()
        waitForIdle()
        onNodeWithTag(webAppItemTag(OriBrand.OriGo, section = true)).performClick()
        waitForIdle()
        assertNull(openedApp)
    }

    @Test
    fun fromASectionTheMainAppOpens() = runComposeUiTest {
        showBar(listOf(WebLanguages.Bokmal), brand = OriBrand.OriGo, apps = origoApps, currentApp = organiser)
        onNodeWithTag(WEB_APP_SWITCHER_TAG).performClick()
        waitForIdle()
        onNodeWithTag(webAppItemTag(OriBrand.OriGo)).performClick()
        waitForIdle()
        assertEquals(OriApps.OriGo, openedApp)
    }

    private companion object {
        val organiser = OriApp(OriBrand.OriGo, "https://results.ori-go.app", section = "Resultater")
        val origoApps = listOf(OriApps.OriGo, organiser, OriApps.Maps)
    }
}

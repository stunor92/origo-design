package no.stunor.origo.ui.web

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import no.stunor.origo.ui.theme.OriGoTheme

/** Sidetittelen, med og uten testmiljø-stripa. Tag-påstander, aldri tekst — se AGENTS.md. */
@OptIn(ExperimentalTestApi::class)
class WebPageHeaderTest {

    @Test
    fun testmiljoeViserStripa() = runComposeUiTest {
        setContent { OriGoTheme(darkTheme = false) { WebPageHeader("Kartarkiv", testEnvironment = true) } }
        onNodeWithTag(WEB_TEST_ENVIRONMENT_TAG).assertIsDisplayed()
    }

    @Test
    fun produksjonHarIngenStripe() = runComposeUiTest {
        setContent { OriGoTheme(darkTheme = false) { WebPageHeader("Kartarkiv") } }
        onNodeWithTag(WEB_TEST_ENVIRONMENT_TAG).assertDoesNotExist()
    }
}

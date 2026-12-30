package no.stunor.origo.ui.web

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class WebShellTest {

    @Test
    fun kontoknappenAapnerProfilenIStedetForSiden() = runComposeUiTest {
        var open by mutableStateOf(false)
        setContent {
            OriGoTheme {
                WebShell(
                    page = WebPage("Kart"),
                    scrollKey = open,
                    topBar = { onOpen -> Box(Modifier.size(40.dp).testTag("konto").clickable { onOpen!!() }) },
                    profile = WebProfile(open, onOpen = { open = true }) { Text("Profil", Modifier.testTag("profil")) },
                ) { Text("Side", Modifier.testTag("side")) }
            }
        }
        onNodeWithTag("side").assertIsDisplayed()
        onNodeWithTag("profil").assertDoesNotExist()
        onNodeWithTag("konto").performClick()
        onNodeWithTag("profil").assertIsDisplayed()
        onNodeWithTag("side").assertDoesNotExist()
    }

    @Test
    fun enNySideStarterOeverst() = runComposeUiTest {
        var route by mutableStateOf("a")
        setContent {
            OriGoTheme {
                WebShell(page = WebPage(route), scrollKey = route, topBar = {}) {
                    Box(Modifier.height(3000.dp))
                    Text("Bunn", Modifier.testTag("bunn"))
                }
            }
        }
        fun scrolled() = onNodeWithTag(WEB_SHELL_SCROLL_TAG).fetchSemanticsNode()
            .config[SemanticsProperties.VerticalScrollAxisRange].value()
        onNodeWithTag("bunn").performScrollTo()
        assertTrue(scrolled() > 0f)
        route = "b"
        waitForIdle()
        assertEquals(0f, scrolled())
    }

    @Test
    fun utenSidetittelRullerInnholdetSelv() = runComposeUiTest {
        setContent {
            OriGoTheme { WebShell(page = null, scrollKey = null, topBar = {}) { Text("Forside", Modifier.testTag("side")) } }
        }
        onNodeWithTag("side").assertIsDisplayed()
        onNodeWithTag(WEB_SHELL_SCROLL_TAG).assertDoesNotExist()
    }
}

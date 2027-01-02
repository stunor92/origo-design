package no.stunor.origo.ui.desktop

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme
import no.stunor.origo.ui.web.WebLanguages

@OptIn(ExperimentalTestApi::class)
class DesktopShellTest {

    @Test
    fun theMenusOpenAndDoWhatTheySay() = runComposeUiTest {
        val done = mutableListOf<String>()
        setContent {
            OriGoTheme(darkTheme = false, brand = OriBrand.Organiser) {
                DesktopShell(
                    menus = listOf(
                        AppMenu("File", listOf(listOf(MenuEntry("Open", tag = "open") { done += "open" }))),
                        desktopViewMenu(null, {}, WebLanguages.all, WebLanguages.Bokmal, { done += it.code }),
                        desktopGoToMenu({ done += it.brand.name }),
                    ),
                    onOpenAccount = { done += "account" },
                    status = { Text("offline", Modifier.testTag("status")) },
                    notice = { Text("update", Modifier.testTag("notice")) },
                ) { Box(Modifier.testTag("content")) { Text("x") } }
            }
        }
        onNodeWithTag("status").assertIsDisplayed()
        onNodeWithTag("notice").assertIsDisplayed()
        onNodeWithTag("content").assertIsDisplayed()
        onNodeWithTag(menuTag(0)).performClick()
        onNodeWithTag("open").performClick()
        onNodeWithTag(menuTag(1)).performClick()
        onNodeWithTag("desktop-language-sv").performClick()
        onNodeWithTag(menuTag(2)).performClick()
        // Appen man er i, står ikke i lista.
        onNodeWithTag("desktop-app-Organiser").assertDoesNotExist()
        onNodeWithTag("desktop-app-Maps").performClick()
        onNodeWithTag(DESKTOP_ACCOUNT_TAG).performClick()
        assertEquals(listOf("open", "sv", "Maps", "account"), done)
    }
}

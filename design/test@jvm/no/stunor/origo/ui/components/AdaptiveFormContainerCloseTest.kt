package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Dialogen har en synlig lukkeknapp — å trykke utenfor er ikke noe man kan forventes å vite om.
 * Arket har ingen: streken øverst sier selv at det dras ned. Tag-påstander, aldri tekst — se AGENTS.md.
 */
@OptIn(ExperimentalTestApi::class)
class AdaptiveFormContainerCloseTest {

    @Test
    fun theDialogHasACloseButton() = runComposeUiTest {
        var dismissed = 0
        setContent {
            OriGoTheme {
                AdaptiveFormContainer(wide = true, onDismiss = { dismissed++ }) {
                    Text("innhold", modifier = Modifier.testTag("content"))
                }
            }
        }
        onNodeWithTag("content").assertIsDisplayed()
        onNodeWithTag(FORM_CONTAINER_CLOSE_TAG).assertIsDisplayed().performClick()
        waitForIdle()
        assertEquals(1, dismissed)
    }

    @Test
    fun theBottomSheetHasNoCloseButton() = runComposeUiTest {
        setContent {
            OriGoTheme {
                AdaptiveFormContainer(wide = false, onDismiss = {}) {
                    Text("innhold", modifier = Modifier.testTag("content"))
                }
            }
        }
        onNodeWithTag("content").assertIsDisplayed()
        onAllNodesWithTag(FORM_CONTAINER_CLOSE_TAG).assertCountEquals(0)
    }

    @Test
    fun theCloseButtonStaysVisibleAboveALongForm() = runComposeUiTest {
        setContent {
            OriGoTheme {
                AdaptiveFormContainer(wide = true, onDismiss = {}) {
                    Box(Modifier.fillMaxWidth().height(5000.dp))
                }
            }
        }
        onNodeWithTag(FORM_CONTAINER_CLOSE_TAG).assertIsDisplayed()
    }
}

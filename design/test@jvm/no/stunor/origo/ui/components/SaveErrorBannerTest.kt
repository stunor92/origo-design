package no.stunor.origo.ui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class SaveErrorBannerTest {

    @Test
    fun rendersWithTagAndDismisses() = runComposeUiTest {
        var dismissed = 0
        setContent {
            OriGoTheme {
                SaveErrorBanner(onDismiss = { dismissed++ })
            }
        }
        onNodeWithTag("saveErrorBanner").assertIsDisplayed()
        onNodeWithTag("actionBannerAction").performClick()
        assertEquals(1, dismissed)
    }
}

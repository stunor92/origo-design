package no.stunor.origo.ui.components

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class EnvironmentBannerTest {

    @Test
    fun stripaStaarOverInnholdetUtenforProduksjon() = runComposeUiTest {
        setContent {
            OriGoTheme(darkTheme = false) {
                EnvironmentBannerScaffold(label = "staging") { Text("Innhold", Modifier.testTag("content")) }
            }
        }
        onNodeWithTag(ENVIRONMENT_BANNER_TAG).assertIsDisplayed()
        onNodeWithTag("content").assertIsDisplayed()
    }

    @Test
    fun produksjonTegnerBareInnholdet() = runComposeUiTest {
        setContent {
            OriGoTheme(darkTheme = false) {
                EnvironmentBannerScaffold(label = null) { Text("Innhold", Modifier.testTag("content")) }
            }
        }
        onNodeWithTag(ENVIRONMENT_BANNER_TAG).assertDoesNotExist()
        onNodeWithTag("content").assertIsDisplayed()
    }
}

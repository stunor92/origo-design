package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Den store utgaven — veiviseren oppå appen: fyller det meste av vinduet, og innholdet styrer
 * rullingen selv, så en fast bunnrad står nederst uten å rulle bort. Tag-påstander, aldri tekst.
 */
@OptIn(ExperimentalTestApi::class)
class AdaptiveFormContainerLargeTest {

    /** Et panel som eier sin egen rulling: en vektet flate og en fast bunnrad under den. */
    @androidx.compose.runtime.Composable
    private fun androidx.compose.foundation.layout.ColumnScope.PanelWithFooter() {
        Box(Modifier.weight(1f).fillMaxWidth().testTag("body"))
        Text("bunn", modifier = Modifier.testTag("footer"))
    }

    @Test
    fun theLargeDialogFillsMostOfTheWindowAndKeepsTheFooterInView() = runComposeUiTest {
        setContent {
            OriGoTheme {
                AdaptiveFormContainer(
                    wide = true,
                    onDismiss = {},
                    size = FormContainerSize.Large,
                    scrollContent = false,
                ) {
                    PanelWithFooter()
                }
            }
        }
        // Bredere enn den vanlige dialogens 560 dp.
        onNodeWithTag("body").assertWidthIsAtLeast(700.dp)
        onNodeWithTag("footer").assertIsDisplayed()
    }

    @Test
    fun theLargeDialogShowsItsTitleBesideTheCloseButton() = runComposeUiTest {
        var dismissed = 0
        setContent {
            OriGoTheme {
                AdaptiveFormContainer(
                    wide = true,
                    onDismiss = { dismissed++ },
                    size = FormContainerSize.Large,
                    scrollContent = false,
                    title = { Text("Løpet", modifier = Modifier.testTag("title")) },
                ) {
                    PanelWithFooter()
                }
            }
        }
        onNodeWithTag("title").assertIsDisplayed()
        onNodeWithTag(FORM_CONTAINER_CLOSE_TAG).assertIsDisplayed().performClick()
        waitForIdle()
        assertEquals(1, dismissed)
    }

    @Test
    fun theLargeSheetKeepsTheFooterInView() = runComposeUiTest {
        setContent {
            OriGoTheme {
                AdaptiveFormContainer(
                    wide = false,
                    onDismiss = {},
                    size = FormContainerSize.Large,
                    scrollContent = false,
                    title = { Text("Løpet", modifier = Modifier.testTag("title")) },
                ) {
                    PanelWithFooter()
                }
            }
        }
        onNodeWithTag("title").assertIsDisplayed()
        onNodeWithTag("footer").assertIsDisplayed()
    }

    @Test
    fun inlineContentThatScrollsItselfKeepsTheFooterInView() = runComposeUiTest {
        setContent {
            OriGoTheme {
                CompositionLocalProvider(LocalInlineFormContainer provides true) {
                    AdaptiveFormContainer(
                        wide = false,
                        onDismiss = {},
                        size = FormContainerSize.Large,
                        scrollContent = false,
                    ) {
                        PanelWithFooter()
                    }
                }
            }
        }
        onNodeWithTag("footer").assertIsDisplayed()
    }
}

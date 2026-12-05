package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class ExpandableFabTest {

    /** Med flere valg folder knappen seg ut, og et valg gjør sitt og legger valgene sammen igjen. */
    @Test
    fun severalActionsExpandAndCollapseAfterAChoice() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setContent {
            OriGoTheme {
                Box(Modifier.fillMaxSize()) {
                    ExpandableFab(
                        actions = listOf(
                            FabAction("Påmeldingsavgift", null, tag = "a") { chosen += "a" },
                            FabAction("Parkering", null, tag = "b") { chosen += "b" },
                        ),
                        contentDescription = "Ny",
                    )
                }
            }
        }

        onAllNodesWithTag("b").assertCountEquals(0)
        onNodeWithTag(EXPANDABLE_FAB_TAG).performClick()
        onNodeWithTag("b").performClick()
        waitForIdle()

        assertEquals(listOf("b"), chosen)
        onAllNodesWithTag("b").assertCountEquals(0)
    }

    /** Ett valg: knappen gjør det med en gang, uten å folde seg ut. */
    @Test
    fun aSingleActionRunsAtOnce() = runComposeUiTest {
        var runs = 0
        setContent {
            OriGoTheme {
                Box(Modifier.fillMaxSize()) {
                    ExpandableFab(actions = listOf(FabAction("Påmeldingsavgift", null, tag = "a") { runs++ }), contentDescription = "Ny")
                }
            }
        }

        onNodeWithTag(EXPANDABLE_FAB_TAG).performClick()

        assertEquals(1, runs)
        onAllNodesWithTag("a").assertCountEquals(0)
    }
}

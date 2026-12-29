package no.stunor.origo.ui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class UsageCardTest {
    private val parts = listOf(UsagePart("Kart", 400), UsagePart("Filer", 100))

    @Test
    fun knappenOgKortetHarHverSinHandling() = runComposeUiTest {
        var opened = 0
        var bought = 0
        setContent {
            OriGoTheme(darkTheme = false) {
                UsageCard("Lagring", parts, 500, blocked = true, note = "Stoppet", actionLabel = "Kjøp", onAction = { bought++ }, onClick = { opened++ })
            }
        }
        onNodeWithTag(USAGE_CARD_NOTE_TAG, useUnmergedTree = true).assertIsDisplayed()
        onNodeWithTag(USAGE_CARD_ACTION_TAG).performClick()
        assertEquals(1 to 0, bought to opened)
    }

    @Test
    fun utenHandlingErDetIngenKnapp() = runComposeUiTest {
        setContent { OriGoTheme(darkTheme = false) { UsageCard("Lagring", parts, 5000) } }
        onAllNodesWithTag(USAGE_CARD_ACTION_TAG).assertCountEquals(0)
        onAllNodesWithTag(USAGE_CARD_NOTE_TAG, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun tallSomIkkeKomKanHentesPåNytt() = runComposeUiTest {
        var retries = 0
        setContent { OriGoTheme(darkTheme = false) { UsageCardFailed("Lagring", onRetry = { retries++ }) } }
        onNodeWithTag(USAGE_CARD_RETRY_TAG).performClick()
        assertEquals(1, retries)
    }
}

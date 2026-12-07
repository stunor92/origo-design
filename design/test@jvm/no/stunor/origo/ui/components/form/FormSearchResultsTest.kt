package no.stunor.origo.ui.components.form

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
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class FormSearchResultsTest {

    @Test
    fun idleDrawsNothing() = runComposeUiTest {
        setContent { OriGoTheme { FormSection { FormSearchResults<String>(SearchState.Idle) { hit, _ -> Text(hit) } } } }
        onAllNodesWithTag(FORM_SEARCH_NO_HITS_TAG).assertCountEquals(0)
        onAllNodesWithTag(FORM_SEARCH_SEARCHING_TAG).assertCountEquals(0)
    }

    @Test
    fun searchingShowsTheSpinnerRowAndNotNoHits() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { OriGoTheme { FormSection { FormSearchResults<String>(SearchState.Searching) { hit, _ -> Text(hit) } } } }
        mainClock.advanceTimeBy(100)
        onNodeWithTag(FORM_SEARCH_SEARCHING_TAG).assertIsDisplayed()
        onAllNodesWithTag(FORM_SEARCH_NO_HITS_TAG).assertCountEquals(0)
    }

    @Test
    fun anEmptyAnswerSaysNoHits() = runComposeUiTest {
        setContent { OriGoTheme { FormSection { FormSearchResults<String>(SearchState.Found(emptyList())) { hit, _ -> Text(hit) } } } }
        onNodeWithTag(FORM_SEARCH_NO_HITS_TAG).assertIsDisplayed()
    }

    @Test
    fun failedSaysSo() = runComposeUiTest {
        setContent { OriGoTheme { FormSection { FormSearchResults<String>(SearchState.Failed) { hit, _ -> Text(hit) } } } }
        onNodeWithTag(FORM_SEARCH_FAILED_TAG).assertIsDisplayed()
    }

    @Test
    fun aCutListEndsWithTheMoreNoteAndEveryHitGetsADivider() = runComposeUiTest {
        val dividers = mutableListOf<Boolean>()
        setContent {
            OriGoTheme {
                FormSection {
                    FormSearchResults(SearchState.Found(listOf("a", "b"), total = 5)) { hit, divider ->
                        dividers += divider
                        Text(hit, Modifier.testTag("hit-$hit"))
                    }
                }
            }
        }
        onNodeWithTag("hit-a").assertIsDisplayed()
        onNodeWithTag(FORM_SEARCH_MORE_TAG).assertIsDisplayed()
        assertEquals(listOf(true, true), dividers.takeLast(2))
    }

    @Test
    fun theLastHitHasNoDividerUnlessRowsFollow() = runComposeUiTest {
        val dividers = mutableListOf<Boolean>()
        setContent {
            OriGoTheme {
                FormSection {
                    FormSearchResults(SearchState.Found(listOf("a", "b"))) { hit, divider ->
                        dividers += divider
                        Text(hit)
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(listOf(true, false), dividers.takeLast(2))
        onAllNodesWithTag(FORM_SEARCH_MORE_TAG).assertCountEquals(0)
    }

    @Test
    fun theClearButtonOnTheChosenRowClears() = runComposeUiTest {
        var cleared = 0
        setContent { OriGoTheme { FormSection { FormChosenRow(onClear = { cleared++ }) { Text("Ås IL") } } } }
        onNodeWithTag(FORM_CHOSEN_CLEAR_TAG).performClick()
        assertEquals(1, cleared)
    }
}

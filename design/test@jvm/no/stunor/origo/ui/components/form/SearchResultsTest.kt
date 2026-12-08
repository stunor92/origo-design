package no.stunor.origo.ui.components.form

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.components.ListPrimaryText
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class SearchResultsTest {

    private fun androidx.compose.ui.test.ComposeUiTest.show(state: SearchState<String>, onPick: (String) -> Unit = {}) {
        setContent {
            OriGoTheme {
                SearchResults(
                    state = state,
                    onPick = onPick,
                    selectable = { it != "Per" },
                    hitTag = { "hit-$it" },
                ) { ListPrimaryText(it) }
            }
        }
    }

    @Test
    fun aHitIsPickedAndOneThatCannotBeChosenStandsWithoutAClick() = runComposeUiTest {
        var picked: String? = null
        show(SearchState.Found(listOf("Kari", "Per"))) { picked = it }
        onNodeWithTag("hit-Per").assertHasNoClickAction()
        onNodeWithTag("hit-Kari").assertHasClickAction().performClick()
        assertEquals("Kari", picked)
    }

    @Test
    fun nothingIsDrawnBeforeASearch() = runComposeUiTest {
        show(SearchState.Idle)
        onAllNodesWithTag(FORM_SEARCH_NO_HITS_TAG).assertCountEquals(0)
        onAllNodesWithTag(FORM_SEARCH_SEARCHING_TAG).assertCountEquals(0)
    }

    @Test
    fun aCutListSaysHowManyThereAre() = runComposeUiTest {
        show(SearchState.Found(listOf("Kari"), total = 12))
        onNodeWithTag(FORM_SEARCH_MORE_TAG).assertIsDisplayed()
    }

    @Test
    fun anEmptyAnswerSaysNoHits() = runComposeUiTest {
        show(SearchState.Found(emptyList()))
        onNodeWithTag(FORM_SEARCH_NO_HITS_TAG).assertIsDisplayed()
    }
}

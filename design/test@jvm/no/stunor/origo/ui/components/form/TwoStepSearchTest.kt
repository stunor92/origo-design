package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.components.ListPrimaryText
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class TwoStepSearchTest {

    private val clubs = listOf("Ås IL", "Asker SK")
    private val members = mapOf("Ås IL" to listOf("Kari", "Ola"), "Asker SK" to listOf("Per"))

    private fun androidx.compose.ui.test.ComposeUiTest.show(onSelect: (String, String) -> Unit = { _, _ -> }) {
        setContent {
            OriGoTheme {
                TwoStepSearchContent<String, String>(
                    scrollHits = true,
                    groupPlaceholder = "Klubb",
                    groupSections = { query ->
                        listOf(SearchSection(null, searchState(query, clubs.filter { it.contains(query) }, minLength = 0)))
                    },
                    groupContent = { club -> ListPrimaryText(club) },
                    itemPlaceholder = { "Medlem" },
                    itemState = { club, query -> searchState(query, members[club].orEmpty().filter { it.contains(query) }) },
                    itemContent = { name -> ListPrimaryText(name) },
                    onSelect = onSelect,
                    groupLeading = null,
                    itemLeading = null,
                    itemTrailing = null,
                    itemSelectable = { true },
                    groupTag = { "club-$it" },
                    itemTag = { "member-$it" },
                    clearGroupLabel = "Velg en annen klubb",
                    initialGroup = null,
                    initialQuery = "",
                    groupExtra = null,
                    itemExtra = null,
                    autoFocus = false,
                )
            }
        }
    }

    @Test
    fun theGroupFirstThenTheItemAmongItsRows() = runComposeUiTest {
        var picked: Pair<String, String>? = null
        show { club, member -> picked = club to member }
        onNodeWithTag(TWO_STEP_GROUP_SEARCH_TAG).performTextInput("Ås")
        onAllNodesWithTag("club-Asker SK").assertCountEquals(0)
        onNodeWithTag("club-Ås IL").performClick()
        onNodeWithTag(TWO_STEP_CHOSEN_GROUP_TAG).assertIsDisplayed()
        onNodeWithTag(TWO_STEP_ITEM_SEARCH_TAG).performTextInput("Ka")
        onAllNodesWithTag("member-Ola").assertCountEquals(0)
        onNodeWithTag("member-Kari").performClick()
        assertEquals("Ås IL" to "Kari", picked)
    }

    @Test
    fun clearingTheGroupGivesTheGroupSearchBack() = runComposeUiTest {
        show()
        onNodeWithTag("club-Asker SK").performClick()
        onNodeWithTag(FORM_CHOSEN_CLEAR_TAG).performClick()
        onAllNodesWithTag(TWO_STEP_CHOSEN_GROUP_TAG).assertCountEquals(0)
        onNodeWithTag(TWO_STEP_GROUP_SEARCH_TAG).assertIsDisplayed()
    }

    @Test
    fun theInlineSearchLiesInAColumnThatScrolls() = runComposeUiTest {
        var picked: Pair<String, String>? = null
        setContent {
            OriGoTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TwoStepSearch<String, String>(
                        groupPlaceholder = "Klubb",
                        groupSections = { query ->
                            listOf(SearchSection(null, searchState(query, clubs.filter { it.contains(query) }, minLength = 0)))
                        },
                        groupContent = { club -> ListPrimaryText(club) },
                        itemPlaceholder = { "Medlem" },
                        itemState = { club, query -> searchState(query, members[club].orEmpty().filter { it.contains(query) }) },
                        itemContent = { name -> ListPrimaryText(name) },
                        onSelect = { club, member -> picked = club to member },
                        groupTag = { "club-$it" },
                        itemTag = { "member-$it" },
                        initialQuery = "Pe",
                        autoFocus = false,
                    )
                }
            }
        }
        onNodeWithTag("club-Asker SK").performClick()
        // Søket i andre steg starter på [initialQuery], så treffene står klare.
        onNodeWithTag("member-Per").performClick()
        assertEquals("Asker SK" to "Per", picked)
    }
}

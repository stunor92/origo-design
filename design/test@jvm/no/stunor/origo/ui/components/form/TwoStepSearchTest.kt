package no.stunor.origo.ui.components.form

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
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
                    groupPlaceholder = "Klubb",
                    groupSections = { query ->
                        listOf(SearchSection(null, searchState(query, clubs.filter { it.contains(query) }, minLength = 0)))
                    },
                    groupRow = { club, divider, select ->
                        FormSearchHitRow(onClick = select, divider = divider, modifier = Modifier.testTag("club-$club")) {
                            ListPrimaryText(club)
                        }
                    },
                    chosenGroup = { club -> ListPrimaryText(club) },
                    itemPlaceholder = { "Medlem" },
                    itemState = { club, query -> searchState(query, members[club].orEmpty().filter { it.contains(query) }) },
                    itemRow = { name, divider, select ->
                        FormSearchHitRow(onClick = select, divider = divider, modifier = Modifier.testTag("member-$name")) {
                            ListPrimaryText(name)
                        }
                    },
                    onSelect = onSelect,
                    chosenGroupLeading = null,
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
}

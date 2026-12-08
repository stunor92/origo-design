package no.stunor.origo.ui.components.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import no.stunor.origo.ui.components.ListPrimaryText
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class FormSearchPickerTest {

    private val people = listOf("Kari Nordmann", "Ola Nordmann", "Per Hansen")

    private fun androidx.compose.ui.test.ComposeUiTest.show(initial: String? = null): () -> String? {
        var chosen by mutableStateOf(initial)
        setContent {
            OriGoTheme {
                FormSection {
                    FormSearchPicker(
                        chosen = chosen,
                        onChosenChange = { chosen = it },
                        placeholder = "Søk på navn",
                        search = { query -> searchState(query, people.filter { it.contains(query) }) },
                        modifier = Modifier.testTag("picker"),
                        selectable = { it != "Ola Nordmann" },
                        hitTag = { "hit-$it" },
                    ) { ListPrimaryText(it) }
                }
            }
        }
        return { chosen }
    }

    @Test
    fun aTapOpensTheSearchAndAHitIsChosen() = runComposeUiTest {
        val chosen = show()
        onAllNodesWithTag(FORM_SEARCH_PICKER_INPUT_TAG).assertCountEquals(0)
        onNodeWithTag("picker").performClick()
        onNodeWithTag(FORM_SEARCH_PICKER_INPUT_TAG).performTextInput("Nord")
        onAllNodesWithTag("hit-Per Hansen").assertCountEquals(0)
        onNodeWithTag("hit-Kari Nordmann").performClick()
        assertEquals("Kari Nordmann", chosen())
        onAllNodesWithTag(FORM_SEARCH_PICKER_INPUT_TAG).assertCountEquals(0)
    }

    @Test
    fun aHitThatCannotBeChosenStaysInTheList() = runComposeUiTest {
        val chosen = show()
        onNodeWithTag("picker").performClick()
        onNodeWithTag(FORM_SEARCH_PICKER_INPUT_TAG).performTextInput("Ola")
        onNodeWithTag("hit-Ola Nordmann").performClick()
        assertNull(chosen())
    }

    @Test
    fun aTapOnTheDimmedFormClosesTheSearchWithoutChoosing() = runComposeUiTest {
        val chosen = show()
        onNodeWithTag("picker").performClick()
        onNodeWithTag(FORM_SEARCH_PICKER_SCRIM_TAG).performClick()
        onAllNodesWithTag(FORM_SEARCH_PICKER_INPUT_TAG).assertCountEquals(0)
        assertNull(chosen())
    }

    @Test
    fun theCrossTakesTheChoiceAway() = runComposeUiTest {
        val chosen = show(initial = "Per Hansen")
        onNodeWithTag(FORM_CHOSEN_CLEAR_TAG).performClick()
        assertNull(chosen())
    }
}

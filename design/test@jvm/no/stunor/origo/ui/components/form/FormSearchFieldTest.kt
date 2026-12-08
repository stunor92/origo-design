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
import no.stunor.origo.ui.components.PlatformSearchBar
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Søkeraden tegnes av tekstfeltet selv, så testtaggen kallstedet setter, er feltet man skriver i.
 * Appenes tester skriver i søket gjennom sin egen tag.
 */
@OptIn(ExperimentalTestApi::class)
class FormSearchFieldTest {

    @Test
    fun theCallersTagIsTheFieldInAForm() = runComposeUiTest {
        var query by mutableStateOf("")
        setContent {
            OriGoTheme {
                FormSection {
                    FormSearchField(query = query, onQueryChange = { query = it }, placeholder = "Søk", modifier = Modifier.testTag("search"))
                }
            }
        }
        onNodeWithTag("search").performTextInput("Gul")
        assertEquals("Gul", query)
    }

    @Test
    fun theCallersTagIsTheFieldOnItsOwn() = runComposeUiTest {
        var query by mutableStateOf("")
        setContent {
            OriGoTheme { PlatformSearchBar(query = query, onQueryChange = { query = it }, modifier = Modifier.testTag("search")) }
        }
        onNodeWithTag("search").performTextInput("nabo")
        assertEquals("nabo", query)
    }

    @Test
    fun theClearButtonShowsWithTextAndEmptiesTheSearch() = runComposeUiTest {
        var query by mutableStateOf("")
        setContent {
            OriGoTheme { PlatformSearchBar(query = query, onQueryChange = { query = it }, modifier = Modifier.testTag("search")) }
        }
        onAllNodesWithTag(FORM_CLEAR_FIELD_TAG).assertCountEquals(0)
        onNodeWithTag("search").performTextInput("Ås")
        onNodeWithTag(FORM_CLEAR_FIELD_TAG).performClick()
        assertEquals("", query)
    }
}

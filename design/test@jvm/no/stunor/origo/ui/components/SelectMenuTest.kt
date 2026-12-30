package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

/**
 * Nedtrekksmenyen bak et valg i et skjema. Tag-påstander, aldri tekst — se AGENTS.md.
 */
@OptIn(ExperimentalTestApi::class)
class SelectMenuTest {

    private enum class Form { DRAWN, FREE, MASS }

    private fun options(vararg forms: Form) =
        forms.map { SelectorOption(value = it, label = it.name, testTag = "opt:${it.name}") }

    @Test
    fun theOptionsAppearOnlyWhileTheMenuIsOpenAndAChoiceIsReported() = runComposeUiTest {
        var selected: Form? by mutableStateOf<Form?>(Form.DRAWN)
        setContent {
            OriGoTheme {
                SelectMenu(
                    options = options(Form.DRAWN, Form.FREE, Form.MASS),
                    selected = selected,
                    onSelect = { selected = it },
                )
            }
        }
        // Lukket meny: ankeret står der, valgene finnes ikke.
        onNodeWithTag(SELECT_MENU_TAG).assertIsDisplayed()
        onAllNodesWithTag("opt:FREE").assertCountEquals(0)

        onNodeWithTag(SELECT_MENU_TAG).performClick()
        onNodeWithTag("opt:FREE").performClick()
        waitForIdle()

        assertEquals(Form.FREE, selected)
        // Valget lukker menyen igjen.
        onAllNodesWithTag("opt:MASS").assertCountEquals(0)
    }

    /** Ingen av valgene er valgt — det er nettopp tilstanden [OptionSelector] ikke kan tegne. */
    @Test
    fun anUnknownSelectionStillLeavesAMenuToOpen() = runComposeUiTest {
        var selected: Form? by mutableStateOf<Form?>(null)
        setContent {
            OriGoTheme {
                SelectMenu(
                    options = options(Form.DRAWN, Form.FREE),
                    selected = selected,
                    onSelect = { selected = it },
                    placeholder = "Blandet",
                )
            }
        }
        onNodeWithTag(SELECT_MENU_TAG).assertIsDisplayed().performClick()
        onNodeWithTag("opt:DRAWN").performClick()
        waitForIdle()

        assertEquals(Form.DRAWN, selected)
    }

    /**
     * En undertekst står under etiketten i menyen, bare for valgene som har en, og ikke i ankeret:
     * der står bare etiketten til det valgte.
     */
    @Test
    fun aSupportingLineStandsUnderTheLabelOnlyInTheMenu() = runComposeUiTest {
        setContent {
            OriGoTheme {
                SelectMenu(
                    options = listOf(
                        SelectorOption(Form.DRAWN, "Trukket", supportingText = "Etter loddtrekning", testTag = "opt:DRAWN"),
                        SelectorOption(Form.FREE, "Fri", testTag = "opt:FREE"),
                    ),
                    selected = Form.DRAWN,
                    onSelect = {},
                )
            }
        }
        onAllNodesWithTag(SELECT_MENU_SUPPORTING_TAG, useUnmergedTree = true).assertCountEquals(0)

        onNodeWithTag(SELECT_MENU_TAG).performClick()
        waitForIdle()
        onAllNodesWithTag(SELECT_MENU_SUPPORTING_TAG, useUnmergedTree = true).assertCountEquals(1)
    }

    /** Avslått meny åpner ikke: verdien er en visning, ikke et valg. */
    @Test
    fun aDisabledMenuDoesNotOpen() = runComposeUiTest {
        setContent {
            OriGoTheme {
                SelectMenu(
                    options = options(Form.DRAWN, Form.FREE),
                    selected = Form.DRAWN,
                    onSelect = {},
                    enabled = false,
                )
            }
        }
        onNodeWithTag(SELECT_MENU_TAG).performClick()
        waitForIdle()
        onAllNodesWithTag("opt:FREE").assertCountEquals(0)
    }

    /** Logoen og flagget står bare i menyen: ankeret viser etiketten alene. */
    @Test
    fun leadingContentStandsOnlyInTheMenu() = runComposeUiTest {
        setContent {
            OriGoTheme {
                SelectMenu(
                    options = options(Form.DRAWN, Form.FREE).map { option ->
                        option.copy(
                            supportingText = "Undertekst",
                            leading = { Box(Modifier.size(24.dp).testTag("logo")) },
                            supportingLeading = { Box(Modifier.size(16.dp).testTag("flag")) },
                        )
                    },
                    selected = Form.DRAWN,
                    onSelect = {},
                )
            }
        }
        onAllNodesWithTag("logo", useUnmergedTree = true).assertCountEquals(0)
        onAllNodesWithTag("flag", useUnmergedTree = true).assertCountEquals(0)

        onNodeWithTag(SELECT_MENU_TAG).performClick()
        onAllNodesWithTag("logo", useUnmergedTree = true).assertCountEquals(2)
        onAllNodesWithTag("flag", useUnmergedTree = true).assertCountEquals(2)
    }
}

package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * [MatrixCell] / [MatrixHeaderCell]: fastbreie celler i en matrise. Poenget med komponenten er at
 * overskrifta og verdicellene under den leser SAMME breidde, så kolonnene ikke kan skli fra
 * hverandre — det er det første testen låser.
 */
@OptIn(ExperimentalTestApi::class)
class MatrixCellTest {

    @Test
    fun headerAndBodyCellsShareTheSameFixedWidth() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    Row { MatrixHeaderCell(text = "L1", modifier = Modifier.testTag("header")) }
                    Row { MatrixCell(text = "A", onClick = {}, modifier = Modifier.testTag("cell")) }
                    Row { MatrixCell(text = "B", onClick = {}, width = 120.dp, modifier = Modifier.testTag("wide")) }
                }
            }
        }
        onNodeWithTag("header").assertWidthIsEqualTo(MatrixCellWidth)
        onNodeWithTag("cell").assertWidthIsEqualTo(MatrixCellWidth)
        onNodeWithTag("wide").assertWidthIsEqualTo(120.dp)
    }

    @Test
    fun selectedStateIsExposedToSemantics() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Row {
                    MatrixCell(text = "A", onClick = {}, selected = true, modifier = Modifier.testTag("on"))
                    MatrixCell(text = "—", onClick = {}, selected = false, modifier = Modifier.testTag("off"))
                }
            }
        }
        onNodeWithTag("on").assertIsSelected()
        onNodeWithTag("off").assertIsNotSelected()
    }

    @Test
    fun aCellWithoutAnActionHasNoClickAndOneWithClicks() = runComposeUiTest {
        var clicks = 0
        setContent {
            OriGoTheme {
                Row {
                    MatrixCell(text = "—", onClick = null, modifier = Modifier.testTag("dead"))
                    MatrixCell(text = "A", onClick = { clicks++ }, modifier = Modifier.testTag("live"))
                }
            }
        }
        onNodeWithTag("dead").assertHasNoClickAction()
        onNodeWithTag("live").assertHasClickAction().performClick()
        assertEquals(1, clicks)
    }
}

package no.stunor.origo.ui.components.form

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

/** «Koble til» som en rad med oransje tekst, slik iOS-skjemaet viser en handling — ikke en knapp over hele bredden. */
@OptIn(ExperimentalTestApi::class)
class FormActionRowTest {

    @Test
    fun the_row_runs_its_action() = runComposeUiTest {
        var runs = 0
        setContent { OriGoTheme { FormActionRow("Koble til", modifier = Modifier.testTag("action"), onClick = { runs++ }) } }
        onNodeWithTag("action").performClick()
        assertEquals(1, runs)
    }

    @Test
    fun a_disabled_row_does_nothing() = runComposeUiTest {
        var runs = 0
        setContent {
            OriGoTheme { FormActionRow("Koble til", modifier = Modifier.testTag("action"), enabled = false, onClick = { runs++ }) }
        }
        onNodeWithTag("action").assertIsNotEnabled().performClick()
        assertEquals(0, runs)
    }
}

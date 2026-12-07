package no.stunor.origo.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * [ControlSymbol] tegner orienteringssymbolet selv i stedet for å låne et ikon som ligner. Det
 * kan ikke pikselsammenliknes her, men to ting kan bindes: at hver form faktisk komponerer, og
 * at symbolet bærer sin egen beskrivelse — det ER opplysningen om posttype for en skjermleser,
 * siden radene ikke skriver «mål» noe sted.
 */
@OptIn(ExperimentalTestApi::class)
class ControlSymbolTest {

    @Test
    fun `every marker shape composes`() = runComposeUiTest {
        ControlMarkerShape.entries.forEach { shape ->
            setContent {
                OriGoTheme {
                    ControlSymbol(shape = shape, contentDescription = null, modifier = Modifier.testTag("symbol"))
                }
            }
            onNodeWithTag("symbol").assertExists()
        }
    }

    @Test
    fun `the symbol carries its own description`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                ControlSymbol(shape = ControlMarkerShape.DoubleRing, contentDescription = "Mål")
            }
        }
        onAllNodesWithContentDescription("Mål").assertCountEquals(1)
    }
}

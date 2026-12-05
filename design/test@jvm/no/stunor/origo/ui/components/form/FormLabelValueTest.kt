package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Fester oppførselen lange verdier fikk etter at «Dato» ble brukket til «D / at / o» på en telefon:
 * en verdi som ikke får plass ved siden av etiketten faller ned på egen linje i stedet for å presse
 * etiketten sammen. Tekstene her er skrevet rett inn, ikke hentet fra ressurser, så de er de samme
 * uansett hvilket språk maskinen kjører i.
 */
@OptIn(ExperimentalTestApi::class)
class FormLabelValueTest {

    private val rowWidth = 220.dp
    private val label = "Dato"
    private val longValue = "7. aug. 2026, 00:00 - 9. aug. 2026, 00:00"
    private val shortValue = "I dag"

    @Test
    fun `en verdi som ikke får plass faller ned under etiketten`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    Box(Modifier.width(rowWidth).testTag("long")) {
                        FormLabelValue(label = label, value = longValue)
                    }
                    // Målestokken: den samme etiketten i en rad der verdien får plass.
                    Box(Modifier.width(rowWidth).testTag("short")) {
                        FormLabelValue(label = label, value = shortValue)
                    }
                }
            }
        }

        val squeezed = onNode(hasText(label) and hasAnyAncestor(hasTestTag("long")))
            .getUnclippedBoundsInRoot()
        val reference = onNode(hasText(label) and hasAnyAncestor(hasTestTag("short")))
            .getUnclippedBoundsInRoot()
        val value = onNodeWithText(longValue).getUnclippedBoundsInRoot()

        // Etiketten er like høy som når den står ved siden av en kort verdi — altså én linje, ikke
        // en kolonne av bokstaver.
        assertEquals(
            (reference.bottom - reference.top).value,
            (squeezed.bottom - squeezed.top).value,
            0.5f,
        )
        assertTrue(
            value.top.value >= squeezed.bottom.value - 0.5f,
            "verdien skal stå under etiketten, ikke ved siden av den",
        )
    }

    @Test
    fun `en verdi som får plass står på samme linje ytterst til høyre`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                // Kolonnen er ikke pynt: [OriGoTheme] legger innholdet i en Surface som fyller
                // skjermen og sender min-bredda si videre til barnet sitt, så en bredde satt rett
                // under temaet blir overstyrt til full bredde. Kolonnen tar imot den i stedet.
                Column {
                    Box(Modifier.width(rowWidth).testTag("row")) {
                        FormLabelValue(label = label, value = shortValue)
                    }
                }
            }
        }

        val row = onNodeWithTag("row").getUnclippedBoundsInRoot()
        val labelBounds = onNodeWithText(label).getUnclippedBoundsInRoot()
        val valueBounds = onNodeWithText(shortValue).getUnclippedBoundsInRoot()

        assertTrue(valueBounds.left.value > labelBounds.right.value, "verdien skal stå etter etiketten")
        assertEquals(row.right.value, valueBounds.right.value, 1f)
    }
}

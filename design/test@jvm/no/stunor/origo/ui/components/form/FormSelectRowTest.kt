package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.components.SelectorOption
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * En lang verdi i menyen skal ikke presse etiketten så smal at et ord brekkes midt i («Publi / ceras»
 * på svensk). Etiketten beholder plassen sin, og verdien bryter på ordgrenser ved siden av. Tekstene
 * er skrevet rett inn, så de er de samme uansett språket maskinen kjører i.
 */
@OptIn(ExperimentalTestApi::class)
class FormSelectRowTest {

    @Test
    fun aLongValueDoesNotBreakTheLabelMidWord() {
        val cases = listOf(
            "Publiceras" to "När den sista löparen har startat",
            "Publish" to "When the last runner has started",
        )
        for ((label, value) in cases) {
            for (width in listOf(260, 300, 340)) {
                runComposeUiTest {
                    setContent {
                        OriGoTheme {
                            Box(modifier = Modifier.requiredWidth(width.dp)) {
                                FormSelectRow(
                                    label = label,
                                    options = listOf(SelectorOption(1, value)),
                                    selected = 1,
                                    onSelect = {},
                                )
                            }
                        }
                    }
                    val layouts = mutableListOf<TextLayoutResult>()
                    onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode()
                        .config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
                    assertEquals(1, layouts.single().lineCount, "«$label» står på én linje ved $width dp")
                }
            }
        }
    }
}

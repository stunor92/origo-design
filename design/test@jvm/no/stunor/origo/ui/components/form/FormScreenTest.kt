package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Fester [FormScreen] — den delte rammen deltakerskjemaene og arrangørens skjemaspråk deler — på de to
 * egenskapene som kan gå i stykker uten at noen merker det: skjemaet skal slutte å vokse på brede
 * vinduer, og den innebygde tilbakeknappen skal være opt-in, siden verten som regel har sin egen.
 */
@OptIn(ExperimentalTestApi::class)
class FormScreenTest {

    @Test
    fun `kolonnen slutter å vokse på et bredt vindu`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                // Bevisst mye bredere enn FormScreenMaxWidth: uten widthIn ville innholdet fylt
                // hele bredden her.
                Box(modifier = Modifier.width(1400.dp)) {
                    FormScreen {
                        FormSection { FormValueRow(label = "Klubb", value = "IL Gneist", divider = false) }
                    }
                }
            }
        }

        onNodeWithTag(FORM_SCREEN_CONTENT_TAG).assertWidthIsEqualTo(FormScreenMaxWidth)
    }

    @Test
    fun `tilbakeknappen tegnes bare når kallstedet ber om den`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                FormScreen(onBack = {}) {
                    FormSection { FormValueRow(label = "Klubb", value = "IL Gneist", divider = false) }
                }
            }
        }

        // onBack alene wirer bare systemtilbake — verten eier chrome-en.
        onNodeWithTag(FORM_BACK_BUTTON_TAG).assertDoesNotExist()
    }

    @Test
    fun `med en etikett tegnes tilbakeknappen og den kaller onBack`() = runComposeUiTest {
        var backs = 0
        setContent {
            OriGoTheme {
                FormScreen(onBack = { backs++ }, backLabel = "Tilbake") {
                    FormSection { FormValueRow(label = "Klubb", value = "IL Gneist", divider = false) }
                }
            }
        }

        onNodeWithTag(FORM_BACK_BUTTON_TAG).performClick()

        assertEquals(1, backs)
    }

    @Test
    fun `skjermen ruller, så en lang seksjonsliste ikke låser innsendingsknappen under skjermkanten`() =
        runComposeUiTest {
            setContent {
                OriGoTheme {
                    FormScreen(footer = { Text("Meld på", modifier = Modifier.testTag("footer")) }) {
                        repeat(30) { index ->
                            FormSection(header = "Seksjon $index") {
                                FormValueRow(label = "Rad", value = "$index", divider = false)
                            }
                        }
                    }
                }
            }

            onNode(hasScrollAction()).assertExists()
        }
}

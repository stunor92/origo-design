package no.stunor.origo.ui.components.form

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Tallfeltene var de vanskeligste feltene i appen å redigere, og verst med tommelen: de leste
 * teksten sin rett ut av modellen, så alt som ikke var et lagrbart tall — tomt, «0», et halvskrevet
 * tall — forsvant i det det ble skrevet. Testene her holder på regelen som fikser alle tre: mens
 * fingeren står i feltet, er teksten i feltet fasit.
 */
@OptIn(ExperimentalTestApi::class)
class FormNumberRowTest {

    @Test
    fun `et felt som må ha et tall kan likevel tømmes for å skrives om`() = runComposeUiTest {
        val value = mutableStateOf(60)
        setContent {
            OriGoTheme {
                FormSection {
                    FormIntRow(
                        label = "Intervall",
                        value = value.value,
                        // Et felt som ikke kan stå tomt lar null ligge — akkurat som skjermene gjør.
                        onValueChange = { seconds -> seconds?.let { value.value = it } },
                        range = 1..Int.MAX_VALUE,
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").performTextClearance()
        // Feltet spratt før dette tilbake til «60» i samme øyeblikk, og neste tastetrykk ga «609».
        onNodeWithTag("field").assertTextEquals("")
        assertEquals(60, value.value, "et tomt felt er ingen verdi og skal ikke lagres")

        onNodeWithTag("field").performTextInput("9")
        onNodeWithTag("field").assertTextEquals("9")
        assertEquals(9, value.value)
    }

    @Test
    fun `null lagres der null er et gyldig svar`() = runComposeUiTest {
        val value = mutableStateOf(4)
        setContent {
            OriGoTheme {
                FormSection {
                    FormIntRow(
                        label = "Opprop",
                        value = value.value,
                        onValueChange = { minutes -> minutes?.let { value.value = it } },
                        range = 0..60,
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").performTextReplacement("0")
        assertEquals(0, value.value, "0 er innenfor feltets område og skal nå modellen")
        onNodeWithTag("field").assertTextEquals("0")
    }

    @Test
    fun `et tall utenfor området blir stående mens det skrives, men lagres ikke`() = runComposeUiTest {
        var saved: Int? = null
        setContent {
            OriGoTheme {
                FormSection {
                    FormIntRow(
                        label = "Intervall",
                        value = 60,
                        onValueChange = { seconds -> saved = seconds },
                        range = 1..Int.MAX_VALUE,
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").performTextReplacement("0")
        // Sifferet får stå — ellers kunne ingen skrive «10» — men det når ikke modellen.
        onNodeWithTag("field").assertTextEquals("0")
        assertNull(saved, "0 er utenfor området og skal ikke lagres")

        onNodeWithTag("field").performTextInput("1")
        assertEquals(1, saved, "«01» er 1, og 1 er innenfor")
    }

    @Test
    fun `feltet henter tilbake den lagrede verdien når fokuset går ut`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                FormSection {
                    FormIntRow(
                        label = "Intervall",
                        value = 60,
                        onValueChange = {},
                        range = 1..Int.MAX_VALUE,
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").performTextClearance()
        onNodeWithTag("field").assertTextEquals("")

        // Ferdig-tasten slipper fokuset. En redigering som aldri ble gyldig skal forkastes synlig,
        // ikke bli stående som en løgn om hva som er lagret.
        onNodeWithTag("field").performImeAction()
        waitForIdle()
        onNodeWithTag("field").assertTextEquals("60")
    }

    @Test
    fun `et sent svar fra modellen stjeler ikke tegn fra den som skriver`() = runComposeUiTest {
        val value = mutableStateOf(60)
        setContent {
            OriGoTheme {
                FormSection {
                    FormIntRow(
                        label = "Intervall",
                        value = value.value,
                        onValueChange = {},
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").performTextReplacement("12")
        // Svaret på et TIDLIGERE tastetrykk kommer tilbake fra viewmodellen etter det neste. Før
        // dette overskrev det feltet, og «12» ble til «1» midt i tastingen.
        runOnIdle { value.value = 1 }
        waitForIdle()
        onNodeWithTag("field").assertTextEquals("12")
    }

    @Test
    fun `et helt desimaltall vises uten punktum-null`() = runComposeUiTest {
        val value = mutableStateOf(5.0)
        setContent {
            OriGoTheme {
                FormSection {
                    FormDecimalRow(
                        label = "Reserve",
                        value = value.value,
                        onValueChange = { percent -> percent?.let { value.value = it } },
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        // «5.0» i feltet gjorde neste tastetrykk til «5.05»: halen hører til Double.toString(),
        // ikke til tallet arrangøren skrev.
        onNodeWithTag("field").assertTextEquals("5")

        onNodeWithTag("field").performTextReplacement("50")
        assertEquals(50.0, value.value)

        // Verdien feltet henter tilbake fra modellen ved fokustap bærer heller ingen hale — det er
        // den veien halen kom inn i feltet i utgangspunktet.
        onNodeWithTag("field").performImeAction()
        waitForIdle()
        onNodeWithTag("field").assertTextEquals("50")
    }

    @Test
    fun `kommaet fra det nordiske tastaturet overlever i desimalfeltet`() = runComposeUiTest {
        var saved: Double? = null
        setContent {
            OriGoTheme {
                FormSection {
                    FormDecimalRow(
                        label = "Reserve",
                        value = null,
                        onValueChange = { saved = it },
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").performTextInput("5,5")
        onNodeWithTag("field").assertTextEquals("5,5")
        assertEquals(5.5, saved, "kommaet skal leses som desimalskille, ikke kastes")
    }
}

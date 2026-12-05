package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.hasImeAction
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Holder på det som gjør et skjemafelt mulig å treffe med en finger. Feltet var lenge bare så høyt
 * som tekstlinjen sin, så halve raden var død for berøring og markøren havnet et annet sted enn der
 * fingeren traff — nettopp når noen skulle rette en skrivefeil midt i et navn.
 */
@OptIn(ExperimentalTestApi::class)
class FormTextRowTest {

    @Test
    fun `feltet er like høyt som raden det ligger i`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                FormSection {
                    FormTextRow(
                        label = "Navn",
                        value = "Alle",
                        onValueChange = {},
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").assertHeightIsAtLeast(FormRowMinHeight)
    }

    @Test
    fun `tømmeknappen kommer først når feltet har fokus, og tømmer det`() = runComposeUiTest {
        var latest = "Alle"
        setContent {
            OriGoTheme {
                var text by remember { mutableStateOf("Alle") }
                FormSection {
                    FormTextRow(
                        label = "Navn",
                        value = text,
                        onValueChange = { text = it; latest = it },
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        // useUnmergedTree: knappen ligger inne i tekstfeltets dekorasjon, og tekstfeltet slår
        // sammen semantikken til alt under seg — i det flettede treet finnes ikke knappen som
        // egen node. Fingeren treffer den likevel; treffet avgjøres av layout, ikke av semantikk.
        // Uten fokus er raden ren: knappen hører til redigeringen, ikke til visningen.
        onAllNodesWithTag(FORM_CLEAR_FIELD_TAG, useUnmergedTree = true).assertCountEquals(0)

        // Trykket er det raden handler om — at feltet lar seg treffe. performTextInput ber i
        // tillegg om fokus via semantikken, så testen henger ikke på at klikket alene gjør det.
        onNodeWithTag("field").performClick()
        onNodeWithTag("field").performTextInput("!")

        onNodeWithTag(FORM_CLEAR_FIELD_TAG, useUnmergedTree = true).performClick()

        assertEquals("", latest)
    }

    @Test
    fun `fingeren som gir feltet fokus legger markøren bakerst`() = runComposeUiTest {
        var latest = "Alle"
        setContent {
            OriGoTheme {
                var text by remember { mutableStateOf("Alle") }
                FormSection {
                    FormTextRow(
                        label = "Navn",
                        value = text,
                        onValueChange = { text = it; latest = it },
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        // Berøring og ikke performClick, som klikker med en mus på desktop — og en mus skal treffe
        // der den sikter. Midten av feltet er tomrommet til venstre for den høyrejusterte teksten,
        // akkurat der en finger treffer, og der markøren havnet foran teksten før.
        onNodeWithTag("field").performTouchInput { click() }
        onNodeWithTag("field").performTextInput("s")

        assertEquals("Alles", latest)
    }

    @Test
    fun `et nytt fingertrykk i et felt med fokus plasserer markøren der det traff`() = runComposeUiTest {
        var latest = "Alle"
        setContent {
            OriGoTheme {
                var text by remember { mutableStateOf("Alle") }
                FormSection {
                    FormTextRow(
                        label = "Navn",
                        value = text,
                        onValueChange = { text = it; latest = it },
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").performTouchInput { click() }
        // Et sekund imellom, ellers er de to trykkene et dobbelttrykk — og det velger ordet.
        mainClock.advanceTimeBy(1_000)
        // Det andre trykket er rettingen: det skal lande der det traff, her foran teksten.
        onNodeWithTag("field").performTouchInput { click() }
        onNodeWithTag("field").performTextInput("B")

        assertEquals("BAlle", latest)
    }

    @Test
    fun `et museklikk plasserer markøren der pilen sto`() = runComposeUiTest {
        var latest = "Alle"
        setContent {
            OriGoTheme {
                var text by remember { mutableStateOf("Alle") }
                FormSection {
                    FormTextRow(
                        label = "Navn",
                        value = text,
                        onValueChange = { text = it; latest = it },
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").performMouseInput { click() }
        onNodeWithTag("field").performTextInput("B")

        assertEquals("BAlle", latest)
    }

    @Test
    fun `et tekstfelt ber om Ferdig-tasten`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                FormSection {
                    FormTextRow(
                        label = "Navn",
                        value = "Alle",
                        onValueChange = {},
                        fieldModifier = Modifier.testTag("field"),
                    )
                }
            }
        }

        onNodeWithTag("field").assert(hasImeAction(ImeAction.Done))
    }

    /**
     * En lang postliste i «Ny løype» (#930): på én linje ruller feltet til slutten, og de første
     * kodene — de som oftest er feil — står utenfor. Med `singleLine = false` brytes teksten, og
     * feltet vokser i høyden i stedet.
     */
    @Test
    fun `et flerlinjefelt bryter lang tekst i stedet for å rulle den bort`() = runComposeUiTest {
        val codes = (31..50).joinToString(" ")
        setContent {
            OriGoTheme {
                // Bredden til en telefon. Boksen løsner rotens faste mål, ellers fyller kolonnen
                // hele testvinduet og teksten får plass på én linje.
                Box(Modifier.fillMaxSize()) {
                    Column(Modifier.width(390.dp)) {
                        FormSection {
                            FormTextRow(
                                label = "Postkoder",
                                value = codes,
                                onValueChange = {},
                                fieldModifier = Modifier.testTag("single"),
                            )
                            FormTextRow(
                                label = "Postkoder",
                                value = codes,
                                onValueChange = {},
                                singleLine = false,
                                divider = false,
                                fieldModifier = Modifier.testTag("multi"),
                            )
                        }
                    }
                }
            }
        }

        val single = onNodeWithTag("single").getBoundsInRoot().height
        val multi = onNodeWithTag("multi").getBoundsInRoot().height
        assertTrue(multi > single, "flerlinjefeltet er $multi høyt, enlinjefeltet $single")
    }

    /**
     * #1379: tømmeknappen kom og gikk med fokuset, og i et flerlinjefelt gjorde den raden 22 px
     * høyere — polstringen lå rundt hele raden, også rundt knappen. Et klikk rett etter skrivingen
     * flyttet fokuset, raden krympet mens trykket var nede, og et ark med feltet øverst flyttet
     * knappen under fingeren. Raden må være like høy med og uten knappen.
     */
    @Test
    fun `tømmeknappen endrer ikke høyden på raden`() = runComposeUiTest {
        lateinit var clearFocus: () -> Unit
        setContent {
            OriGoTheme {
                val focusManager = LocalFocusManager.current
                clearFocus = { focusManager.clearFocus() }
                var text by remember { mutableStateOf("") }
                FormSection {
                    FormTextRow(
                        label = "Postkoder",
                        value = text,
                        onValueChange = { text = it },
                        singleLine = false,
                        modifier = Modifier.testTag("multiRow"),
                        fieldModifier = Modifier.testTag("multi"),
                    )
                    FormTextRow(
                        label = "Navn",
                        value = "Alle",
                        onValueChange = {},
                        divider = false,
                        modifier = Modifier.testTag("singleRow"),
                    )
                }
            }
        }

        val withoutButton = onNodeWithTag("multiRow").getBoundsInRoot().height
        onNodeWithTag("multi").performClick()
        onNodeWithTag("multi").performTextInput("31")
        onAllNodesWithTag(FORM_CLEAR_FIELD_TAG, useUnmergedTree = true).assertCountEquals(1)
        val withButton = onNodeWithTag("multiRow").getBoundsInRoot().height
        runOnIdle { clearFocus() }
        onAllNodesWithTag(FORM_CLEAR_FIELD_TAG, useUnmergedTree = true).assertCountEquals(0)
        val afterwards = onNodeWithTag("multiRow").getBoundsInRoot().height

        assertEquals(withoutButton, withButton)
        assertEquals(withButton, afterwards)
        // ... og et flerlinjefelt med én linje er like høyt som et enlinjefelt.
        assertEquals(onNodeWithTag("singleRow").getBoundsInRoot().height, withButton)
    }
}

package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * To egenskaper ved [FormRow] som begge kom av at radene fikk mer enn en etikett i seg (#896,
 * #898), og som begge bor her framfor å overstyres per rad: skillelinjas innrykk, og navnet på
 * radtrykket.
 */
@OptIn(ExperimentalTestApi::class)
class FormRowTest {

    /**
     * Skillelinja skal flukte med TEKSTEN, ikke starte under det som står foran den. Med et fast
     * innrykk lå linja under en 36 dp leading-avatar — kosmetisk, men det traff de fleste listene i
     * arrangør-appen samtidig.
     *
     * Målt mot innholdets egen venstrekant og ikke mot en konstant: det er nettopp koblingen
     * mellom de to som er egenskapen. Skrus innrykket tilbake til et fast tall, faller denne.
     */
    @Test
    fun `skillelinja flukter med teksten når raden har en leading-slot`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    FormRow(
                        divider = true,
                        leading = { Box(modifier = Modifier.size(36.dp)) },
                    ) {
                        Text("Anne Testesen", modifier = Modifier.testTag("row-content"))
                    }
                }
            }
        }

        val content = onNodeWithTag("row-content").getUnclippedBoundsInRoot()
        val divider = onNodeWithTag(FORM_ROW_DIVIDER_TAG, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(content.left.value, divider.left.value, 0.5f)
    }

    /** Uten leading-slot er innrykket radens eget sideinnrykk — der teksten også starter. */
    @Test
    fun `en rad uten leading-slot beholder det gamle innrykket`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    FormRow(divider = true) {
                        Text("Anne Testesen", modifier = Modifier.testTag("row-content"))
                    }
                }
            }
        }

        val divider = onNodeWithTag(FORM_ROW_DIVIDER_TAG, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(FormRowHorizontalPadding.value, divider.left.value, 0.5f)
        val content = onNodeWithTag("row-content").getUnclippedBoundsInRoot()
        assertEquals(content.left.value, divider.left.value, 0.5f)
    }

    /**
     * #896: en klikkbar rad uten etikett annonseres bare som «klikkbar». Etiketten sendes helt
     * gjennom til `Modifier.clickable`, slik at enhver rad i begge appene kan navngi trykket sitt.
     */
    @Test
    fun `onClickLabel når fram til klikk-handlingen`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                FormRow(
                    onClick = {},
                    onClickLabel = "Marker som møtt",
                    modifier = Modifier.testTag("labelled-row"),
                ) {
                    Text("Anne Testesen")
                }
            }
        }

        val action = onNodeWithTag("labelled-row").fetchSemanticsNode().config[SemanticsActions.OnClick]
        assertEquals("Marker som møtt", action.label)
    }

    /** Uten etikett er handlingen fortsatt der — bare navnløs, som før. */
    @Test
    fun `en rad uten onClickLabel er fortsatt klikkbar`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                FormRow(onClick = {}, modifier = Modifier.testTag("plain-row")) {
                    Text("Anne Testesen")
                }
            }
        }

        val action = onNodeWithTag("plain-row").fetchSemanticsNode().config[SemanticsActions.OnClick]
        assertNull(action.label)
    }
}

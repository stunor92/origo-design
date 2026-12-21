package no.stunor.origo.ui.components.form

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.components.SECTION_HEADER_STATUS_TAG
import no.stunor.origo.ui.components.SectionStatus
import no.stunor.origo.ui.components.SectionHeader
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Fester luften mellom [FormSection]-kortene: avstanden kom lenge fra [SectionHeader] alene, så en
 * skjerm bygget av headerløse seksjoner fikk kortene limt rett på hverandre. Begge egenskapene som
 * holder det i sjakk er her — headerløse seksjoner bærer luften selv, og seksjoner med overskrift får
 * den ikke to ganger.
 */
@OptIn(ExperimentalTestApi::class)
class FormSectionTest {

    @Test
    fun `to seksjoner uten overskrift får luft mellom seg`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    FormSection { TaggedRow("first") }
                    FormSection { TaggedRow("second") }
                }
            }
        }

        val first = onNodeWithTag("first").getUnclippedBoundsInRoot()
        val second = onNodeWithTag("second").getUnclippedBoundsInRoot()
        assertEquals(FormSectionSpacing.value, (second.top - first.bottom).value, 0.5f)
    }

    @Test
    fun `en seksjon med overskrift får ikke luften to ganger`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    // Målestokken: en naken SectionHeader, som bærer sin egen topp- og bunnluft.
                    SectionHeader(title = "Detaljer", modifier = Modifier.testTag("bare-header"))
                    FormSection { TaggedRow("first") }
                    FormSection(header = "Detaljer") { TaggedRow("second") }
                }
            }
        }

        // Avstanden ned til den neste seksjonens første rad skal være overskriften og INGENTING
        // mer. Legger seksjonen på sin egen luft i tillegg, blir avstanden 20 dp for stor akkurat
        // der den var riktig fra før.
        val header = onNodeWithTag("bare-header").getUnclippedBoundsInRoot()
        val first = onNodeWithTag("first").getUnclippedBoundsInRoot()
        val second = onNodeWithTag("second").getUnclippedBoundsInRoot()
        assertEquals((header.bottom - header.top).value, (second.top - first.bottom).value, 0.5f)
    }

    /** En velger over kortet — metoden i «Utstyr» — står mellom overskriften og kortet, ikke inne i kortet. */
    @Test
    fun above_stands_between_the_header_and_the_card() = runComposeUiTest {
        setContent {
            OriGoTheme {
                FormSection(
                    header = "Brikkeleser",
                    headerTestTag = "header",
                    above = { androidx.compose.material3.Text("pill", Modifier.testTag("above")) },
                ) {
                    androidx.compose.material3.Text("row", Modifier.testTag("row"))
                }
            }
        }
        val header = onNodeWithTag("header").getUnclippedBoundsInRoot()
        val above = onNodeWithTag("above").getUnclippedBoundsInRoot()
        val row = onNodeWithTag("row").getUnclippedBoundsInRoot()
        kotlin.test.assertTrue(header.bottom <= above.top, "above sits under the header")
        kotlin.test.assertTrue(above.bottom < row.top, "the card starts under above")
    }

    @Test
    fun `en seksjon sier hvor den står med merket ved overskriften`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    FormSection(header = "Fakturering", headerStatus = SectionStatus.Attention) { TaggedRow("first") }
                }
            }
        }
        val mark = onNodeWithTag(SECTION_HEADER_STATUS_TAG).getUnclippedBoundsInRoot()
        val row = onNodeWithTag("first").getUnclippedBoundsInRoot()
        // Merket hører til overskriften, over kortet, ikke til en rad i det.
        assertTrue(mark.bottom <= row.top)
    }

    @Test
    fun `en seksjon som kan slås sammen har også merket`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                FormSection(header = "Avansert", headerStatus = SectionStatus.Done, expanded = false) { TaggedRow("first") }
            }
        }
        // Overskriften er én trykkflate når seksjonen kan slås sammen, så merket står i det uflettede treet.
        onNodeWithTag(SECTION_HEADER_STATUS_TAG, useUnmergedTree = true).assertExists()
    }

    @Test
    fun `uten status har seksjonen ikke noe merke`() = runComposeUiTest {
        setContent { OriGoTheme { FormSection(header = "Detaljer") { TaggedRow("first") } } }
        onNodeWithTag(SECTION_HEADER_STATUS_TAG).assertDoesNotExist()
    }
}

/** Én rad å måle fra — testtaggen ligger på selve raden, ikke på seksjonen som polstrer den. */
@Composable
private fun TaggedRow(tag: String) {
    FormValueRow(
        label = "Klubb",
        value = "IL Gneist",
        divider = false,
        modifier = Modifier.testTag(tag),
    )
}

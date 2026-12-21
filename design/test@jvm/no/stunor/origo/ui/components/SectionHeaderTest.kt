package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Merket som sier hvor en del av en skjerm står, ved overskriften dens ([SectionStatus]): det står foran
 * tittelen, og en overskrift med merke er like høy som en uten, så en skjerm ikke flytter seg når en del
 * blir ferdig.
 */
@OptIn(ExperimentalTestApi::class)
class SectionHeaderTest {

    @Test
    fun `uten status står ikke merket`() = runComposeUiTest {
        setContent { OriGoTheme { SectionHeader(title = "Resultatliste") } }
        onNodeWithTag(SECTION_HEADER_STATUS_TAG).assertDoesNotExist()
    }

    @Test
    fun `merket står foran tittelen og gjør ikke overskriften høyere`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    SectionHeader(title = "Resultatliste", modifier = Modifier.testTag("plain"))
                    SectionHeader(title = "Resultatliste", modifier = Modifier.testTag("marked"), status = SectionStatus.Done)
                }
            }
        }
        val plain = onNodeWithTag("plain").getUnclippedBoundsInRoot()
        val marked = onNodeWithTag("marked").getUnclippedBoundsInRoot()
        val mark = onNodeWithTag(SECTION_HEADER_STATUS_TAG).getUnclippedBoundsInRoot()
        assertEquals((plain.bottom - plain.top).value, (marked.bottom - marked.top).value, 0.5f)
        // Merket begynner der tittelen ellers gjør: 4 dp inn, som resten av overskriften.
        assertEquals(4f, (mark.left - marked.left).value, 0.5f)
        assertTrue(mark.top >= marked.top && mark.bottom <= marked.bottom)
    }

    @Test
    fun `hver tilstand har sitt merke`() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Column {
                    SectionStatus.entries.forEach { status ->
                        SectionStatusMark(status, Modifier.testTag("mark-${status.name}"))
                    }
                }
            }
        }
        SectionStatus.entries.forEach { onNodeWithTag("mark-${it.name}").assertExists() }
    }

    @Test
    fun `merket står sammen med merket til høyre`() = runComposeUiTest {
        setContent { OriGoTheme { SectionHeader(title = "Påmeldte", badge = "Alle dager", status = SectionStatus.Attention) } }
        val mark = onNodeWithTag(SECTION_HEADER_STATUS_TAG).getUnclippedBoundsInRoot()
        val badge = onNodeWithTag(SECTION_HEADER_BADGE_TAG).getUnclippedBoundsInRoot()
        assertTrue(mark.right < badge.left)
    }
}

package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class DateLeafTest {

    @Test
    fun everyMonthAndWeekdayHasItsOwnString() {
        assertEquals(12, (1..12).map { monthShort(it) }.toSet().size)
        assertEquals(7, DayOfWeek.entries.map { weekdayShort(it) }.toSet().size)
    }

    @Test
    fun aDayGroupWithADateShowsTheLeafBesideItsRows() = runComposeUiTest {
        setContent {
            OriGoTheme(darkTheme = false) {
                DayGroup(LocalDate(2026, 12, 9)) { Text("Rad", Modifier.testTag("row")) }
            }
        }
        onNodeWithTag(DATE_LEAF_TAG, useUnmergedTree = true).assertIsDisplayed()
        onNodeWithTag("row").assertIsDisplayed()
    }

    @Test
    fun aDayGroupWithoutADateLeavesTheLeafOut() = runComposeUiTest {
        setContent {
            OriGoTheme(darkTheme = false) {
                Column {
                    DayGroup(LocalDate(2026, 12, 9)) { Text("Første") }
                    DayGroup(null) { Text("Samme dag", Modifier.testTag("row")) }
                }
            }
        }
        onAllNodesWithTag(DATE_LEAF_TAG, useUnmergedTree = true).assertCountEquals(1)
        onNodeWithTag("row").assertIsDisplayed()
    }
}

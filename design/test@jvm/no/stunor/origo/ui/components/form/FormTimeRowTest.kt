package no.stunor.origo.ui.components.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import no.stunor.origo.ui.theme.OriGoTheme

private const val ROW_TAG = "startTime"
private val zone = TimeZone.currentSystemDefault()
private val halfMinute = LocalDateTime(2026, 8, 20, 10, 0, 30).toInstant(zone)
private val wholeMinute = LocalDateTime(2026, 8, 20, 10, 0).toInstant(zone)

@Composable
private fun StartTimeRow(value: Instant, onValueChange: (Instant?) -> Unit = {}) {
    FormSection {
        FormTimeRow(
            label = "Starttid",
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.testTag(ROW_TAG),
        )
    }
}

/**
 * Raden er den ene plassen en tildelt starttid både vises og rettes. Med startintervall under
 * minuttet må sekundene fram — ellers står to luker i samme minutt som samme tid — og de må overleve
 * en velger som bare kan time og minutt: et trykk på OK uten å ha endret noe ville ellers flyttet
 * løperen et halvt minutt uten at noen ba om det.
 *
 * Tekstene leses i det umergede treet, og `onNodeWithText` krever eksakt treff, så en rad som falt
 * tilbake til «10:00» ville slått ut på assertionene her.
 */
@OptIn(ExperimentalTestApi::class)
class FormTimeRowTest {

    @Test
    fun `starttid inne i minuttet vises med sekunder`() = runComposeUiTest {
        setContent { OriGoTheme { StartTimeRow(halfMinute) } }

        onNodeWithText("10:00:30", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `hel-minutts starttid vises med sekunder den ogsa`() = runComposeUiTest {
        setContent { OriGoTheme { StartTimeRow(wholeMinute) } }

        onNodeWithText("10:00:00", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `OK uten endring beholder sekundene`() = runComposeUiTest {
        var latest: Instant? = null
        setContent {
            OriGoTheme {
                var current by remember { mutableStateOf(halfMinute) }
                StartTimeRow(current) { picked ->
                    latest = picked
                    picked?.let { current = it }
                }
            }
        }

        onNodeWithTag(ROW_TAG, useUnmergedTree = true).performClick()
        onNodeWithTag("form-time-row-confirm", useUnmergedTree = true).performClick()

        assertEquals(halfMinute, latest)
        onNodeWithText("10:00:30", useUnmergedTree = true).assertExists()
    }
}

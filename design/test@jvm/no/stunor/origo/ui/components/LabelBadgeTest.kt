package no.stunor.origo.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.Modifier
import kotlin.test.Test
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class LabelBadgeTest {

    private fun contrast(a: Color, b: Color): Float {
        val l1 = maxOf(a.luminance(), b.luminance())
        val l2 = minOf(a.luminance(), b.luminance())
        return (l1 + 0.05f) / (l2 + 0.05f)
    }

    @Test
    fun accentBadgeRenders() = runComposeUiTest {
        setContent { OriGoTheme(darkTheme = false) { LabelBadge("Anbefalt", Modifier.testTag("b"), accent = true) } }
        onNodeWithTag("b").assertIsDisplayed()
    }

    @Test
    fun accentTextIsReadableOnPrimaryInBothThemes() = runComposeUiTest {
        val ratios = mutableListOf<Float>()
        for (dark in listOf(false, true)) {
            setContent {
                OriGoTheme(darkTheme = dark) {
                    ratios += contrast(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
        assertTrue(ratios.all { it >= 4.5f }, "accent contrast ratios (light, dark): $ratios")
    }
}

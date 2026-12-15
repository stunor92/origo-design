package no.stunor.origo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

/** Titlene står i OriGo Grotesk; resten av teksten i systemfonten, som før. */
@OptIn(ExperimentalTestApi::class)
class TypographyTest {
    @Test
    fun theTitlesUseOriGoGroteskAndTheRestTheSystemFont() {
        var typography: Typography? = null
        runComposeUiTest {
            setContent { OriGoTheme { typography = MaterialTheme.typography } }
            waitForIdle()
        }
        val t = assertNotNull(typography)
        val grotesk = assertNotNull(t.titleLarge.fontFamily)
        listOf(t.displayLarge, t.displayMedium, t.displaySmall, t.headlineLarge, t.headlineMedium, t.headlineSmall, t.titleLarge).forEach {
            assertEquals(grotesk, it.fontFamily)
            assertEquals(FontWeight.Bold, it.fontWeight)
        }
        assertEquals(Typography.bodyLarge, t.bodyLarge)
        listOf(t.titleMedium, t.titleSmall, t.bodyMedium, t.bodySmall, t.labelLarge, t.labelMedium, t.labelSmall).forEach {
            assertNotEquals(grotesk, it.fontFamily)
        }
    }
}

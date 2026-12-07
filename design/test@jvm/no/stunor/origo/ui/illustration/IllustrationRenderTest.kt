@file:OptIn(ExperimentalTestApi::class)

package no.stunor.origo.ui.illustration

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.awt.image.BufferedImage
import no.stunor.origo.ui.theme.OriGoTheme
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * At alle tegningene tegnes i begge temaer, og at en tegning bare beveger seg når skjermen som viser
 * den, slipper den løs. En stillestående tegning ber aldri om nye bilder, så den kan ikke fryse en
 * test eller et skjermbilde.
 */
class IllustrationRenderTest {
    private var motionBefore = true

    @BeforeTest fun allowMotion() {
        motionBefore = IllustrationMotion.enabled
        IllustrationMotion.enabled = true
    }

    @AfterTest fun restoreMotion() {
        IllustrationMotion.enabled = motionBefore
    }

    @Test fun everyIllustrationDrawsInLightAndDark() = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent {
            OriGoTheme(darkTheme = dark) {
                Column {
                    OrigoIllustration.entries.forEach {
                        Illustration(it, animated = false, modifier = Modifier.width(300.dp))
                    }
                }
            }
        }
        listOf(false, true).forEach { d ->
            dark = d
            waitForIdle()
            OrigoIllustration.entries.forEach {
                assertTrue(onNodeWithTag("illustration-${it.id}").fetchSemanticsNode().size.height > 0)
            }
        }
    }

    @Test fun theDrawingIsDecorationWithoutADescription() = runComposeUiTest {
        setContent { OriGoTheme { Illustration(OrigoIllustration.Entries, animated = false) } }
        onNodeWithTag("illustration-entries").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    @Test fun staticUnlessTheScreenAllowsMotion() = runComposeUiTest {
        setContent { OriGoTheme { Illustration(OrigoIllustration.Courses, animated = true) } }
        onNodeWithTag("illustration-courses").assert(SemanticsMatcher.expectValue(IllustrationAnimatingKey, false))
    }

    @Test fun theScreenshotSwitchKeepsItStill() = runComposeUiTest {
        IllustrationMotion.enabled = false
        setContent {
            OriGoTheme {
                CompositionLocalProvider(LocalIllustrationMotion provides true) {
                    Illustration(OrigoIllustration.Courses, animated = true)
                }
            }
        }
        onNodeWithTag("illustration-courses").assert(SemanticsMatcher.expectValue(IllustrationAnimatingKey, false))
    }

    @Test fun animatesWhenAllowed() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            OriGoTheme {
                CompositionLocalProvider(LocalIllustrationMotion provides true) {
                    Illustration(OrigoIllustration.Courses, animated = true)
                }
            }
        }
        mainClock.advanceTimeBy(100)
        val node = onNodeWithTag("illustration-courses")
        node.assert(SemanticsMatcher.expectValue(IllustrationAnimatingKey, true))
        val before = node.captureToImage().toAwtImage()
        mainClock.advanceTimeBy(1_500)
        assertFalse(sameImage(before, node.captureToImage().toAwtImage()))
    }

    @Test fun theBadgeNeverAnimates() = runComposeUiTest {
        setContent {
            OriGoTheme {
                CompositionLocalProvider(LocalIllustrationMotion provides true) {
                    Illustration(OrigoIllustration.Fees, animated = false)
                }
            }
        }
        onNodeWithTag("illustration-fees").assert(SemanticsMatcher.expectValue(IllustrationAnimatingKey, false))
    }

    @Test fun theDrawingKeepsItsProportions() = runComposeUiTest {
        setContent { OriGoTheme { Illustration(OrigoIllustration.Overall, animated = false, modifier = Modifier.width(300.dp)) } }
        val size = onNodeWithTag("illustration-overall").fetchSemanticsNode().size
        assertEquals(160f / 300f, size.height.toFloat() / size.width, 0.01f)
    }

    private fun sameImage(a: BufferedImage, b: BufferedImage): Boolean {
        if (a.width != b.width || a.height != b.height) return false
        for (y in 0 until a.height) for (x in 0 until a.width) if (a.getRGB(x, y) != b.getRGB(x, y)) return false
        return true
    }
}

package no.stunor.origo.ui.components.timeline

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class TimelineTest {
    private val ten = 1_800_000_000L - 1_800_000_000L % 3600

    private fun block(
        id: String,
        startMin: Int,
        endMin: Int,
        tone: TimelineTone = TimelineTone.Plain,
        emphasis: TimelineEmphasis = TimelineEmphasis.Normal,
    ) = TimelineBlock(
        id = id,
        label = id,
        startEpochSeconds = ten + startMin * 60L,
        endEpochSeconds = ten + endMin * 60L,
        tailStartEpochSeconds = ten + (endMin - 4) * 60L,
        tone = tone,
        emphasis = emphasis,
    )

    private val data = TimelineData(
        windowStartEpochSeconds = ten,
        windowEndEpochSeconds = ten + 90 * 60,
        lanes = listOf(
            TimelineLane("1", "Løype 1", listOf(block("H17", 0, 24), block("H35", 26, 50), block("H21", 54, 88))),
            TimelineLane(
                "2",
                "Løype 2",
                listOf(block("D45", 10, 40, TimelineTone.Attention), block("H45", 30, 60, TimelineTone.Attention)),
            ),
        ),
    )

    /** Korte blokker med lange navn: på en telefon får ikke navnene plass i dem. */
    private val crowded = data.copy(
        lanes = data.lanes + TimelineLane("3", "Løype 3", (0 until 7).map { block("D17-20 nr $it", it * 12, it * 12 + 10) }),
    )

    private fun clock(seconds: Long): String {
        val minutes = (seconds - ten) / 60
        return "${10 + minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}"
    }

    private fun ComposeUiTest.show(width: Dp, density: TimelineDensity = TimelineDensity.Full, shown: TimelineData = data) {
        setContent {
            OriGoTheme(darkTheme = false) {
                // Rota fyller vinduet, så bredden settes på en boks inni.
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.width(width)) { Timeline(shown, ::clock, density = density) }
                }
            }
        }
    }

    @Test
    fun onAWideScreenTheNamesStandInTheBlocks() = runComposeUiTest {
        show(900.dp)
        onNodeWithTag(timelineBlockTag("H21")).assertExists()
        onAllNodesWithTag(timelineLaneTextTag("1")).assertCountEquals(0)
        onAllNodesWithTag(timelineLaneTextTag("2")).assertCountEquals(0)
    }

    @Test
    fun onAPhoneTheNamesStandAsTextUnderEachLane() = runComposeUiTest {
        show(340.dp, shown = crowded)
        onNodeWithTag(timelineLaneTextTag("1")).assertExists()
        onNodeWithTag(timelineLaneTextTag("3")).assertExists()
        onNodeWithTag(timelineBlockTag("H21")).assertExists()
        val bar = onNodeWithTag(timelineBlockTag("H21")).getBoundsInRoot()
        assertTrue(bar.bottom - bar.top <= 12.dp, "the lane is a thin bar, not ${bar.bottom - bar.top}")
    }

    @Test
    fun theWholeWindowFitsTheWidth() = runComposeUiTest {
        for (width in listOf(340.dp, 900.dp)) {
            show(width, shown = crowded)
            val root = onNodeWithTag(TIMELINE_TAG).getBoundsInRoot()
            val last = onNodeWithTag(timelineBlockTag("H21")).getBoundsInRoot()
            val first = onNodeWithTag(timelineBlockTag("H17")).getBoundsInRoot()
            assertTrue(root.right <= width + 0.5.dp, "the timeline is ${root.right} wide in $width")
            assertTrue(last.right <= root.right + 0.5.dp, "the last block ends at ${last.right} in $width")
            assertTrue(first.left >= root.left, "the first block starts at ${first.left} in $width")
        }
    }

    @Test
    fun aLaneWithACollisionCarriesAMarkAndTheOthersNone() = runComposeUiTest {
        for (width in listOf(340.dp, 900.dp)) {
            show(width, shown = crowded)
            onNodeWithTag(timelineLaneMarkTag("2")).assertExists()
            onAllNodesWithTag(timelineLaneMarkTag("1")).assertCountEquals(0)
        }
    }

    @Test
    fun collidingBlocksStandOnARowEach() = runComposeUiTest {
        show(900.dp)
        val first = onNodeWithTag(timelineBlockTag("D45")).getBoundsInRoot()
        val second = onNodeWithTag(timelineBlockTag("H45")).getBoundsInRoot()
        assertTrue(second.top >= first.bottom, "H45 at ${second.top} stands under D45, which ends at ${first.bottom}")
    }

    @Test
    fun theCompactTimelineHasBarsOnlyAndNamesTheHighlightedBlock() = runComposeUiTest {
        val lane = TimelineLane(
            "2",
            "",
            listOf(
                block("D17", 0, 20, emphasis = TimelineEmphasis.Dimmed),
                block("D21", 24, 60, emphasis = TimelineEmphasis.Highlighted),
                block("D35", 64, 88, emphasis = TimelineEmphasis.Dimmed),
            ),
        )
        show(340.dp, TimelineDensity.Compact, data.copy(lanes = listOf(lane)))
        onAllNodesWithTag(timelineLaneTextTag("2")).assertCountEquals(0)
        onNodeWithTag(timelineCaptionTag("D21")).assertExists()
        onAllNodesWithTag(timelineCaptionTag("D17")).assertCountEquals(0)
        val bar = onNodeWithTag(timelineBlockTag("D21")).getBoundsInRoot()
        assertTrue(bar.bottom - bar.top <= 12.dp, "a compact bar is thin, not ${bar.bottom - bar.top}")
    }

    @Test
    fun nowIsMarkedWhenItStandsInTheWindow() = runComposeUiTest {
        show(340.dp, TimelineDensity.Compact, data.copy(nowEpochSeconds = ten + 24 * 60))
        // Ett merke per bane.
        onAllNodesWithTag(TIMELINE_NOW_TAG).assertCountEquals(2)
    }

    @Test
    fun nowOutsideTheWindowIsNotMarked() = runComposeUiTest {
        show(340.dp, TimelineDensity.Compact, data.copy(nowEpochSeconds = ten - 3600))
        onAllNodesWithTag(TIMELINE_NOW_TAG).assertCountEquals(0)
    }
}

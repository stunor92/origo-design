package no.stunor.origo.ui.components.timeline

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class TimelineEditorTest {
    private val ten = 1_800_000_000L - 1_800_000_000L % 3600

    private fun block(id: String, startMin: Int, endMin: Int, movable: Boolean = true) = TimelineBlock(
        id = id,
        label = id,
        startEpochSeconds = ten + startMin * 60L,
        endEpochSeconds = ten + endMin * 60L,
        movable = movable,
    )

    private val data = TimelineData(
        windowStartEpochSeconds = ten,
        windowEndEpochSeconds = ten + 90 * 60,
        axisStartEpochSeconds = ten - 10 * 60,
        axisEndEpochSeconds = ten + 100 * 60,
        lanes = listOf(
            TimelineLane("1", "Løype 1", listOf(block("H17", 0, 24), block("H21", 54, 88))),
            TimelineLane("2", "Løype 2", listOf(block("D45", 10, 40), block("Fast", 50, 60, movable = false))),
        ),
    )

    private fun clock(seconds: Long): String {
        val minutes = (seconds - (ten - 3600)) / 60
        return "${9 + minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}"
    }

    private class Recorded {
        var selected by mutableStateOf<String?>(null)
        val moves = mutableListOf<Pair<String, Long>>()
    }

    private fun ComposeUiTest.show(
        width: Dp,
        height: Dp = 640.dp,
        selected: String? = null,
        shown: TimelineData = data,
    ): Recorded {
        val recorded = Recorded().apply { this.selected = selected }
        setContent {
            OriGoTheme(darkTheme = false) {
                // Rota fyller vinduet, så størrelsen settes på en boks inni.
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.size(width, height)) {
                        TimelineEditor(
                            data = shown,
                            timeLabel = ::clock,
                            selectedId = recorded.selected,
                            onSelect = { recorded.selected = it },
                            onMove = { id, start -> recorded.moves += id to start },
                        )
                    }
                }
            }
        }
        return recorded
    }

    @Test
    fun onAWideScreenTimeRunsAcrossAndTheLanesStandUnderEachOther() = runComposeUiTest {
        show(960.dp)
        val early = onNodeWithTag(timelineEditorBlockTag("H17")).getBoundsInRoot()
        val late = onNodeWithTag(timelineEditorBlockTag("H21")).getBoundsInRoot()
        val other = onNodeWithTag(timelineEditorBlockTag("D45")).getBoundsInRoot()
        assertTrue(late.left > early.right, "H21 at ${late.left} stands to the right of H17")
        assertTrue(other.top >= early.bottom, "lane 2 at ${other.top} stands under lane 1")
    }

    @Test
    fun onAPhoneTimeRunsDownAndTheLanesAreColumns() = runComposeUiTest {
        show(360.dp)
        val early = onNodeWithTag(timelineEditorBlockTag("H17")).getBoundsInRoot()
        val late = onNodeWithTag(timelineEditorBlockTag("H21")).getBoundsInRoot()
        val other = onNodeWithTag(timelineEditorBlockTag("D45")).getBoundsInRoot()
        assertTrue(late.top > early.bottom, "H21 at ${late.top} stands under H17")
        assertTrue(other.left >= early.right, "lane 2 at ${other.left} stands beside lane 1")
    }

    @Test
    fun aPressOnABlockSelectsIt() = runComposeUiTest {
        val recorded = show(360.dp)
        onAllNodesWithTag(TIMELINE_EDITOR_LATER_TAG).assertCountEquals(0)
        onNodeWithTag(timelineEditorBlockTag("D45")).performClick()
        assertEquals("D45", recorded.selected)
        onNodeWithTag(TIMELINE_EDITOR_SELECTED_TAG).assertExists()
        onNodeWithTag(TIMELINE_EDITOR_LATER_TAG).assertExists()
    }

    @Test
    fun theButtonsMoveTheSelectedBlockOneStep() = runComposeUiTest {
        for (width in listOf(360.dp, 960.dp)) {
            val recorded = show(width, selected = "D45")
            onNodeWithTag(TIMELINE_EDITOR_LATER_TAG).performClick()
            onNodeWithTag(TIMELINE_EDITOR_EARLIER_TAG).performClick()
            assertEquals(listOf("D45" to ten + 11 * 60L, "D45" to ten + 9 * 60L), recorded.moves, "at $width")
        }
    }

    @Test
    fun aBlockAtTheEdgeOfTheAxisCannotBeMovedFurther() = runComposeUiTest {
        val edge = data.copy(lanes = listOf(TimelineLane("1", "Løype 1", listOf(block("H17", -10, 14)))))
        val recorded = show(360.dp, selected = "H17", shown = edge)
        onNodeWithTag(TIMELINE_EDITOR_EARLIER_TAG).assertIsNotEnabled()
        onNodeWithTag(TIMELINE_EDITOR_LATER_TAG).performClick()
        assertEquals(listOf("H17" to ten - 9 * 60L), recorded.moves)
    }

    @Test
    fun aBlockThatCannotBeMovedHasNoButtons() = runComposeUiTest {
        show(360.dp, selected = "Fast")
        onNodeWithTag(TIMELINE_EDITOR_SELECTED_TAG).assertExists()
        onAllNodesWithTag(TIMELINE_EDITOR_LATER_TAG).assertCountEquals(0)
        onAllNodesWithTag(TIMELINE_EDITOR_EARLIER_TAG).assertCountEquals(0)
    }

    @Test
    fun aDragWithTheMouseMovesTheBlockToAWholeMinute() = runComposeUiTest {
        val recorded = show(960.dp)
        onNodeWithTag(timelineEditorBlockTag("D45")).performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(40f, 0f))
            moveBy(Offset(40f, 0f))
            release()
        }
        val (id, start) = recorded.moves.single()
        assertEquals("D45", id)
        assertTrue(start > ten + 10 * 60L, "the block moved later, to $start")
        assertEquals(0L, start % 60)
        assertEquals("D45", recorded.selected)
    }

    @Test
    fun theScreenReaderCanMoveABlockEarlierAndLater() = runComposeUiTest {
        val recorded = show(360.dp)
        val actions = onNodeWithTag(timelineEditorBlockTag("D45")).fetchSemanticsNode().config
            .getOrNull(SemanticsActions.CustomActions).orEmpty()
        assertEquals(2, actions.size)
        runOnUiThread { actions.forEach { it.action() } }
        assertEquals(listOf("D45" to ten + 9 * 60L, "D45" to ten + 11 * 60L), recorded.moves)
        val fixed = onNodeWithTag(timelineEditorBlockTag("Fast")).fetchSemanticsNode().config
            .getOrNull(SemanticsActions.CustomActions).orEmpty()
        assertEquals(0, fixed.size)
    }
}

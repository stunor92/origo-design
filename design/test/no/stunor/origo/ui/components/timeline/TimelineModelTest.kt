package no.stunor.origo.ui.components.timeline

import kotlin.test.Test
import kotlin.test.assertEquals

class TimelineModelTest {
    /** 10:00 UTC en vilkårlig dag, på et helt minutt. */
    private val ten = 1_800_000_000L - 1_800_000_000L % 3600

    private fun block(id: String, startMin: Int, endMin: Int) =
        TimelineBlock(id = id, label = id, startEpochSeconds = ten + startMin * 60L, endEpochSeconds = ten + endMin * 60L)

    @Test
    fun blocksThatDoNotOverlapShareARow() {
        assertEquals(listOf(0, 0, 0), timelineRows(listOf(block("a", 0, 10), block("b", 10, 20), block("c", 25, 30))))
    }

    @Test
    fun overlappingBlocksGetARowEachInStartOrder() {
        // Rekkefølgen i lista er ikke startrekkefølgen: raden følger blokka.
        val rows = timelineRows(listOf(block("late", 8, 20), block("early", 0, 12), block("after", 12, 18)))
        assertEquals(listOf(1, 0, 0), rows)
    }

    @Test
    fun aBlockDrawnWiderThanItLastsPushesTheNextToANewRow() {
        val blocks = listOf(block("short", 0, 2), block("next", 4, 20))
        assertEquals(listOf(0, 0), timelineRows(blocks))
        assertEquals(listOf(0, 1), timelineRows(blocks, minDurationSeconds = 6 * 60))
    }

    @Test
    fun theSpanCoversTheWindowAndBlocksOutsideIt() {
        val data = TimelineData(
            windowStartEpochSeconds = ten,
            windowEndEpochSeconds = ten + 90 * 60,
            lanes = listOf(TimelineLane("1", "1", listOf(block("a", -5, 10), block("b", 80, 100)))),
        )
        assertEquals(ten - 5 * 60, data.spanStartEpochSeconds())
        assertEquals(ten + 100 * 60, data.spanEndEpochSeconds())
        val empty = data.copy(lanes = emptyList())
        assertEquals(ten, empty.spanStartEpochSeconds())
        assertEquals(ten + 90 * 60, empty.spanEndEpochSeconds())
    }

    @Test
    fun ticksStandOnWholeStepsAndFitTheCount() {
        // 10:00–11:30 med plass til fire merker: hver halvtime.
        val ticks = timelineTicks(ten, ten + 90 * 60, maxCount = 4)
        assertEquals(listOf(0, 30, 60, 90), ticks.map { ((it - ten) / 60).toInt() })
        // Plass til ti: hvert tiende minutt.
        assertEquals(10, timelineTicks(ten, ten + 90 * 60, maxCount = 10).size)
        assertEquals(600L, timelineTickStepSeconds(ten, ten + 90 * 60, maxCount = 10))
    }

    @Test
    fun ticksStartAtTheFirstWholeStepAfterAnOddStart() {
        val ticks = timelineTicks(ten - 7 * 60, ten + 60 * 60, maxCount = 3)
        assertEquals(listOf(0, 30, 60), ticks.map { ((it - ten) / 60).toInt() })
    }

    @Test
    fun ticksFollowTheZoneWhenItIsHalfAnHourOff() {
        // Sonen ligger 5:30 foran: hele timer lokalt er halve timer i UTC.
        val ticks = timelineTicks(ten, ten + 4 * 3600, maxCount = 5, offsetSeconds = 5 * 3600 + 1800)
        assertEquals(listOf(30, 90, 150, 210), ticks.map { ((it - ten) / 60).toInt() })
    }

    @Test
    fun aMoveSnapsToTheMinuteAndStaysOnTheAxis() {
        val start = ten + 8 * 60
        val axisStart = ten - 10 * 60
        val axisEnd = ten + 100 * 60
        val duration = 20 * 60L
        fun moved(delta: Double) = timelineMovedStart(start, delta, duration, 60, axisStart, axisEnd)
        assertEquals(ten + 12 * 60, moved(4 * 60 + 20.0))
        assertEquals(ten + 13 * 60, moved(4 * 60 + 40.0))
        // Aldri foran aksen, og aldri så langt at slutten faller utenfor.
        assertEquals(axisStart, moved(-3600.0))
        assertEquals(axisEnd - duration, moved(3 * 3600.0))
    }

    @Test
    fun aBlockIsFoundWithItsLane() {
        val lane = TimelineLane("2", "Løype 2", listOf(block("d21", 12, 38)))
        val data = TimelineData(ten, ten + 5400, listOf(TimelineLane("1", "Løype 1", emptyList()), lane))
        assertEquals(lane to lane.blocks.single(), data.find("d21"))
        assertEquals(null, data.find("x"))
    }

    @Test
    fun theFractionIsHeldBetweenZeroAndOne() {
        assertEquals(0.5f, timelineFraction(ten + 45 * 60, ten, ten + 90 * 60))
        assertEquals(0f, timelineFraction(ten - 60, ten, ten + 90 * 60))
        assertEquals(1f, timelineFraction(ten + 100 * 60, ten, ten + 90 * 60))
    }
}

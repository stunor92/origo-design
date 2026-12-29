package no.stunor.origo.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UsageSegmentsTest {
    @Test
    fun partsFollowEachOtherByTheirShareOfTheLimit() {
        val segments = usageSegments(listOf(50, 25), limit = 100, minimum = 0.01f)
        assertEquals(listOf(UsageSegment(0f, 0.5f), UsageSegment(0.5f, 0.75f)), segments)
    }

    @Test
    fun aSmallPartIsStillVisibleAndAnEmptyOneIsNot() {
        val (small, empty) = usageSegments(listOf(1, 0), limit = 1000, minimum = 0.02f)
        assertEquals(0.02f, small.end - small.start)
        assertEquals(empty.start, empty.end)
    }

    @Test
    fun theBarIsNeverWiderThanItself() {
        val over = usageSegments(listOf(90, 60, 1), limit = 100, minimum = 0.05f)
        assertTrue(over.last().end <= 1f)
        assertTrue(over.all { it.end >= it.start })
        assertEquals(listOf(UsageSegment(0f, 0f)), usageSegments(listOf(0), limit = 0, minimum = 0.05f))
    }
}

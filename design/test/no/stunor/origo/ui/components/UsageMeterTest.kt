package no.stunor.origo.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class UsageMeterTest {
    private val mb = 1024L * 1024
    private val gb = 1024 * mb

    @Test
    fun theLevelIsNormalUntilNinetyPercentThenWarningThenFull() {
        assertEquals(UsageLevel.Normal, usageLevel(0, 10 * gb))
        assertEquals(UsageLevel.Normal, usageLevel(8 * gb, 10 * gb))
        assertEquals(UsageLevel.Warning, usageLevel(9 * gb, 10 * gb))
        assertEquals(UsageLevel.Full, usageLevel(10 * gb, 10 * gb))
        assertEquals(UsageLevel.Full, usageLevel(11 * gb, 10 * gb))
    }

    @Test
    fun noLimitIsFullOnlyWhenSomethingIsUsed() {
        assertEquals(UsageLevel.Normal, usageLevel(0, 0))
        assertEquals(UsageLevel.Full, usageLevel(1, 0))
    }

    @Test
    fun theFractionStaysBetweenZeroAndOne() {
        assertEquals(0.5f, usageFraction(5 * gb, 10 * gb))
        assertEquals(1f, usageFraction(12 * gb, 10 * gb))
        assertEquals(0f, usageFraction(0, 0))
    }

    @Test
    fun sizesUnderAGigabyteAreWholeMegabytesAndLargerOnesHaveOneDecimal() {
        assertEquals("0 MB", formatBytes(0, ','))
        assertEquals("1 MB", formatBytes(1, ','), "noe brukt viser aldri null")
        assertEquals("500 MB", formatBytes(500 * mb, ','))
        assertEquals("1023 MB", formatBytes(1023 * mb, ','))
        assertEquals("1 GB", formatBytes(gb, ','))
        assertEquals("1,2 GB", formatBytes(gb + 205 * mb, ','))
        assertEquals("10,5 GB", formatBytes(10 * gb + 512 * mb, ','))
        assertEquals("10.5 GB", formatBytes(10 * gb + 512 * mb, '.'))
    }
}

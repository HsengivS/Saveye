package com.saveye.eyecare.service

import org.junit.Assert.assertEquals
import org.junit.Test

class ForegroundTimeCalculatorTest {

    @Test
    fun `single foreground-background pair sums elapsed time`() {
        val events = listOf(
            ForegroundEvent(ForegroundEventType.FOREGROUND, 0L),
            ForegroundEvent(ForegroundEventType.BACKGROUND, 5_000L)
        )

        assertEquals(5_000L, ForegroundTimeCalculator.accumulate(events, nowMillis = 10_000L))
    }

    @Test
    fun `ongoing foreground with no background event counts up to now`() {
        val events = listOf(ForegroundEvent(ForegroundEventType.FOREGROUND, 1_000L))

        assertEquals(9_000L, ForegroundTimeCalculator.accumulate(events, nowMillis = 10_000L))
    }

    @Test
    fun `consecutive foreground events from app switches do not restart the window`() {
        val events = listOf(
            ForegroundEvent(ForegroundEventType.FOREGROUND, 0L),
            ForegroundEvent(ForegroundEventType.FOREGROUND, 3_000L),
            ForegroundEvent(ForegroundEventType.BACKGROUND, 5_000L)
        )

        assertEquals(5_000L, ForegroundTimeCalculator.accumulate(events, nowMillis = 10_000L))
    }

    @Test
    fun `multiple separate foreground windows are summed`() {
        val events = listOf(
            ForegroundEvent(ForegroundEventType.FOREGROUND, 0L),
            ForegroundEvent(ForegroundEventType.BACKGROUND, 2_000L),
            ForegroundEvent(ForegroundEventType.FOREGROUND, 5_000L),
            ForegroundEvent(ForegroundEventType.BACKGROUND, 8_000L)
        )

        assertEquals(5_000L, ForegroundTimeCalculator.accumulate(events, nowMillis = 10_000L))
    }

    @Test
    fun `background event without a matching foreground start is ignored`() {
        val events = listOf(ForegroundEvent(ForegroundEventType.BACKGROUND, 5_000L))

        assertEquals(0L, ForegroundTimeCalculator.accumulate(events, nowMillis = 10_000L))
    }

    @Test
    fun `empty event list yields zero`() {
        assertEquals(0L, ForegroundTimeCalculator.accumulate(emptyList(), nowMillis = 10_000L))
    }
}

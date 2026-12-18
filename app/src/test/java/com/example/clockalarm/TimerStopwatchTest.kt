package com.example.clockalarm

import org.junit.Assert.assertEquals
import org.junit.Test

class TimerStopwatchTest {
    @Test
    fun timerFormattingHandlesMinutesHoursAndRounding() {
        assertEquals("05:00", formatDuration(300_000L))
        assertEquals("01:00:00", formatDuration(3_600_000L))
        assertEquals("00:01", formatDuration(1L))
    }

    @Test
    fun stopwatchFormattingIncludesTenthsAndMinutes() {
        assertEquals("01:05.3", formatStopwatch(65_300L))
        assertEquals("00:00.0", formatStopwatch(0L))
    }
}

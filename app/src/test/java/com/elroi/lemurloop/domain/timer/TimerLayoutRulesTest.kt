package com.elroi.lemurloop.domain.timer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerLayoutRulesTest {

    @Test
    fun swipeTowardEnd_english_isRightward() {
        assertTrue(deletesWhenSwipingTowardEnd(isRtl = false, deltaX = 12f))
        assertFalse(deletesWhenSwipingTowardEnd(isRtl = false, deltaX = -12f))
    }

    @Test
    fun swipeTowardEnd_hebrew_isLeftward() {
        assertTrue(deletesWhenSwipingTowardEnd(isRtl = true, deltaX = -12f))
        assertFalse(deletesWhenSwipingTowardEnd(isRtl = true, deltaX = 12f))
    }

    @Test
    fun keepTimerScreenOn_requiresSettingAndRunning() {
        val running = CountdownTimer(
            id = 1L,
            label = "",
            originalDurationMillis = 1_000L,
            endsAtEpochMillis = 2_000L,
            pausedRemainingMillis = null,
            phase = TimerPhase.Running,
            createdAtEpochMillis = 1L
        )
        val paused = running.copy(phase = TimerPhase.Paused, endsAtEpochMillis = null, pausedRemainingMillis = 1_000L)
        val ringing = running.copy(phase = TimerPhase.Ringing)
        assertTrue(keepTimerScreenOn(listOf(running, paused), keepScreenOnSetting = true))
        assertFalse(keepTimerScreenOn(listOf(running), keepScreenOnSetting = false))
        assertFalse(keepTimerScreenOn(listOf(paused, ringing), keepScreenOnSetting = true))
        assertFalse(keepTimerScreenOn(emptyList(), keepScreenOnSetting = true))
    }

    @Test
    fun presets_areOneFiveAndTenMinutes() {
        assertEquals(listOf(60_000L, 5 * 60_000L, 10 * 60_000L), TimerDuration.presets)
    }

    @Test
    fun canStart_rejectsZeroAndAllowsOneSecond() {
        assertFalse(TimerDuration.canStart(0L))
        assertFalse(TimerDuration.canStart(999L))
        assertTrue(TimerDuration.canStart(1_000L))
    }

    @Test
    fun formatCountdown_roundsUp_soShownSecondsMatchTheSpokenCountdown() {
        // Speech says ceil(remaining) — "10" while 9.001–10.000 s remain. The display must agree,
        // or it reads "9" while the voice says "10" (the off-by-one). Both are ceil now.
        assertEquals("00:00:10", formatCountdown(9_001L))
        assertEquals("00:00:10", formatCountdown(10_000L))
        assertEquals("00:00:09", formatCountdown(9_000L))
        // A running timer shows its full duration for the first second, and "1" (never "0") in the last.
        assertEquals("00:00:20", formatCountdown(19_999L))
        assertEquals("00:00:01", formatCountdown(1L))
        assertEquals("00:00:00", formatCountdown(0L))
        // Hours/minutes split is unaffected; exact-second values are unchanged by rounding up.
        assertEquals("00:01:05", formatCountdown(65_000L))
        assertEquals("01:00:00", formatCountdown(3_600_000L))
    }
}

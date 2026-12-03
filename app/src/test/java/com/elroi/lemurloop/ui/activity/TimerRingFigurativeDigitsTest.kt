package com.elroi.lemurloop.ui.activity

import com.elroi.lemurloop.domain.timer.CountdownTimer
import com.elroi.lemurloop.domain.timer.TimerPhase
import com.elroi.lemurloop.domain.timer.TimerTransitions
import com.elroi.lemurloop.domain.timer.formatCountdown
import com.elroi.lemurloop.ui.screen.timer.countdownText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Founder lock (2026-12-02/03): timer-ring adds a digit surface showing static
 * `00:00:00` via [TimerDigits] + [FigurativeDigitRole.TimerFocus] (figurative ON /
 * plain Text OFF handled inside TimerDigits). Compose wiring cannot be proven in
 * unit tests; this source contract + domain string lock the product semantics.
 */
class TimerRingFigurativeDigitsTest {

    private val ringSource = File(
        "src/main/java/com/elroi/lemurloop/ui/activity/TimerRingActivity.kt"
    ).readText()

    @Test
    fun timerRingActivity_usesTimerDigitsWithTimerFocusRole() {
        assertTrue(
            "TimerRingActivity must call TimerDigits for the ringing digit surface",
            ringSource.contains("TimerDigits(")
        )
        assertTrue(
            "Timer-ring figurative size reuses TimerFocus (no new TimerRing role)",
            ringSource.contains("FigurativeDigitRole.TimerFocus")
        )
        assertFalse(
            "Do not invent FigurativeDigitRole.TimerRing without a new OK",
            ringSource.contains("FigurativeDigitRole.TimerRing")
        )
    }

    @Test
    fun timerRingActivity_showsZeroCountdownString() {
        assertTrue(
            "Ring digits must use formatCountdown(0) / zero remaining (not wall clock or overtime)",
            ringSource.contains("formatCountdown(0") ||
                ringSource.contains("formatCountdown(0L")
        )
        assertTrue(
            "Digit row should clamp to ring chrome via fillMaxWidth",
            ringSource.contains("fillMaxWidth()")
        )
    }

    @Test
    fun countdownText_ringingTimer_isZeroCountdown() {
        val ringing = CountdownTimer(
            id = 1L,
            label = "Eggs",
            originalDurationMillis = 60_000L,
            phase = TimerPhase.Ringing,
            endsAtEpochMillis = null,
            pausedRemainingMillis = null,
            createdAtEpochMillis = 1L
        )
        assertEquals(0L, TimerTransitions.remainingMillis(ringing, nowEpochMillis = 9_999L))
        assertEquals("00:00:00", formatCountdown(0L))
        assertEquals("00:00:00", countdownText(ringing, nowEpochMillis = 9_999L))
    }
}

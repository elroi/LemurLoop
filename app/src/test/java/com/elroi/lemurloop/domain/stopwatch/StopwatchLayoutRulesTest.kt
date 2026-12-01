package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchLayoutRulesTest {

    @Test
    fun keepStopwatchScreenOn_requiresSettingAndRunning() {
        assertTrue(keepStopwatchScreenOn(StopwatchPhase.Running, keepScreenOnSetting = true))
        assertFalse(keepStopwatchScreenOn(StopwatchPhase.Running, keepScreenOnSetting = false))
        assertFalse(keepStopwatchScreenOn(StopwatchPhase.Paused, keepScreenOnSetting = true))
        assertFalse(keepStopwatchScreenOn(StopwatchPhase.Idle, keepScreenOnSetting = true))
    }

    @Test
    fun keepStopwatchScreenOn_anyRunningInList() {
        val sessions = listOf(
            StopwatchSession.idle(id = 1L),
            StopwatchSession(
                id = 2L,
                phase = StopwatchPhase.Running,
                accumulatedMillis = 0L,
                runStartedElapsedRealtime = 1L,
                laps = emptyList()
            )
        )
        assertTrue(keepStopwatchScreenOn(sessions, keepScreenOnSetting = true))
        assertFalse(keepStopwatchScreenOn(sessions, keepScreenOnSetting = false))
        assertFalse(
            keepStopwatchScreenOn(
                listOf(StopwatchSession.idle(id = 1L)),
                keepScreenOnSetting = true
            )
        )
    }
}

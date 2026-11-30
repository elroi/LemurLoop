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
}

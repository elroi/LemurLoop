package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchBootClearGateTest {

    @Test
    fun shouldClear_sameBootCountAsLastHandled_returnsFalse() {
        assertFalse(
            StopwatchBootClearGate.shouldClear(
                currentBootCount = 7,
                lastHandledBootCount = 7,
                elapsedRealtimeMillis = 5_000L
            )
        )
    }

    @Test
    fun shouldClear_newBootCount_returnsTrue() {
        assertTrue(
            StopwatchBootClearGate.shouldClear(
                currentBootCount = 8,
                lastHandledBootCount = 7,
                elapsedRealtimeMillis = 5_000L
            )
        )
    }

    @Test
    fun shouldClear_neverHandled_freshBoot_returnsTrue() {
        assertTrue(
            StopwatchBootClearGate.shouldClear(
                currentBootCount = 1,
                lastHandledBootCount = null,
                elapsedRealtimeMillis = 30_000L
            )
        )
    }

    @Test
    fun shouldClear_neverHandled_longUptime_returnsFalse() {
        // OEM redelivery after force-stop days into a boot must not wipe Soft restore.
        assertFalse(
            StopwatchBootClearGate.shouldClear(
                currentBootCount = 7,
                lastHandledBootCount = null,
                elapsedRealtimeMillis = 172_000_000L
            )
        )
    }
}

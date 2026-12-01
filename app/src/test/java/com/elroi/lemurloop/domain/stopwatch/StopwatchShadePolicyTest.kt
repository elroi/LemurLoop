package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchShadePolicyTest {

    @Test
    fun allIdle_isCancelled() {
        val decision = StopwatchShadePolicy.evaluate(
            listOf(StopwatchSession.idle(id = 1L), StopwatchSession.idle(id = 2L))
        )
        assertEquals(StopwatchShadeKind.Cancelled, decision.kind)
        assertNull(decision.actionTargetId)
        assertFalse(decision.showActions)
        assertFalse(decision.showChronometer)
    }

    @Test
    fun exactlyOneRunning_foregroundWithChronometerAndActions() {
        val decision = StopwatchShadePolicy.evaluate(
            listOf(
                StopwatchSession.idle(id = 1L),
                running(id = 2L, label = "Cook")
            )
        )
        assertEquals(StopwatchShadeKind.Foreground, decision.kind)
        assertEquals(2L, decision.actionTargetId)
        assertTrue(decision.showChronometer)
        assertTrue(decision.showActions)
        assertNull(decision.statusSummary)
    }

    @Test
    fun exactlyOnePaused_ongoingWithActionsNoChronometer() {
        val decision = StopwatchShadePolicy.evaluate(listOf(paused(id = 3L, label = "Work")))
        assertEquals(StopwatchShadeKind.Ongoing, decision.kind)
        assertEquals(3L, decision.actionTargetId)
        assertFalse(decision.showChronometer)
        assertTrue(decision.showActions)
    }

    @Test
    fun twoNonIdle_withRunning_isForegroundStatusOnly_B1() {
        val decision = StopwatchShadePolicy.evaluate(
            listOf(
                running(id = 1L, label = "Cooking"),
                paused(id = 2L, label = "Work")
            )
        )
        assertEquals(StopwatchShadeKind.Foreground, decision.kind)
        assertNull(decision.actionTargetId)
        assertFalse(decision.showChronometer)
        assertFalse(decision.showActions)
        assertEquals("1 running, 1 paused · Cooking, Work", decision.statusSummary)
    }

    @Test
    fun twoPaused_ongoingStatusOnly_unnamedFallback() {
        val decision = StopwatchShadePolicy.evaluate(
            listOf(
                paused(id = 1L, label = null),
                paused(id = 2L, label = "  ")
            )
        )
        assertEquals(StopwatchShadeKind.Ongoing, decision.kind)
        assertEquals("2 paused · Unnamed, Unnamed", decision.statusSummary)
    }

    private fun running(id: Long, label: String?) = StopwatchSession(
        id = id,
        label = label,
        phase = StopwatchPhase.Running,
        accumulatedMillis = 0L,
        runStartedElapsedRealtime = 1L,
        laps = emptyList()
    )

    private fun paused(id: Long, label: String?) = StopwatchSession(
        id = id,
        label = label,
        phase = StopwatchPhase.Paused,
        accumulatedMillis = 10L,
        runStartedElapsedRealtime = null,
        laps = emptyList()
    )
}

package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchTransitionsTest {

    @Test
    fun idle_isEmptyWithZeroElapsed() {
        val session = StopwatchSession.idle()
        assertEquals(StopwatchPhase.Idle, session.phase)
        assertEquals(0L, session.accumulatedMillis)
        assertNull(session.runStartedElapsedRealtime)
        assertTrue(session.laps.isEmpty())
        assertEquals(0L, StopwatchTransitions.elapsedAt(session, nowElapsedRealtime = 50_000L))
    }

    @Test
    fun play_fromIdle_startsRunningAtZero() {
        val now = 10_000L
        val applied = StopwatchTransitions.play(StopwatchSession.idle(), now) as StopwatchEdit.Applied

        assertEquals(StopwatchPhase.Running, applied.session.phase)
        assertEquals(0L, applied.session.accumulatedMillis)
        assertEquals(now, applied.session.runStartedElapsedRealtime)
        assertTrue(applied.session.laps.isEmpty())
        assertEquals(0L, StopwatchTransitions.elapsedAt(applied.session, now))
        assertEquals(1_500L, StopwatchTransitions.elapsedAt(applied.session, now + 1_500L))
    }

    @Test
    fun play_fromIdle_preservesIdAndLabel() {
        val idle = StopwatchSession.idle(id = 7L, label = "Cooking")
        val applied = StopwatchTransitions.play(idle, nowElapsedRealtime = 100L) as StopwatchEdit.Applied
        assertEquals(7L, applied.session.id)
        assertEquals("Cooking", applied.session.label)
    }

    @Test
    fun pause_lap_resume_preserveIdAndLabel() {
        val running = running(id = 3L, label = "Work", accumulated = 0L, runStarted = 1_000L)
        val paused = (StopwatchTransitions.pause(running, 2_000L) as StopwatchEdit.Applied).session
        assertEquals(3L, paused.id)
        assertEquals("Work", paused.label)

        val resumed = (StopwatchTransitions.play(paused, 3_000L) as StopwatchEdit.Applied).session
        assertEquals(3L, resumed.id)
        assertEquals("Work", resumed.label)

        val lapped = (StopwatchTransitions.lap(resumed, 3_500L) as StopwatchEdit.Applied).session
        assertEquals(3L, lapped.id)
        assertEquals("Work", lapped.label)
    }

    @Test
    fun reset_and_forceClear_preserveIdAndLabel_clearTimingOnly() {
        val paused = paused(
            id = 9L,
            label = "Bake",
            accumulated = 500L,
            laps = listOf(StopwatchLap(1, 500L, 500L))
        )
        val reset = (StopwatchTransitions.reset(paused) as StopwatchEdit.Applied).session
        assertEquals(9L, reset.id)
        assertEquals("Bake", reset.label)
        assertEquals(StopwatchPhase.Idle, reset.phase)
        assertEquals(0L, reset.accumulatedMillis)
        assertTrue(reset.laps.isEmpty())

        val cleared = StopwatchTransitions.forceClear(
            running(id = 9L, label = "Bake", accumulated = 10L, runStarted = 1L)
        )
        assertEquals(9L, cleared.id)
        assertEquals("Bake", cleared.label)
        assertEquals(StopwatchPhase.Idle, cleared.phase)
    }

    @Test
    fun reconcile_invalidRunStart_preservesIdAndLabel() {
        val session = running(id = 4L, label = "X", accumulated = 100L, runStarted = 5_000L)
        val reconciled = StopwatchTransitions.reconcile(session, nowElapsedRealtime = 4_000L)
        assertEquals(4L, reconciled.id)
        assertEquals("X", reconciled.label)
        assertEquals(StopwatchPhase.Idle, reconciled.phase)
    }

    @Test
    fun play_whileRunning_isRefused() {
        assertEquals(
            StopwatchEdit.Refused,
            StopwatchTransitions.play(running(accumulated = 0L, runStarted = 1_000L), nowElapsedRealtime = 2_000L)
        )
    }

    @Test
    fun pause_whileRunning_freezesAccumulatedAndClearsRunStart() {
        val now = 5_000L
        val session = running(accumulated = 2_000L, runStarted = 3_000L)
        val applied = StopwatchTransitions.pause(session, now) as StopwatchEdit.Applied

        assertEquals(StopwatchPhase.Paused, applied.session.phase)
        assertEquals(4_000L, applied.session.accumulatedMillis)
        assertNull(applied.session.runStartedElapsedRealtime)
        assertEquals(4_000L, StopwatchTransitions.elapsedAt(applied.session, now + 99_000L))
    }

    @Test
    fun pause_whileIdleOrPaused_isRefused() {
        assertEquals(StopwatchEdit.Refused, StopwatchTransitions.pause(StopwatchSession.idle(), 1L))
        assertEquals(
            StopwatchEdit.Refused,
            StopwatchTransitions.pause(paused(accumulated = 100L), nowElapsedRealtime = 1L)
        )
    }

    @Test
    fun resume_fromPaused_continuesFromAccumulated() {
        val now = 20_000L
        val applied = StopwatchTransitions.play(paused(accumulated = 3_500L), now) as StopwatchEdit.Applied

        assertEquals(StopwatchPhase.Running, applied.session.phase)
        assertEquals(3_500L, applied.session.accumulatedMillis)
        assertEquals(now, applied.session.runStartedElapsedRealtime)
        assertEquals(3_500L, StopwatchTransitions.elapsedAt(applied.session, now))
        assertEquals(4_000L, StopwatchTransitions.elapsedAt(applied.session, now + 500L))
    }

    @Test
    fun lap_whileRunning_prependsSplitAndTotal() {
        val now = 8_000L
        val session = running(accumulated = 1_000L, runStarted = 5_000L, laps = emptyList())
        val applied = StopwatchTransitions.lap(session, now) as StopwatchEdit.Applied

        assertEquals(1, applied.session.laps.size)
        val lap = applied.session.laps.first()
        assertEquals(1, lap.number)
        assertEquals(4_000L, lap.splitMillis)
        assertEquals(4_000L, lap.totalMillis)
        assertEquals(4_000L, applied.session.accumulatedMillis)
        assertEquals(now, applied.session.runStartedElapsedRealtime)
        assertEquals(StopwatchPhase.Running, applied.session.phase)
    }

    @Test
    fun lap_secondLap_usesSplitFromPriorTotal() {
        val firstLap = StopwatchLap(number = 1, splitMillis = 1_000L, totalMillis = 1_000L)
        val session = running(accumulated = 1_000L, runStarted = 10_000L, laps = listOf(firstLap))
        val applied = StopwatchTransitions.lap(session, nowElapsedRealtime = 12_500L) as StopwatchEdit.Applied

        assertEquals(2, applied.session.laps.size)
        val newest = applied.session.laps.first()
        assertEquals(2, newest.number)
        assertEquals(2_500L, newest.splitMillis)
        assertEquals(3_500L, newest.totalMillis)
        assertEquals(firstLap, applied.session.laps[1])
    }

    @Test
    fun lap_whileIdleOrPaused_isRefused() {
        assertEquals(StopwatchEdit.Refused, StopwatchTransitions.lap(StopwatchSession.idle(), 1L))
        assertEquals(
            StopwatchEdit.Refused,
            StopwatchTransitions.lap(paused(accumulated = 50L), nowElapsedRealtime = 1L)
        )
    }

    @Test
    fun lap_atMaxLaps_isRefused() {
        val laps = (1..StopwatchLimits.MAX_LAPS).map { n ->
            StopwatchLap(number = n, splitMillis = 10L, totalMillis = n * 10L)
        }.reversed()
        val session = running(
            accumulated = StopwatchLimits.MAX_LAPS * 10L,
            runStarted = 1_000L,
            laps = laps
        )
        assertEquals(StopwatchEdit.Refused, StopwatchTransitions.lap(session, nowElapsedRealtime = 1_050L))
    }

    @Test
    fun reset_fromPaused_returnsIdle() {
        val applied = StopwatchTransitions.reset(
            paused(accumulated = 9_000L, laps = listOf(StopwatchLap(1, 9_000L, 9_000L)))
        ) as StopwatchEdit.Applied

        assertEquals(StopwatchPhase.Idle, applied.session.phase)
        assertEquals(0L, applied.session.accumulatedMillis)
        assertNull(applied.session.runStartedElapsedRealtime)
        assertTrue(applied.session.laps.isEmpty())
    }

    @Test
    fun reset_whileRunningOrIdle_isRefused() {
        assertEquals(StopwatchEdit.Refused, StopwatchTransitions.reset(StopwatchSession.idle()))
        assertEquals(
            StopwatchEdit.Refused,
            StopwatchTransitions.reset(running(accumulated = 0L, runStarted = 1L))
        )
    }

    @Test
    fun forceClear_alwaysReturnsIdle() {
        val clearedRunning = StopwatchTransitions.forceClear(
            running(accumulated = 100L, runStarted = 1L, laps = listOf(StopwatchLap(1, 100L, 100L)))
        )
        val clearedPaused = StopwatchTransitions.forceClear(paused(accumulated = 50L))
        val clearedIdle = StopwatchTransitions.forceClear(StopwatchSession.idle())

        assertEquals(StopwatchSession.idle(), clearedRunning)
        assertEquals(StopwatchSession.idle(), clearedPaused)
        assertEquals(StopwatchSession.idle(), clearedIdle)
    }

    @Test
    fun elapsedAt_neverNegative_andClampsInvalidRunStartToIdleTruth() {
        val session = running(accumulated = 100L, runStarted = 5_000L)
        assertEquals(0L, StopwatchTransitions.elapsedAt(session, nowElapsedRealtime = 4_000L).coerceAtLeast(0L))
        assertTrue(StopwatchTransitions.elapsedAt(session, nowElapsedRealtime = 4_000L) >= 0L)

        val reconciled = StopwatchTransitions.reconcile(session, nowElapsedRealtime = 4_000L)
        assertEquals(StopwatchPhase.Idle, reconciled.phase)
        assertEquals(0L, reconciled.accumulatedMillis)
        assertTrue(reconciled.laps.isEmpty())
    }

    @Test
    fun reconcile_validRunning_unchanged() {
        val session = running(accumulated = 200L, runStarted = 1_000L)
        assertEquals(session, StopwatchTransitions.reconcile(session, nowElapsedRealtime = 2_000L))
    }

    private fun running(
        accumulated: Long,
        runStarted: Long,
        laps: List<StopwatchLap> = emptyList(),
        id: Long = 0L,
        label: String? = null
    ): StopwatchSession = StopwatchSession(
        id = id,
        label = label,
        phase = StopwatchPhase.Running,
        accumulatedMillis = accumulated,
        runStartedElapsedRealtime = runStarted,
        laps = laps
    )

    private fun paused(
        accumulated: Long,
        laps: List<StopwatchLap> = emptyList(),
        id: Long = 0L,
        label: String? = null
    ): StopwatchSession = StopwatchSession(
        id = id,
        label = label,
        phase = StopwatchPhase.Paused,
        accumulatedMillis = accumulated,
        runStartedElapsedRealtime = null,
        laps = laps
    )
}

package com.elroi.lemurloop.data.local.entity

import com.elroi.lemurloop.domain.stopwatch.StopwatchLap
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchSessionEntityMappingTest {

    @Test
    fun fromDomain_toDomain_roundTripsRunningWithLaps() {
        val session = StopwatchSession(
            phase = StopwatchPhase.Running,
            accumulatedMillis = 1_200L,
            runStartedElapsedRealtime = 9_000L,
            laps = listOf(
                StopwatchLap(2, 200L, 1_200L),
                StopwatchLap(1, 1_000L, 1_000L)
            )
        )
        assertEquals(session, StopwatchSessionEntity.fromDomain(session).toDomain())
    }

    @Test
    fun toDomain_corruptLapsText_yieldsEmptyLaps() {
        val entity = StopwatchSessionEntity(
            id = StopwatchSessionEntity.SINGLETON_ID,
            phase = StopwatchPhase.Paused.name,
            accumulatedMillis = 50L,
            runStartedElapsedRealtime = null,
            lapsText = "corrupt"
        )
        val domain = entity.toDomain()
        assertEquals(StopwatchPhase.Paused, domain.phase)
        assertEquals(50L, domain.accumulatedMillis)
        assertTrue(domain.laps.isEmpty())
    }

    @Test
    fun toDomain_unknownPhase_yieldsIdle() {
        val entity = StopwatchSessionEntity(
            id = StopwatchSessionEntity.SINGLETON_ID,
            phase = "Nope",
            accumulatedMillis = 99L,
            runStartedElapsedRealtime = 1L,
            lapsText = "1,10,10"
        )
        val domain = entity.toDomain()
        assertEquals(StopwatchSession.idle(), domain)
    }

    @Test
    fun idle_mapsWithNullRunStartAndEmptyLapsText() {
        val entity = StopwatchSessionEntity.fromDomain(StopwatchSession.idle())
        assertEquals(StopwatchSessionEntity.SINGLETON_ID, entity.id)
        assertEquals(StopwatchPhase.Idle.name, entity.phase)
        assertEquals(0L, entity.accumulatedMillis)
        assertNull(entity.runStartedElapsedRealtime)
        assertEquals("", entity.lapsText)
    }
}

package com.elroi.lemurloop.domain.stopwatch

import com.elroi.lemurloop.domain.repository.StopwatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchControllerTest {

    @Test
    fun playPauseLapReset_persistsAndSyncsShade() = runBlocking {
        val rig = Rig(now = 1_000L)
        assertEquals(StopwatchCommandResult.Applied, rig.controller.play())
        assertEquals(StopwatchPhase.Running, rig.repo.session.phase)
        assertEquals(listOf("sync:Running"), rig.shade.events)

        rig.now = 1_500L
        assertEquals(StopwatchCommandResult.Applied, rig.controller.lap())
        assertEquals(1, rig.repo.session.laps.size)
        assertEquals(500L, rig.repo.session.laps.first().splitMillis)

        rig.now = 2_000L
        assertEquals(StopwatchCommandResult.Applied, rig.controller.pause())
        assertEquals(StopwatchPhase.Paused, rig.repo.session.phase)
        assertEquals(1_000L, rig.repo.session.accumulatedMillis)
        assertTrue(rig.shade.events.takeLast(1).single() == "sync:Paused")

        assertEquals(StopwatchCommandResult.Applied, rig.controller.reset())
        assertEquals(StopwatchSession.idle(), rig.repo.session)
        assertEquals("sync:Idle", rig.shade.events.last())
    }

    @Test
    fun play_whileRunning_isRefused() = runBlocking {
        val rig = Rig(now = 1L)
        rig.controller.play()
        assertEquals(StopwatchCommandResult.Refused, rig.controller.play())
    }

    @Test
    fun softRestore_invalidRunStart_clearsToIdleAndSyncs() = runBlocking {
        val rig = Rig(now = 100L)
        rig.repo.session = StopwatchSession(
            phase = StopwatchPhase.Running,
            accumulatedMillis = 50L,
            runStartedElapsedRealtime = 999L,
            laps = listOf(StopwatchLap(1, 50L, 50L))
        )
        rig.controller.softRestore()
        assertEquals(StopwatchSession.idle(), rig.repo.session)
        assertEquals(listOf("sync:Idle"), rig.shade.events)
    }

    @Test
    fun softRestore_running_repostsShade() = runBlocking {
        val rig = Rig(now = 5_000L)
        rig.repo.session = StopwatchSession(
            phase = StopwatchPhase.Running,
            accumulatedMillis = 10L,
            runStartedElapsedRealtime = 4_000L,
            laps = emptyList()
        )
        rig.controller.softRestore()
        assertEquals(StopwatchPhase.Running, rig.repo.session.phase)
        assertEquals(listOf("sync:Running"), rig.shade.events)
    }

    @Test
    fun clearForWipe_stopsShadeAndClearsRow() = runBlocking {
        val rig = Rig(now = 1L)
        rig.controller.play()
        rig.shade.events.clear()
        rig.controller.clearForWipe()
        assertEquals(StopwatchSession.idle(), rig.repo.session)
        assertEquals(listOf("stopAndCancel"), rig.shade.events)
    }

    @Test
    fun forceClear_bootPath_persistsIdleAndCancelsShade() = runBlocking {
        val rig = Rig(now = 1L)
        rig.controller.play()
        rig.shade.events.clear()
        rig.controller.forceClear()
        assertEquals(StopwatchSession.idle(), rig.repo.session)
        assertEquals(listOf("sync:Idle"), rig.shade.events)
    }

    private class Rig(var now: Long) {
        val repo = FakeRepo()
        val shade = FakeShade()
        val controller = StopwatchController(
            repository = repo,
            shade = shade,
            nowElapsedRealtime = { now }
        )
    }

    private class FakeRepo : StopwatchRepository {
        var session: StopwatchSession = StopwatchSession.idle()
        private val flow = MutableStateFlow(session)

        override fun observe(): Flow<StopwatchSession> = flow
        override suspend fun get(): StopwatchSession = session
        override suspend fun upsert(session: StopwatchSession) {
            this.session = session
            flow.value = session
        }

        override suspend fun clear() {
            session = StopwatchSession.idle()
            flow.value = session
        }
    }

    private class FakeShade : StopwatchSessionShade {
        val events = mutableListOf<String>()
        override suspend fun sync(session: StopwatchSession) {
            events += "sync:${session.phase.name}"
        }

        override suspend fun stopAndCancel() {
            events += "stopAndCancel"
        }
    }
}

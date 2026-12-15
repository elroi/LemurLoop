package com.elroi.lemurloop.domain.stopwatch

import com.elroi.lemurloop.domain.repository.StopwatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchControllerTest {

    @Test
    fun playPauseLapReset_persistsAndSyncsShade() = runBlocking {
        val rig = Rig(now = 1_000L)
        val id = rig.seededId()
        assertEquals(StopwatchCommandResult.Applied, rig.controller.play(id))
        assertEquals(StopwatchPhase.Running, rig.repo.require(id).phase)
        assertEquals(listOf("sync:1"), rig.shade.events)

        rig.now = 1_500L
        assertEquals(StopwatchCommandResult.Applied, rig.controller.lap(id))
        assertEquals(1, rig.repo.require(id).laps.size)
        assertEquals(500L, rig.repo.require(id).laps.first().splitMillis)

        rig.now = 2_000L
        assertEquals(StopwatchCommandResult.Applied, rig.controller.pause(id))
        assertEquals(StopwatchPhase.Paused, rig.repo.require(id).phase)
        assertEquals(1_000L, rig.repo.require(id).accumulatedMillis)
        assertTrue(rig.shade.events.takeLast(1).single() == "sync:1")

        assertEquals(StopwatchCommandResult.Applied, rig.controller.reset(id))
        assertEquals(StopwatchPhase.Idle, rig.repo.require(id).phase)
        assertEquals(id, rig.repo.require(id).id)
        assertEquals("sync:1", rig.shade.events.last())
    }

    @Test
    fun play_whileRunning_isRefused() = runBlocking {
        val rig = Rig(now = 1L)
        val id = rig.seededId()
        rig.controller.play(id)
        assertEquals(StopwatchCommandResult.Refused, rig.controller.play(id))
    }

    @Test
    fun play_missingId_isRefused() = runBlocking {
        val rig = Rig(now = 1L)
        rig.seededId()
        assertEquals(StopwatchCommandResult.Refused, rig.controller.play(99L))
    }

    @Test
    fun twoSessions_canRunInParallel() = runBlocking {
        val rig = Rig(now = 1_000L)
        val a = rig.seededId()
        val b = rig.controller.create()
        assertEquals(StopwatchCommandResult.Applied, rig.controller.play(a))
        assertEquals(StopwatchCommandResult.Applied, rig.controller.play(b))
        assertEquals(StopwatchPhase.Running, rig.repo.require(a).phase)
        assertEquals(StopwatchPhase.Running, rig.repo.require(b).phase)
        assertEquals(2, rig.repo.sessions.count { it.phase == StopwatchPhase.Running })
    }

    @Test
    fun deleteLast_reseedsOneIdleUnnamed() = runBlocking {
        val rig = Rig(now = 1L)
        val id = rig.seededId()
        assertEquals(StopwatchCommandResult.Applied, rig.controller.delete(id))
        assertEquals(1, rig.repo.sessions.size)
        val seed = rig.repo.sessions.single()
        assertEquals(StopwatchPhase.Idle, seed.phase)
        assertNull(seed.label)
        assertTrue(seed.id > 0L)
    }

    @Test
    fun clearForWipe_leavesOneIdleSeedAndSyncs() = runBlocking {
        val rig = Rig(now = 1L)
        val id = rig.seededId()
        rig.controller.play(id)
        rig.controller.create()
        rig.shade.events.clear()
        rig.controller.clearForWipe()
        assertEquals(1, rig.repo.sessions.size)
        assertEquals(StopwatchPhase.Idle, rig.repo.sessions.single().phase)
        assertNull(rig.repo.sessions.single().label)
        assertEquals(listOf("stopAndCancel", "sync:1"), rig.shade.events)
    }

    @Test
    fun softRestore_invalidRunStart_clearsThatRowAndSyncs() = runBlocking {
        val rig = Rig(now = 100L)
        val id = rig.seededId()
        rig.repo.upsert(
            StopwatchSession(
                id = id,
                label = "Keep",
                phase = StopwatchPhase.Running,
                accumulatedMillis = 50L,
                runStartedElapsedRealtime = 999L,
                laps = listOf(StopwatchLap(1, 50L, 50L))
            )
        )
        rig.controller.softRestore()
        val cleared = rig.repo.require(id)
        assertEquals(StopwatchPhase.Idle, cleared.phase)
        assertEquals("Keep", cleared.label)
        assertEquals(listOf("sync:1"), rig.shade.events)
    }

    @Test
    fun softRestore_running_repostsShade() = runBlocking {
        val rig = Rig(now = 5_000L)
        val id = rig.seededId()
        rig.repo.upsert(
            StopwatchSession(
                id = id,
                phase = StopwatchPhase.Running,
                accumulatedMillis = 10L,
                runStartedElapsedRealtime = 4_000L,
                laps = emptyList()
            )
        )
        rig.controller.softRestore()
        assertEquals(StopwatchPhase.Running, rig.repo.require(id).phase)
        assertEquals(listOf("sync:1"), rig.shade.events)
    }

    @Test
    fun forceClear_bootPath_replacesWithIdleSeed() = runBlocking {
        val rig = Rig(now = 1L)
        val id = rig.seededId()
        rig.controller.play(id)
        rig.controller.create()
        rig.shade.events.clear()
        rig.controller.forceClear()
        assertEquals(1, rig.repo.sessions.size)
        assertEquals(StopwatchPhase.Idle, rig.repo.sessions.single().phase)
        assertEquals(listOf("sync:1"), rig.shade.events)
    }

    @Test
    fun undo_nonLastRow_restoresThatSession() = runBlocking {
        val rig = Rig(now = 1_000L)
        val first = rig.seededId()
        val second = rig.controller.create()
        rig.controller.play(second)
        val anchor = rig.repo.require(second).runStartedElapsedRealtime
        assertEquals(StopwatchCommandResult.Applied, rig.controller.delete(second))

        assertEquals(StopwatchCommandResult.Applied, rig.controller.undo())

        assertEquals(setOf(first, second), rig.repo.sessions.map { it.id }.toSet())
        assertEquals(StopwatchPhase.Running, rig.repo.require(second).phase)
        assertEquals(anchor, rig.repo.require(second).runStartedElapsedRealtime)
        assertEquals("sync:2", rig.shade.events.last())
    }

    @Test
    fun undo_lastRow_removesUntouchedSeedAndRestoresTheOriginalAnchor() = runBlocking {
        val rig = Rig(now = 4_000L)
        val original = rig.seededId()
        rig.controller.play(original)
        val anchor = rig.repo.require(original).runStartedElapsedRealtime
        rig.controller.delete(original)
        val seed = rig.repo.sessions.single()
        assertTrue(seed.id != original)
        assertNull(seed.label)

        assertEquals(StopwatchCommandResult.Applied, rig.controller.undo())

        assertEquals(listOf(original), rig.repo.sessions.map { it.id })
        assertEquals(StopwatchPhase.Running, rig.repo.require(original).phase)
        assertEquals(anchor, rig.repo.require(original).runStartedElapsedRealtime)
        assertEquals("sync:1", rig.shade.events.last())
    }

    @Test
    fun undo_lastRow_keepsAStartedSeedBesideTheRestoredSession() = runBlocking {
        val rig = Rig(now = 2_000L)
        val original = rig.seededId()
        rig.controller.delete(original)
        val seed = rig.repo.sessions.single()
        rig.controller.play(seed.id)

        assertEquals(StopwatchCommandResult.Applied, rig.controller.undo())

        assertEquals(setOf(original, seed.id), rig.repo.sessions.map { it.id }.toSet())
        assertEquals(StopwatchPhase.Running, rig.repo.require(seed.id).phase)
        assertEquals(StopwatchPhase.Idle, rig.repo.require(original).phase)
    }

    @Test
    fun deleteFromEditor_clearsPendingUndoForThatId() = runBlocking {
        val rig = Rig(now = 1L)
        val original = rig.seededId()
        rig.controller.delete(original)
        assertEquals(StopwatchCommandResult.Applied, rig.controller.deleteFromEditor(original))

        assertEquals(StopwatchCommandResult.Refused, rig.controller.undo())
        assertEquals(1, rig.repo.sessions.size)
        assertTrue(rig.repo.sessions.single().id != original)
    }

    @Test
    fun setLabel_blankBecomesNull() = runBlocking {
        val rig = Rig(now = 1L)
        val id = rig.seededId()
        assertEquals(StopwatchCommandResult.Applied, rig.controller.setLabel(id, "  "))
        assertNull(rig.repo.require(id).label)
        assertEquals(StopwatchCommandResult.Applied, rig.controller.setLabel(id, "Cook"))
        assertEquals("Cook", rig.repo.require(id).label)
    }

    private class Rig(var now: Long) {
        val repo = FakeRepo()
        val shade = FakeShade()
        val controller = StopwatchController(
            repository = repo,
            shade = shade,
            nowElapsedRealtime = { now }
        )

        suspend fun seededId(): Long {
            controller.softRestore()
            shade.events.clear()
            return repo.sessions.single().id
        }
    }

    private class FakeRepo : StopwatchRepository {
        var sessions: List<StopwatchSession> = emptyList()
        private val flow = MutableStateFlow(sessions)
        private var nextId = 1L

        override fun observeAll(): Flow<List<StopwatchSession>> = flow.map { it }

        override suspend fun getAll(): List<StopwatchSession> = sessions

        override suspend fun get(id: Long): StopwatchSession? = sessions.find { it.id == id }

        override suspend fun insert(session: StopwatchSession): Long {
            val id = nextId++
            sessions = (sessions + session.copy(id = id)).sortedBy { it.id }
            flow.value = sessions
            return id
        }

        override suspend fun upsert(session: StopwatchSession) {
            sessions = sessions.map { if (it.id == session.id) session else it }
                .let { list ->
                    if (list.any { it.id == session.id }) list else list + session
                }
                .sortedBy { it.id }
            flow.value = sessions
        }

        override suspend fun ensureSeeded() {
            if (sessions.isEmpty()) {
                insert(StopwatchSession.idle())
            }
        }

        override suspend fun delete(id: Long) {
            sessions = sessions.filterNot { it.id == id }
            flow.value = sessions
        }

        override suspend fun deleteAndReseedIfLast(id: Long) {
            sessions = sessions.filterNot { it.id == id }
            flow.value = sessions
            if (sessions.isEmpty()) {
                insert(StopwatchSession.idle())
            }
        }

        override suspend fun replaceAllWithIdleSeed() {
            sessions = emptyList()
            flow.value = sessions
            insert(StopwatchSession.idle())
        }

        fun require(id: Long): StopwatchSession = sessions.first { it.id == id }
    }

    private class FakeShade : StopwatchSessionShade {
        val events = mutableListOf<String>()
        override suspend fun sync(sessions: List<StopwatchSession>) {
            events += "sync:${sessions.size}"
        }

        override suspend fun stopAndCancel() {
            events += "stopAndCancel"
        }
    }
}

package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.domain.repository.StopwatchRepository
import com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchCommandResult
import com.elroi.lemurloop.domain.stopwatch.StopwatchController
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.StopwatchSessionShade
import com.elroi.lemurloop.domain.stopwatch.StopwatchSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StopwatchDataWiperTest {

    @Test
    fun wipe_leavesOneIdleSeedThenClearsSettings() = runBlocking {
        val events = mutableListOf<String>()
        val repo = object : StopwatchRepository {
            var sessions: List<StopwatchSession> = emptyList()
            private val flow = MutableStateFlow(sessions)
            private var nextId = 1L

            override fun observeAll(): Flow<List<StopwatchSession>> = flow.map { it }
            override suspend fun getAll(): List<StopwatchSession> = sessions
            override suspend fun get(id: Long): StopwatchSession? = sessions.find { it.id == id }
            override suspend fun insert(session: StopwatchSession): Long {
                val id = nextId++
                sessions = sessions + session.copy(id = id)
                flow.value = sessions
                events += "insertSeed"
                return id
            }

            override suspend fun upsert(session: StopwatchSession) {
                sessions = sessions.map { if (it.id == session.id) session else it }
                flow.value = sessions
            }

            override suspend fun ensureSeeded() {
                if (sessions.isEmpty()) insert(StopwatchSession.idle())
            }

            override suspend fun delete(id: Long) = Unit

            override suspend fun deleteAndReseedIfLast(id: Long) = Unit

            override suspend fun replaceAllWithIdleSeed() {
                events += "replaceAllWithIdleSeed"
                sessions = emptyList()
                flow.value = sessions
                insert(StopwatchSession.idle())
            }
        }
        val shade = object : StopwatchSessionShade {
            override suspend fun sync(sessions: List<StopwatchSession>) {
                events += "sync:${sessions.size}"
            }

            override suspend fun stopAndCancel() {
                events += "stopAndCancel"
            }
        }
        val controller = StopwatchController(
            repository = repo,
            shade = shade,
            nowElapsedRealtime = { 1L }
        )
        controller.softRestore()
        val id = repo.sessions.single().id
        assertEquals(StopwatchCommandResult.Applied, controller.play(id))
        events.clear()

        val wiper = StopwatchDataWiper(
            controller = controller,
            settingsRepository = object : StopwatchSettingsRepository {
                override suspend fun get(): StopwatchSettings = StopwatchSettings()
                override fun observe(): Flow<StopwatchSettings> = flowOf(StopwatchSettings())
                override suspend fun update(settings: StopwatchSettings) = Unit
                override suspend fun clear() {
                    events += "clearSettings"
                }
            }
        )

        wiper.wipe()

        assertEquals(
            listOf("stopAndCancel", "replaceAllWithIdleSeed", "insertSeed", "sync:1", "clearSettings"),
            events
        )
        assertEquals(1, repo.sessions.size)
        assertEquals(StopwatchPhase.Idle, repo.sessions.single().phase)
        assertNull(repo.sessions.single().label)
    }
}

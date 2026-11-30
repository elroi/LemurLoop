package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.domain.repository.StopwatchRepository
import com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchCommandResult
import com.elroi.lemurloop.domain.stopwatch.StopwatchController
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.StopwatchSessionShade
import com.elroi.lemurloop.domain.stopwatch.StopwatchSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class StopwatchDataWiperTest {

    @Test
    fun wipe_clearsViaControllerThenClearsSettings() = runBlocking {
        val events = mutableListOf<String>()
        val repo = object : StopwatchRepository {
            var session = StopwatchSession.idle()
            private val flow = MutableStateFlow(session)
            override fun observe(): Flow<StopwatchSession> = flow
            override suspend fun get(): StopwatchSession = session
            override suspend fun upsert(session: StopwatchSession) {
                this.session = session
                flow.value = session
            }

            override suspend fun clear() {
                events += "clearSession"
                session = StopwatchSession.idle()
                flow.value = session
            }
        }
        val shade = object : StopwatchSessionShade {
            override suspend fun sync(session: StopwatchSession) {
                events += "sync:${session.phase.name}"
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
        assertEquals(StopwatchCommandResult.Applied, controller.play())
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

        assertEquals(listOf("stopAndCancel", "clearSession", "clearSettings"), events)
        assertEquals(StopwatchSession.idle(), repo.session)
    }
}

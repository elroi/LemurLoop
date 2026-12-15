package com.elroi.lemurloop.ui.viewmodel

import com.elroi.lemurloop.domain.repository.StopwatchRepository
import com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchController
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.StopwatchSessionShade
import com.elroi.lemurloop.domain.stopwatch.StopwatchSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StopwatchViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_afterSoftRestore_exposesSeededSessionsAndReady() = runTest {
        val rig = Rig(now = 1_000L)
        val viewModel = StopwatchViewModel(rig.controller, rig.settings)
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.ready)
        assertEquals(1, state.sessions.size)
        assertTrue(state.sessions.single().id > 0L)
        assertEquals(StopwatchPhase.Idle, state.sessions.single().phase)
    }

    @Test
    fun keepScreenOn_trueWhenAnyRunningAndSettingOn() = runTest {
        val rig = Rig(now = 1_000L)
        val viewModel = StopwatchViewModel(rig.controller, rig.settings)
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        val a = viewModel.uiState.value.sessions.single().id
        viewModel.create()
        advanceUntilIdle()
        val b = viewModel.uiState.value.sessions.last().id
        viewModel.play(a)
        viewModel.play(b)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.sessions.count { it.phase == StopwatchPhase.Running })
        assertTrue(state.keepScreenOn)
    }

    @Test
    fun keepScreenOn_falseWhenSettingOffEvenIfRunning() = runTest {
        val rig = Rig(now = 1_000L)
        rig.settings.flow.value = StopwatchSettings(keepScreenOn = false)
        val viewModel = StopwatchViewModel(rig.controller, rig.settings)
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val id = viewModel.uiState.value.sessions.single().id
        viewModel.play(id)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.keepScreenOn)
    }

    @Test
    fun canLap_falseAtMaxLapsForThatSession() = runTest {
        val rig = Rig(now = 1_000L)
        val viewModel = StopwatchViewModel(rig.controller, rig.settings)
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val id = viewModel.uiState.value.sessions.single().id
        viewModel.play(id)
        advanceUntilIdle()
        repeat(200) {
            rig.now += 10L
            viewModel.lap(id)
            advanceUntilIdle()
        }

        val session = viewModel.uiState.value.sessions.single { it.id == id }
        assertEquals(200, session.laps.size)
        assertFalse(viewModel.uiState.value.canLap(session))
    }

    @Test
    fun create_addsIdleUnnamedRow() = runTest {
        val rig = Rig(now = 1L)
        val viewModel = StopwatchViewModel(rig.controller, rig.settings)
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()

        viewModel.create()
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.sessions.size)
        assertTrue(viewModel.uiState.value.sessions.all { it.phase == StopwatchPhase.Idle })
        assertTrue(viewModel.uiState.value.sessions.all { it.label == null })
    }

    @Test
    fun setLabel_andDelete_updateSessions() = runTest {
        val rig = Rig(now = 1L)
        val viewModel = StopwatchViewModel(rig.controller, rig.settings)
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val firstId = viewModel.uiState.value.sessions.single().id
        viewModel.create()
        advanceUntilIdle()
        val secondId = viewModel.uiState.value.sessions.last().id

        viewModel.setLabel(secondId, "Cook")
        advanceUntilIdle()
        assertEquals("Cook", viewModel.uiState.value.sessions.first { it.id == secondId }.label)

        viewModel.delete(secondId)
        advanceUntilIdle()
        assertEquals(listOf(firstId), viewModel.uiState.value.sessions.map { it.id })
    }

    @Test
    fun deleteLast_leavesOneSeededIdle() = runTest {
        val rig = Rig(now = 1L)
        val viewModel = StopwatchViewModel(rig.controller, rig.settings)
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val id = viewModel.uiState.value.sessions.single().id

        viewModel.delete(id)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.ready)
        assertEquals(1, state.sessions.size)
        assertTrue(state.sessions.single().id != id)
        assertEquals(StopwatchPhase.Idle, state.sessions.single().phase)
    }

    private class Rig(var now: Long) {
        val repo = FakeRepo()
        val shade = FakeShade()
        val settings = FakeSettings()
        val controller = StopwatchController(
            repository = repo,
            shade = shade,
            nowElapsedRealtime = { now }
        )
    }

    private class FakeSettings : StopwatchSettingsRepository {
        val flow = MutableStateFlow(StopwatchSettings())
        override suspend fun get(): StopwatchSettings = flow.value
        override fun observe(): Flow<StopwatchSettings> = flow
        override suspend fun update(settings: StopwatchSettings) {
            flow.value = settings
        }
        override suspend fun clear() {
            flow.value = StopwatchSettings()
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
    }

    private class FakeShade : StopwatchSessionShade {
        override suspend fun sync(sessions: List<StopwatchSession>) = Unit
        override suspend fun stopAndCancel() = Unit
    }
}

package com.elroi.lemurloop.ui.viewmodel

import com.elroi.lemurloop.domain.repository.TimerRepository
import com.elroi.lemurloop.domain.repository.TimerSettingsRepository
import com.elroi.lemurloop.domain.scheduler.TimerScheduler
import com.elroi.lemurloop.domain.timer.CountdownTimer
import com.elroi.lemurloop.domain.timer.TimerLimits
import com.elroi.lemurloop.domain.timer.TimerRingControls
import com.elroi.lemurloop.domain.timer.TimerRingStop
import com.elroi.lemurloop.domain.timer.TimerSettings
import com.elroi.lemurloop.domain.timer.TimerVoiceCueCoordinatorPort
import com.elroi.lemurloop.domain.timer.TimerVoiceCueRebuildReason
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModelTest {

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
    fun requestAdd_atTwentyTimers_setsTheLimitAndDoesNotOpenTheKeypad() {
        val repository = CountingTimers(TimerLimits.MAX_TIMERS)
        val viewModel = viewModel(repository)
        val scope = subscribe(viewModel)
        var opened = false

        viewModel.requestAdd { opened = true }

        assertTrue(viewModel.state.value.limitReached)
        assertFalse(opened)
        stop(viewModel, scope)
    }

    @Test
    fun requestAdd_belowTheCap_opensTheKeypad() {
        val repository = CountingTimers(3)
        val viewModel = viewModel(repository)
        val scope = subscribe(viewModel)
        var opened = false

        viewModel.requestAdd { opened = true }

        assertFalse(viewModel.state.value.limitReached)
        assertTrue(opened)
        stop(viewModel, scope)
    }

    /**
     * Subscribes on the unconfined test dispatcher without [runTest]. [runTest] finishes by
     * advancing its scheduler until idle, and [TimerViewModel]'s clock loop delays forever.
     */
    private fun subscribe(viewModel: TimerViewModel): CoroutineScope {
        val scope = CoroutineScope(dispatcher)
        scope.launch { viewModel.state.collect {} }
        return scope
    }

    private fun stop(viewModel: TimerViewModel, scope: CoroutineScope) {
        scope.coroutineContext[Job]?.cancel()
        viewModel.viewModelScope.coroutineContext[Job]?.cancel()
    }

    private fun viewModel(repository: TimerRepository) = TimerViewModel(
        repository = repository,
        settingsRepository = object : TimerSettingsRepository {
            override suspend fun get(): TimerSettings = TimerSettings()
            override fun observe(): Flow<TimerSettings> = flowOf(TimerSettings())
            override suspend fun update(settings: TimerSettings) = Unit
            override suspend fun clear() = Unit
        },
        scheduler = object : TimerScheduler {
            override fun schedule(timerId: Long, triggerAtEpochMillis: Long) = Unit
            override fun cancel(timerId: Long) = Unit
        },
        ringStop = TimerRingStop {},
        voiceCues = object : TimerVoiceCueCoordinatorPort {
            override fun onTimerChanged(timerId: Long, reason: TimerVoiceCueRebuildReason) = Unit
            override fun onVoiceGlobalsChanged() = Unit
            override fun cancel(timerId: Long) = Unit
            override fun cancelAll() = Unit
        },
        ringControls = TimerRingControls {},
    )

    private class CountingTimers(private val size: Int) : TimerRepository {
        override fun observeAll(): Flow<List<CountdownTimer>> = MutableStateFlow(emptyList())
        override suspend fun getAll(): List<CountdownTimer> = emptyList()
        override suspend fun getById(id: Long): CountdownTimer? = null
        override suspend fun upsert(timer: CountdownTimer): Long = timer.id
        override suspend fun delete(id: Long) = Unit
        override suspend fun deleteAll() = Unit
        override suspend fun count(): Int = size
    }
}

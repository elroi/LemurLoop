package com.elroi.lemurloop.ui.viewmodel

import com.elroi.lemurloop.domain.alarm.QuickAlarmSettings
import com.elroi.lemurloop.domain.repository.QuickAlarmSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class QuickAlarmSettingsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: FakeQuickAlarmSettingsRepository
    private lateinit var viewModel: QuickAlarmSettingsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeQuickAlarmSettingsRepository()
        viewModel = QuickAlarmSettingsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun setIsSnoozeEnabled_false_keepsDuration() = runTest {
        repository.seed(QuickAlarmSettings(isSnoozeEnabled = true, snoozeDurationMinutes = 9))

        viewModel.setIsSnoozeEnabled(false)
        dispatcher.scheduler.advanceUntilIdle()

        val stored = repository.get()
        assertFalse(stored.isSnoozeEnabled)
        assertEquals(9, stored.snoozeDurationMinutes)
    }

    @Test
    fun setVibrationPattern_pulse_normalizesToRapidPulse() = runTest {
        viewModel.setVibrationPattern("PULSE")
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("RAPID_PULSE", repository.get().vibrationPattern)
    }

    @Test
    fun setSmileToDismiss_withMathFallback_bumpsMathDifficulty() = runTest {
        repository.seed(
            QuickAlarmSettings(
                smileToDismiss = false,
                smileFallbackMethod = "MATH",
                mathDifficulty = 0,
            ),
        )

        viewModel.setSmileToDismiss(true)
        dispatcher.scheduler.advanceUntilIdle()

        val stored = repository.get()
        assertTrue(stored.smileToDismiss)
        assertEquals(1, stored.mathDifficulty)
    }

    @Test
    fun setAiPersona_isIgnored_staysCoach() = runTest {
        // G2: no persona picker; normalize forces COACH even if a setter exists.
        viewModel.setIsBriefingEnabled(true)
        dispatcher.scheduler.advanceUntilIdle()
        repository.update { it.copy(aiPersona = "COMEDIAN") }
        assertEquals("COACH", repository.get().aiPersona)
        assertTrue(viewModel.settings.first().isBriefingEnabled)
    }

    private class FakeQuickAlarmSettingsRepository : QuickAlarmSettingsRepository {
        private val state = MutableStateFlow(QuickAlarmSettings())

        fun seed(settings: QuickAlarmSettings) {
            state.value = settings.normalized()
        }

        override suspend fun get(): QuickAlarmSettings = state.value

        override fun observe(): Flow<QuickAlarmSettings> = state

        override suspend fun update(transform: (QuickAlarmSettings) -> QuickAlarmSettings) {
            state.value = transform(state.value).normalized()
        }

        override suspend fun clear() {
            state.value = QuickAlarmSettings()
        }
    }
}

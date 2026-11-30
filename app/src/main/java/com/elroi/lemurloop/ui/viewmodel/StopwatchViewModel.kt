package com.elroi.lemurloop.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchController
import com.elroi.lemurloop.domain.stopwatch.StopwatchLimits
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.keepStopwatchScreenOn
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StopwatchUiState(
    val session: StopwatchSession = StopwatchSession.idle(),
    val keepScreenOnSetting: Boolean = true,
    val ready: Boolean = false
) {
    val keepScreenOn: Boolean
        get() = keepStopwatchScreenOn(session.phase, keepScreenOnSetting)

    val canLap: Boolean
        get() = session.phase == StopwatchPhase.Running &&
            session.laps.size < StopwatchLimits.MAX_LAPS
}

@HiltViewModel
class StopwatchViewModel @Inject constructor(
    private val controller: StopwatchController,
    settingsRepository: StopwatchSettingsRepository
) : ViewModel() {

    val uiState = combine(
        controller.observe(),
        settingsRepository.observe()
    ) { session, settings ->
        StopwatchUiState(
            session = session,
            keepScreenOnSetting = settings.keepScreenOn,
            ready = true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StopwatchUiState())

    init {
        viewModelScope.launch {
            controller.softRestore()
        }
    }

    fun play() = run { controller.play() }
    fun pause() = run { controller.pause() }
    fun lap() = run { controller.lap() }
    fun reset() = run { controller.reset() }

    private fun run(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}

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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Phase-1 bridge: existing single-card UI drives the first row (`id ASC`) until list UI lands.
 */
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

    private val primarySession = controller.observeAll().map { sessions ->
        sessions.firstOrNull() ?: StopwatchSession.idle()
    }

    val uiState = combine(
        primarySession,
        settingsRepository.observe()
    ) { session, settings ->
        StopwatchUiState(
            session = session,
            keepScreenOnSetting = settings.keepScreenOn,
            ready = session.id > 0L
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StopwatchUiState())

    init {
        viewModelScope.launch {
            controller.softRestore()
        }
    }

    fun play() = runWithPrimary { id -> controller.play(id) }
    fun pause() = runWithPrimary { id -> controller.pause(id) }
    fun lap() = runWithPrimary { id -> controller.lap(id) }
    fun reset() = runWithPrimary { id -> controller.reset(id) }

    private fun runWithPrimary(block: suspend (Long) -> Unit) {
        viewModelScope.launch {
            val id = uiState.value.session.id
            if (id > 0L) block(id)
        }
    }
}

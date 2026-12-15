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
    val sessions: List<StopwatchSession> = emptyList(),
    val keepScreenOnSetting: Boolean = true,
    val ready: Boolean = false
) {
    val keepScreenOn: Boolean
        get() = keepStopwatchScreenOn(sessions, keepScreenOnSetting)

    fun canLap(session: StopwatchSession): Boolean =
        session.phase == StopwatchPhase.Running &&
            session.laps.size < StopwatchLimits.MAX_LAPS
}

@HiltViewModel
class StopwatchViewModel @Inject constructor(
    private val controller: StopwatchController,
    settingsRepository: StopwatchSettingsRepository
) : ViewModel() {

    val uiState = combine(
        controller.observeAll(),
        settingsRepository.observe()
    ) { sessions, settings ->
        StopwatchUiState(
            sessions = sessions,
            keepScreenOnSetting = settings.keepScreenOn,
            ready = sessions.isNotEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StopwatchUiState())

    init {
        viewModelScope.launch {
            controller.softRestore()
        }
    }

    fun play(id: Long) = run { controller.play(id) }
    fun pause(id: Long) = run { controller.pause(id) }
    fun lap(id: Long) = run { controller.lap(id) }
    fun reset(id: Long) = run { controller.reset(id) }
    fun create() = run { controller.create() }
    fun delete(id: Long) = run { controller.delete(id) }
    fun deleteFromEditor(id: Long) = run { controller.deleteFromEditor(id) }
    fun undo() = run { controller.undo() }
    fun clearUndo(id: Long) = run { controller.clearUndo(id) }
    fun setLabel(id: Long, label: String?) = run { controller.setLabel(id, label) }

    private fun run(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}

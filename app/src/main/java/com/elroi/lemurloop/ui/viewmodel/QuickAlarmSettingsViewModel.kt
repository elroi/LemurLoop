package com.elroi.lemurloop.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elroi.lemurloop.domain.alarm.QuickAlarmSettings
import com.elroi.lemurloop.domain.repository.QuickAlarmSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class QuickAlarmSettingsViewModel @Inject constructor(
    private val repository: QuickAlarmSettingsRepository,
) : ViewModel() {
    val settings = repository.observe().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        QuickAlarmSettings(),
    )

    fun setDefaultLabel(label: String) = update { it.copy(defaultLabel = label) }

    fun setDefaultDurationMinutes(minutes: Int) =
        update { it.copy(defaultDurationMinutes = minutes) }

    fun setPresetMinutes(index: Int, minutes: Int) = update { current ->
        when (index) {
            0 -> current.copy(preset0Minutes = minutes)
            1 -> current.copy(preset1Minutes = minutes)
            2 -> current.copy(preset2Minutes = minutes)
            else -> current
        }
    }

    private fun update(change: (QuickAlarmSettings) -> QuickAlarmSettings) {
        viewModelScope.launch {
            repository.update(change)
        }
    }
}

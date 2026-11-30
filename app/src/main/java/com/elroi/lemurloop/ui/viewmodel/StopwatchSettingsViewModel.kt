package com.elroi.lemurloop.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class StopwatchSettingsViewModel @Inject constructor(
    private val repository: StopwatchSettingsRepository
) : ViewModel() {
    val settings = repository.observe().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StopwatchSettings()
    )

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            repository.update(repository.get().copy(keepScreenOn = enabled))
        }
    }
}

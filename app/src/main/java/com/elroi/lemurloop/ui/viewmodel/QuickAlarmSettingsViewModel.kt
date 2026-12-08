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

    fun setIsSoundEnabled(enabled: Boolean) = update { it.copy(isSoundEnabled = enabled) }

    fun setIsVibrate(enabled: Boolean) = update { it.copy(isVibrate = enabled) }

    fun setDefaultSoundUri(uri: String?) = update { it.copy(defaultSoundUri = uri) }

    fun setIsGentleWake(enabled: Boolean) = update { it.copy(isGentleWake = enabled) }

    fun setCrescendoDurationMinutes(minutes: Int) =
        update { it.copy(crescendoDurationMinutes = minutes) }

    fun setVibrationPattern(pattern: String) = update { it.copy(vibrationPattern = pattern) }

    fun setVibrationCrescendoStartGapSeconds(seconds: Int) =
        update { it.copy(vibrationCrescendoStartGapSeconds = seconds) }

    fun setIsSmoothFadeOut(enabled: Boolean) = update { it.copy(isSmoothFadeOut = enabled) }

    fun setIsSnoozeEnabled(enabled: Boolean) = update { it.copy(isSnoozeEnabled = enabled) }

    fun setSnoozeDurationMinutes(minutes: Int) =
        update { it.copy(snoozeDurationMinutes = minutes) }

    fun setIsEvasiveSnooze(enabled: Boolean) = update { it.copy(isEvasiveSnooze = enabled) }

    fun setEvasiveSnoozesBeforeMoving(count: Int) =
        update { it.copy(evasiveSnoozesBeforeMoving = count) }

    fun setMathDifficulty(difficulty: Int) = update { it.copy(mathDifficulty = difficulty) }

    fun setMathProblemCount(count: Int) = update { it.copy(mathProblemCount = count) }

    fun setMathGraduallyIncreaseDifficulty(enabled: Boolean) =
        update { it.copy(mathGraduallyIncreaseDifficulty = enabled) }

    fun setSmileToDismiss(enabled: Boolean) = update { current ->
        val nextDifficulty =
            if (enabled && current.smileFallbackMethod == "MATH" && current.mathDifficulty == 0) {
                1
            } else {
                current.mathDifficulty
            }
        current.copy(smileToDismiss = enabled, mathDifficulty = nextDifficulty)
    }

    fun setSmileFallbackMethod(method: String) = update { current ->
        val nextDifficulty =
            if (current.smileToDismiss && method == "MATH" && current.mathDifficulty == 0) {
                1
            } else {
                current.mathDifficulty
            }
        current.copy(smileFallbackMethod = method, mathDifficulty = nextDifficulty)
    }

    fun setIsSmartWakeupEnabled(enabled: Boolean) =
        update { it.copy(isSmartWakeupEnabled = enabled) }

    fun setWakeupCheckDelayMinutes(minutes: Int) =
        update { it.copy(wakeupCheckDelayMinutes = minutes) }

    fun setWakeupCheckTimeoutSeconds(seconds: Int) =
        update { it.copy(wakeupCheckTimeoutSeconds = seconds) }

    fun setIsBriefingEnabled(enabled: Boolean) = update { it.copy(isBriefingEnabled = enabled) }

    fun setIsTtsEnabled(enabled: Boolean) = update { it.copy(isTtsEnabled = enabled) }

    fun setBriefingTimeoutSeconds(seconds: Int) =
        update { it.copy(briefingTimeoutSeconds = seconds) }

    private fun update(change: (QuickAlarmSettings) -> QuickAlarmSettings) {
        viewModelScope.launch {
            repository.update(change)
        }
    }
}

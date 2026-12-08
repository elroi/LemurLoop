package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.manager.AlarmDefaults
import com.elroi.lemurloop.domain.model.Alarm
import java.time.LocalTime

object QuickAlarmFactory {

    fun create(
        resolvedTime: LocalTime,
        label: String,
        defaults: AlarmDefaults,
    ): Alarm {
        require(label.isNotBlank()) { "Quick alarm label must not be blank" }
        return Alarm(
            time = resolvedTime,
            label = label,
            isEnabled = true,
            daysOfWeek = emptyList(),
            soundUri = defaults.defaultSoundUri,
            aiPersona = defaults.aiPersona,
            userName = defaults.briefingUserName.trim().ifBlank { null },
            snoozeDurationMinutes = defaults.snoozeDurationMinutes,
            isGentleWake = defaults.isGentleWake,
            crescendoDurationMinutes = defaults.crescendoDurationMinutes,
            mathDifficulty = defaults.mathDifficulty,
            mathProblemCount = defaults.mathProblemCount,
            mathGraduallyIncreaseDifficulty = defaults.mathGraduallyIncreaseDifficulty,
            smileToDismiss = defaults.smileToDismiss,
            smileFallbackMethod = defaults.smileFallbackMethod,
            isBriefingEnabled = defaults.isBriefingEnabled,
            isTtsEnabled = defaults.isTtsEnabled,
            isVibrate = defaults.isVibrate,
            isSoundEnabled = defaults.isSoundEnabled,
            isEvasiveSnooze = defaults.isEvasiveSnooze,
            evasiveSnoozesBeforeMoving = defaults.evasiveSnoozesBeforeMoving,
            isSmoothFadeOut = defaults.isSmoothFadeOut,
            isSnoozeEnabled = defaults.isSnoozeEnabled,
            isSmartWakeupEnabled = defaults.isSmartWakeupEnabled,
            wakeupCheckDelayMinutes = defaults.wakeupCheckDelayMinutes,
            wakeupCheckTimeoutSeconds = defaults.wakeupCheckTimeoutSeconds,
            briefingTimeoutSeconds = defaults.briefingTimeoutSeconds,
            vibrationPattern = defaults.vibrationPattern,
            vibrationCrescendoStartGapSeconds = defaults.vibrationCrescendoStartGapSeconds,
            // buddy / notifyBuddy* / buddyLifecycle* / isVoiceChallengeEnabled: Alarm defaults
        )
    }
}

package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.model.Alarm
import java.time.LocalTime

object QuickAlarmFactory {

    fun create(
        resolvedTime: LocalTime,
        label: String,
        settings: QuickAlarmSettings,
    ): Alarm {
        require(label.isNotBlank()) { "Quick alarm label must not be blank" }
        val normalized = settings.normalized()
        return Alarm(
            time = resolvedTime,
            label = label,
            isEnabled = true,
            daysOfWeek = emptyList(),
            soundUri = normalized.defaultSoundUri,
            aiPersona = normalized.aiPersona,
            userName = null,
            snoozeDurationMinutes = normalized.snoozeDurationMinutes,
            isGentleWake = normalized.isGentleWake,
            crescendoDurationMinutes = normalized.crescendoDurationMinutes,
            mathDifficulty = normalized.mathDifficulty,
            mathProblemCount = normalized.mathProblemCount,
            mathGraduallyIncreaseDifficulty = normalized.mathGraduallyIncreaseDifficulty,
            smileToDismiss = normalized.smileToDismiss,
            smileFallbackMethod = normalized.smileFallbackMethod,
            isBriefingEnabled = normalized.isBriefingEnabled,
            isTtsEnabled = normalized.isTtsEnabled,
            isVibrate = normalized.isVibrate,
            isSoundEnabled = normalized.isSoundEnabled,
            isEvasiveSnooze = normalized.isEvasiveSnooze,
            evasiveSnoozesBeforeMoving = normalized.evasiveSnoozesBeforeMoving,
            isSmoothFadeOut = normalized.isSmoothFadeOut,
            isSnoozeEnabled = normalized.isSnoozeEnabled,
            isSmartWakeupEnabled = normalized.isSmartWakeupEnabled,
            wakeupCheckDelayMinutes = normalized.wakeupCheckDelayMinutes,
            wakeupCheckTimeoutSeconds = normalized.wakeupCheckTimeoutSeconds,
            briefingTimeoutSeconds = normalized.briefingTimeoutSeconds,
            vibrationPattern = normalized.vibrationPattern,
            vibrationCrescendoStartGapSeconds = normalized.vibrationCrescendoStartGapSeconds,
            // buddy / notifyBuddy* / buddyLifecycle* / isVoiceChallengeEnabled: Alarm defaults
        )
    }
}

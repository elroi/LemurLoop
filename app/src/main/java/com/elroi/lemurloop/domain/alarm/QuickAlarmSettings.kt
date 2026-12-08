package com.elroi.lemurloop.domain.alarm

/**
 * Dedicated Quick Alarm create-time defaults (own DataStore — not [com.elroi.lemurloop.domain.manager.SettingsManager]).
 *
 * Ring field defaults match unset `alarmDefaultsFlow` fallbacks (e.g. mathProblemCount = 3),
 * not [com.elroi.lemurloop.domain.manager.AlarmDefaults] constructor defaults.
 */
data class QuickAlarmSettings(
    // Sheet
    val defaultLabel: String = "",
    val defaultDurationMinutes: Int = 0,
    val preset0Minutes: Int = 30,
    val preset1Minutes: Int = 120,
    val preset2Minutes: Int = 480,
    // Ring (create path)
    val snoozeDurationMinutes: Int = 5,
    val isGentleWake: Boolean = false,
    val crescendoDurationMinutes: Int = 1,
    val mathDifficulty: Int = 0,
    val mathProblemCount: Int = 3,
    val mathGraduallyIncreaseDifficulty: Boolean = false,
    val smileToDismiss: Boolean = false,
    val smileFallbackMethod: String = "MATH",
    val isBriefingEnabled: Boolean = true,
    val isTtsEnabled: Boolean = true,
    val isVibrate: Boolean = true,
    val isSoundEnabled: Boolean = true,
    val isEvasiveSnooze: Boolean = false,
    val evasiveSnoozesBeforeMoving: Int = 0,
    val isSmoothFadeOut: Boolean = true,
    val isSnoozeEnabled: Boolean = true,
    val defaultSoundUri: String? = null,
    val aiPersona: String = "COACH",
    val isSmartWakeupEnabled: Boolean = false,
    val wakeupCheckDelayMinutes: Int = 3,
    val wakeupCheckTimeoutSeconds: Int = 60,
    val briefingTimeoutSeconds: Int = 30,
    val vibrationPattern: String = "BASIC",
    val vibrationCrescendoStartGapSeconds: Int = 30,
) {
    val presetMinutes: List<Int>
        get() = listOf(preset0Minutes, preset1Minutes, preset2Minutes)

    fun normalized(): QuickAlarmSettings {
        val maxDuration = QuickAlarmDuration.MAX_TOTAL_MINUTES
        val smileFallback = when (smileFallbackMethod.uppercase()) {
            "NONE" -> "NONE"
            else -> "MATH"
        }
        val pattern = when (vibrationPattern.uppercase()) {
            "RAPID_PULSE", "PULSE" -> "RAPID_PULSE"
            "HEARTBEAT" -> "HEARTBEAT"
            "STACCATO" -> "STACCATO"
            else -> "BASIC"
        }
        // Smile + MATH fallback with difficulty 0 skips every challenge at ring time.
        val clampedMathDifficulty = mathDifficulty.coerceIn(0, 3).let { difficulty ->
            if (smileToDismiss && smileFallback == "MATH" && difficulty == 0) 1 else difficulty
        }
        return copy(
            defaultDurationMinutes = defaultDurationMinutes.coerceIn(0, maxDuration),
            preset0Minutes = preset0Minutes.coerceIn(0, maxDuration),
            preset1Minutes = preset1Minutes.coerceIn(0, maxDuration),
            preset2Minutes = preset2Minutes.coerceIn(0, maxDuration),
            snoozeDurationMinutes = snoozeDurationMinutes.coerceIn(0, 60),
            crescendoDurationMinutes = crescendoDurationMinutes.coerceIn(0, 20),
            mathDifficulty = clampedMathDifficulty,
            mathProblemCount = mathProblemCount.coerceIn(1, 10),
            smileFallbackMethod = smileFallback,
            evasiveSnoozesBeforeMoving = evasiveSnoozesBeforeMoving.coerceIn(0, 5),
            defaultSoundUri = defaultSoundUri?.ifBlank { null },
            aiPersona = "COACH",
            wakeupCheckDelayMinutes = wakeupCheckDelayMinutes.coerceIn(1, 10),
            wakeupCheckTimeoutSeconds = wakeupCheckTimeoutSeconds.coerceIn(10, 120),
            briefingTimeoutSeconds = briefingTimeoutSeconds.coerceIn(10, 120),
            vibrationPattern = pattern,
            vibrationCrescendoStartGapSeconds = vibrationCrescendoStartGapSeconds.coerceIn(0, 60),
        )
    }
}

package com.elroi.lemurloop.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.elroi.lemurloop.domain.alarm.QuickAlarmSettings
import com.elroi.lemurloop.domain.repository.QuickAlarmSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class QuickAlarmSettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : QuickAlarmSettingsRepository {

    override suspend fun get(): QuickAlarmSettings = read(dataStore.data.first())

    override fun observe(): Flow<QuickAlarmSettings> = dataStore.data.map { read(it) }

    override suspend fun update(transform: (QuickAlarmSettings) -> QuickAlarmSettings) {
        dataStore.edit { prefs ->
            val next = transform(read(prefs)).normalized()
            write(prefs, next)
        }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private fun read(prefs: Preferences): QuickAlarmSettings {
        val defaults = QuickAlarmSettings()
        return QuickAlarmSettings(
            defaultLabel = prefs[DEFAULT_LABEL] ?: defaults.defaultLabel,
            defaultDurationMinutes = prefs[DEFAULT_DURATION_MINUTES] ?: defaults.defaultDurationMinutes,
            preset0Minutes = prefs[PRESET_0_MINUTES] ?: defaults.preset0Minutes,
            preset1Minutes = prefs[PRESET_1_MINUTES] ?: defaults.preset1Minutes,
            preset2Minutes = prefs[PRESET_2_MINUTES] ?: defaults.preset2Minutes,
            snoozeDurationMinutes = prefs[SNOOZE_DURATION_MINUTES] ?: defaults.snoozeDurationMinutes,
            isGentleWake = prefs[IS_GENTLE_WAKE] ?: defaults.isGentleWake,
            crescendoDurationMinutes = prefs[CRESCENDO_DURATION_MINUTES] ?: defaults.crescendoDurationMinutes,
            mathDifficulty = prefs[MATH_DIFFICULTY] ?: defaults.mathDifficulty,
            mathProblemCount = prefs[MATH_PROBLEM_COUNT] ?: defaults.mathProblemCount,
            mathGraduallyIncreaseDifficulty = prefs[MATH_GRADUAL] ?: defaults.mathGraduallyIncreaseDifficulty,
            smileToDismiss = prefs[SMILE_TO_DISMISS] ?: defaults.smileToDismiss,
            smileFallbackMethod = prefs[SMILE_FALLBACK] ?: defaults.smileFallbackMethod,
            isBriefingEnabled = prefs[IS_BRIEFING_ENABLED] ?: defaults.isBriefingEnabled,
            isTtsEnabled = prefs[IS_TTS_ENABLED] ?: defaults.isTtsEnabled,
            isVibrate = prefs[IS_VIBRATE] ?: defaults.isVibrate,
            isSoundEnabled = prefs[IS_SOUND_ENABLED] ?: defaults.isSoundEnabled,
            isEvasiveSnooze = prefs[IS_EVASIVE_SNOOZE] ?: defaults.isEvasiveSnooze,
            evasiveSnoozesBeforeMoving = prefs[EVASIVE_SNOOZES_BEFORE] ?: defaults.evasiveSnoozesBeforeMoving,
            isSmoothFadeOut = prefs[IS_SMOOTH_FADE_OUT] ?: defaults.isSmoothFadeOut,
            isSnoozeEnabled = prefs[IS_SNOOZE_ENABLED] ?: defaults.isSnoozeEnabled,
            defaultSoundUri = prefs[DEFAULT_SOUND_URI],
            aiPersona = prefs[AI_PERSONA] ?: defaults.aiPersona,
            isSmartWakeupEnabled = prefs[IS_SMART_WAKEUP] ?: defaults.isSmartWakeupEnabled,
            wakeupCheckDelayMinutes = prefs[WAKEUP_CHECK_DELAY] ?: defaults.wakeupCheckDelayMinutes,
            wakeupCheckTimeoutSeconds = prefs[WAKEUP_CHECK_TIMEOUT] ?: defaults.wakeupCheckTimeoutSeconds,
            briefingTimeoutSeconds = prefs[BRIEFING_TIMEOUT] ?: defaults.briefingTimeoutSeconds,
            vibrationPattern = prefs[VIBRATION_PATTERN] ?: defaults.vibrationPattern,
            vibrationCrescendoStartGapSeconds = prefs[VIBRATION_START_GAP]
                ?: defaults.vibrationCrescendoStartGapSeconds,
        ).normalized()
    }

    private fun write(prefs: MutablePreferences, settings: QuickAlarmSettings) {
        prefs[DEFAULT_LABEL] = settings.defaultLabel
        prefs[DEFAULT_DURATION_MINUTES] = settings.defaultDurationMinutes
        prefs[PRESET_0_MINUTES] = settings.preset0Minutes
        prefs[PRESET_1_MINUTES] = settings.preset1Minutes
        prefs[PRESET_2_MINUTES] = settings.preset2Minutes
        prefs[SNOOZE_DURATION_MINUTES] = settings.snoozeDurationMinutes
        prefs[IS_GENTLE_WAKE] = settings.isGentleWake
        prefs[CRESCENDO_DURATION_MINUTES] = settings.crescendoDurationMinutes
        prefs[MATH_DIFFICULTY] = settings.mathDifficulty
        prefs[MATH_PROBLEM_COUNT] = settings.mathProblemCount
        prefs[MATH_GRADUAL] = settings.mathGraduallyIncreaseDifficulty
        prefs[SMILE_TO_DISMISS] = settings.smileToDismiss
        prefs[SMILE_FALLBACK] = settings.smileFallbackMethod
        prefs[IS_BRIEFING_ENABLED] = settings.isBriefingEnabled
        prefs[IS_TTS_ENABLED] = settings.isTtsEnabled
        prefs[IS_VIBRATE] = settings.isVibrate
        prefs[IS_SOUND_ENABLED] = settings.isSoundEnabled
        prefs[IS_EVASIVE_SNOOZE] = settings.isEvasiveSnooze
        prefs[EVASIVE_SNOOZES_BEFORE] = settings.evasiveSnoozesBeforeMoving
        prefs[IS_SMOOTH_FADE_OUT] = settings.isSmoothFadeOut
        prefs[IS_SNOOZE_ENABLED] = settings.isSnoozeEnabled
        if (settings.defaultSoundUri == null) {
            prefs.remove(DEFAULT_SOUND_URI)
        } else {
            prefs[DEFAULT_SOUND_URI] = settings.defaultSoundUri
        }
        prefs[AI_PERSONA] = settings.aiPersona
        prefs[IS_SMART_WAKEUP] = settings.isSmartWakeupEnabled
        prefs[WAKEUP_CHECK_DELAY] = settings.wakeupCheckDelayMinutes
        prefs[WAKEUP_CHECK_TIMEOUT] = settings.wakeupCheckTimeoutSeconds
        prefs[BRIEFING_TIMEOUT] = settings.briefingTimeoutSeconds
        prefs[VIBRATION_PATTERN] = settings.vibrationPattern
        prefs[VIBRATION_START_GAP] = settings.vibrationCrescendoStartGapSeconds
    }

    companion object {
        private val DEFAULT_LABEL = stringPreferencesKey("default_label")
        private val DEFAULT_DURATION_MINUTES = intPreferencesKey("default_duration_minutes")
        private val PRESET_0_MINUTES = intPreferencesKey("preset_0_minutes")
        private val PRESET_1_MINUTES = intPreferencesKey("preset_1_minutes")
        private val PRESET_2_MINUTES = intPreferencesKey("preset_2_minutes")
        private val SNOOZE_DURATION_MINUTES = intPreferencesKey("snooze_duration_minutes")
        private val IS_GENTLE_WAKE = booleanPreferencesKey("is_gentle_wake")
        private val CRESCENDO_DURATION_MINUTES = intPreferencesKey("crescendo_duration_minutes")
        private val MATH_DIFFICULTY = intPreferencesKey("math_difficulty")
        private val MATH_PROBLEM_COUNT = intPreferencesKey("math_problem_count")
        private val MATH_GRADUAL = booleanPreferencesKey("math_gradual")
        private val SMILE_TO_DISMISS = booleanPreferencesKey("smile_to_dismiss")
        private val SMILE_FALLBACK = stringPreferencesKey("smile_fallback")
        private val IS_BRIEFING_ENABLED = booleanPreferencesKey("is_briefing_enabled")
        private val IS_TTS_ENABLED = booleanPreferencesKey("is_tts_enabled")
        private val IS_VIBRATE = booleanPreferencesKey("is_vibrate")
        private val IS_SOUND_ENABLED = booleanPreferencesKey("is_sound_enabled")
        private val IS_EVASIVE_SNOOZE = booleanPreferencesKey("is_evasive_snooze")
        private val EVASIVE_SNOOZES_BEFORE = intPreferencesKey("evasive_snoozes_before")
        private val IS_SMOOTH_FADE_OUT = booleanPreferencesKey("is_smooth_fade_out")
        private val IS_SNOOZE_ENABLED = booleanPreferencesKey("is_snooze_enabled")
        private val DEFAULT_SOUND_URI = stringPreferencesKey("default_sound_uri")
        private val AI_PERSONA = stringPreferencesKey("ai_persona")
        private val IS_SMART_WAKEUP = booleanPreferencesKey("is_smart_wakeup")
        private val WAKEUP_CHECK_DELAY = intPreferencesKey("wakeup_check_delay")
        private val WAKEUP_CHECK_TIMEOUT = intPreferencesKey("wakeup_check_timeout")
        private val BRIEFING_TIMEOUT = intPreferencesKey("briefing_timeout")
        private val VIBRATION_PATTERN = stringPreferencesKey("vibration_pattern")
        private val VIBRATION_START_GAP = intPreferencesKey("vibration_start_gap")
    }
}

package com.elroi.lemurloop.domain.alarm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickAlarmSettingsTest {

    @Test
    fun factoryDefaults_matchAlarmDefaultsFlowFallbacks_notCtor() {
        val settings = QuickAlarmSettings()

        // Sheet
        assertEquals("", settings.defaultLabel)
        assertEquals(0, settings.defaultDurationMinutes)
        assertEquals(30, settings.preset0Minutes)
        assertEquals(120, settings.preset1Minutes)
        assertEquals(480, settings.preset2Minutes)

        // Ring — literal unset `alarmDefaultsFlow` fallbacks (SettingsManager), not AlarmDefaults() ctor
        assertEquals(5, settings.snoozeDurationMinutes)
        assertFalse(settings.isGentleWake)
        assertEquals(1, settings.crescendoDurationMinutes)
        assertEquals(0, settings.mathDifficulty)
        assertEquals(3, settings.mathProblemCount) // flow ?: 3; ctor default is 1
        assertFalse(settings.mathGraduallyIncreaseDifficulty)
        assertFalse(settings.smileToDismiss)
        assertEquals("MATH", settings.smileFallbackMethod)
        assertTrue(settings.isBriefingEnabled)
        assertTrue(settings.isTtsEnabled)
        assertTrue(settings.isVibrate)
        assertTrue(settings.isSoundEnabled)
        assertFalse(settings.isEvasiveSnooze)
        assertEquals(0, settings.evasiveSnoozesBeforeMoving)
        assertTrue(settings.isSmoothFadeOut)
        assertTrue(settings.isSnoozeEnabled)
        assertNull(settings.defaultSoundUri)
        assertEquals("COACH", settings.aiPersona)
        assertFalse(settings.isSmartWakeupEnabled)
        assertEquals(3, settings.wakeupCheckDelayMinutes)
        assertEquals(60, settings.wakeupCheckTimeoutSeconds)
        assertEquals(30, settings.briefingTimeoutSeconds)
        assertEquals("BASIC", settings.vibrationPattern)
        assertEquals(30, settings.vibrationCrescendoStartGapSeconds)
    }

    @Test
    fun normalized_clampsSheetAndRingFields() {
        val normalized = QuickAlarmSettings(
            defaultLabel = "  Nap  ",
            defaultDurationMinutes = 9999,
            preset0Minutes = -1,
            preset1Minutes = 2000,
            preset2Minutes = 45,
            snoozeDurationMinutes = 99,
            crescendoDurationMinutes = 99,
            mathDifficulty = 9,
            mathProblemCount = 0,
            evasiveSnoozesBeforeMoving = -3,
            wakeupCheckDelayMinutes = 0,
            wakeupCheckTimeoutSeconds = 5,
            briefingTimeoutSeconds = 0,
            vibrationCrescendoStartGapSeconds = -1,
            aiPersona = "COMEDIAN",
            defaultSoundUri = "  ",
        ).normalized()

        assertEquals("  Nap  ", normalized.defaultLabel) // trim only at commit/create
        assertEquals(QuickAlarmDuration.MAX_TOTAL_MINUTES, normalized.defaultDurationMinutes)
        assertEquals(0, normalized.preset0Minutes)
        assertEquals(QuickAlarmDuration.MAX_TOTAL_MINUTES, normalized.preset1Minutes)
        assertEquals(45, normalized.preset2Minutes)
        assertEquals(60, normalized.snoozeDurationMinutes)
        assertEquals(20, normalized.crescendoDurationMinutes)
        assertEquals(3, normalized.mathDifficulty)
        assertEquals(1, normalized.mathProblemCount)
        assertEquals(0, normalized.evasiveSnoozesBeforeMoving)
        assertEquals(1, normalized.wakeupCheckDelayMinutes)
        assertEquals(10, normalized.wakeupCheckTimeoutSeconds)
        assertEquals(10, normalized.briefingTimeoutSeconds)
        assertEquals(0, normalized.vibrationCrescendoStartGapSeconds)
        assertEquals("COACH", normalized.aiPersona) // G2: fixed in v1
        assertNull(normalized.defaultSoundUri)
    }

    @Test
    fun presets_areThreeIndependentSlots() {
        val settings = QuickAlarmSettings(
            preset0Minutes = 15,
            preset1Minutes = 15,
            preset2Minutes = 90,
        ).normalized()
        assertEquals(listOf(15, 15, 90), settings.presetMinutes)
    }

    @Test
    fun normalized_mapsPulseAliasToRapidPulse() {
        assertEquals(
            "RAPID_PULSE",
            QuickAlarmSettings(vibrationPattern = "PULSE").normalized().vibrationPattern,
        )
        assertEquals(
            "RAPID_PULSE",
            QuickAlarmSettings(vibrationPattern = "rapid_pulse").normalized().vibrationPattern,
        )
        assertEquals(
            "BASIC",
            QuickAlarmSettings(vibrationPattern = "UNKNOWN").normalized().vibrationPattern,
        )
    }

    @Test
    fun normalized_smileWithMathFallback_bumpsZeroMathDifficulty() {
        val normalized = QuickAlarmSettings(
            smileToDismiss = true,
            smileFallbackMethod = "MATH",
            mathDifficulty = 0,
        ).normalized()

        assertTrue(normalized.smileToDismiss)
        assertEquals("MATH", normalized.smileFallbackMethod)
        assertEquals(1, normalized.mathDifficulty)
    }

    @Test
    fun normalized_smileWithNoneFallback_keepsZeroMathDifficulty() {
        val normalized = QuickAlarmSettings(
            smileToDismiss = true,
            smileFallbackMethod = "NONE",
            mathDifficulty = 0,
        ).normalized()

        assertEquals("NONE", normalized.smileFallbackMethod)
        assertEquals(0, normalized.mathDifficulty)
    }

    @Test
    fun normalized_keepsSnoozeEnabledIndependentOfDuration() {
        val disabled = QuickAlarmSettings(
            isSnoozeEnabled = false,
            snoozeDurationMinutes = 5,
        ).normalized()
        assertFalse(disabled.isSnoozeEnabled)
        assertEquals(5, disabled.snoozeDurationMinutes)

        val enabledZeroDuration = QuickAlarmSettings(
            isSnoozeEnabled = true,
            snoozeDurationMinutes = 0,
        ).normalized()
        assertTrue(enabledZeroDuration.isSnoozeEnabled)
        // Clamp keeps the field; UI uses isSnoozeEnabled (not duration==0) to disable snooze.
        assertEquals(0, enabledZeroDuration.snoozeDurationMinutes)
    }
}

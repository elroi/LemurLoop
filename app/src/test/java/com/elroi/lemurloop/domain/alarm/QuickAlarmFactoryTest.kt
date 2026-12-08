package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.model.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class QuickAlarmFactoryTest {

    private val nonDefaultSettings = QuickAlarmSettings(
        snoozeDurationMinutes = 11,
        isGentleWake = true,
        crescendoDurationMinutes = 7,
        mathDifficulty = 2,
        mathProblemCount = 4,
        mathGraduallyIncreaseDifficulty = true,
        smileToDismiss = true,
        smileFallbackMethod = "NONE",
        isBriefingEnabled = false,
        isTtsEnabled = false,
        isVibrate = false,
        isSoundEnabled = false,
        isEvasiveSnooze = true,
        evasiveSnoozesBeforeMoving = 2,
        isSmoothFadeOut = false,
        isSnoozeEnabled = false,
        defaultSoundUri = "content://sounds/quick",
        aiPersona = "COMEDIAN", // factory must still emit COACH (G2) via normalize / create
        isSmartWakeupEnabled = true,
        wakeupCheckDelayMinutes = 9,
        wakeupCheckTimeoutSeconds = 45,
        briefingTimeoutSeconds = 12,
        vibrationPattern = "PULSE",
        vibrationCrescendoStartGapSeconds = 15,
        defaultLabel = "ignored-by-factory",
        defaultDurationMinutes = 30,
        preset0Minutes = 10,
        preset1Minutes = 20,
        preset2Minutes = 40,
    ).normalized()

    @Test
    fun create_mapsEveryAlarmFieldFromQuickSettingsAndResolvedTime() {
        val time = LocalTime.of(14, 30)
        val alarm = QuickAlarmFactory.create(
            resolvedTime = time,
            label = "Quick alarm",
            settings = nonDefaultSettings,
        )

        val expected = Alarm(
            id = alarm.id,
            time = time,
            label = "Quick alarm",
            isEnabled = true,
            daysOfWeek = emptyList(),
            soundUri = "content://sounds/quick",
            aiPersona = "COACH",
            userName = null,
            snoozeDurationMinutes = 11,
            isGentleWake = true,
            crescendoDurationMinutes = 7,
            mathDifficulty = 2,
            mathProblemCount = 4,
            mathGraduallyIncreaseDifficulty = true,
            smileToDismiss = true,
            smileFallbackMethod = "NONE",
            isBriefingEnabled = false,
            isTtsEnabled = false,
            isVibrate = false,
            isSoundEnabled = false,
            isEvasiveSnooze = true,
            evasiveSnoozesBeforeMoving = 2,
            isSmoothFadeOut = false,
            isSnoozeEnabled = false,
            isSmartWakeupEnabled = true,
            wakeupCheckDelayMinutes = 9,
            wakeupCheckTimeoutSeconds = 45,
            briefingTimeoutSeconds = 12,
            vibrationPattern = "RAPID_PULSE",
            vibrationCrescendoStartGapSeconds = 15,
            // buddy / voice challenge stay constructor defaults
        )

        assertEquals(expected, alarm)
        assertNull(alarm.buddyPhoneNumber)
        assertNull(alarm.buddyName)
        assertNull(alarm.buddyMessage)
        assertFalse(alarm.notifyBuddyOnSet)
        assertFalse(alarm.notifyBuddyOnChangeOrDismiss)
        assertNull(alarm.buddyLifecycleSetMessage)
        assertNull(alarm.buddyLifecycleScheduleChangedMessage)
        assertNull(alarm.buddyLifecycleDismissedMessage)
        assertEquals(5, alarm.buddyAlertDelayMinutes)
        assertFalse(alarm.isVoiceChallengeEnabled)
    }

    @Test
    fun create_alwaysNullUserName_evenIfLabelPresent() {
        val alarm = QuickAlarmFactory.create(
            resolvedTime = LocalTime.of(9, 0),
            label = "Quick alarm",
            settings = nonDefaultSettings,
        )
        assertNull(alarm.userName)
        assertTrue(alarm.label!!.isNotBlank())
    }
}

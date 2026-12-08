package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.manager.AlarmDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class QuickAlarmFactoryTest {

    private val nonDefaultDefaults = AlarmDefaults(
        snoozeDurationMinutes = 11,
        isGentleWake = true,
        crescendoDurationMinutes = 7,
        mathDifficulty = 2,
        mathProblemCount = 4,
        mathGraduallyIncreaseDifficulty = true,
        smileToDismiss = true,
        smileFallbackMethod = "NONE",
        isBriefingEnabled = false,
        briefingIncludeWeather = false,
        briefingIncludeCalendar = false,
        briefingIncludeFact = false,
        briefingUserName = "Ada",
        isTtsEnabled = false,
        isVibrate = false,
        isSoundEnabled = false,
        isEvasiveSnooze = true,
        evasiveSnoozesBeforeMoving = 2,
        isSmoothFadeOut = false,
        isSnoozeEnabled = false,
        weekendDays = setOf(5, 6),
        defaultSoundUri = "content://sounds/quick",
        aiPersona = "COMEDIAN",
        aiPersonaSurprise = true,
        promptCoach = "custom-coach",
        promptComedian = "custom-comedian",
        promptZen = "custom-zen",
        promptHypeman = "custom-hypeman",
        isSmartWakeupEnabled = true,
        wakeupCheckDelayMinutes = 9,
        wakeupCheckTimeoutSeconds = 45,
        briefingTimeoutSeconds = 12,
        vibrationPattern = "PULSE",
        vibrationCrescendoStartGapSeconds = 15,
    )

    @Test
    fun create_mapsEveryAlarmFieldFromDefaultsAndResolvedTime() {
        val time = LocalTime.of(14, 30)
        val alarm = QuickAlarmFactory.create(
            resolvedTime = time,
            label = "Quick alarm",
            defaults = nonDefaultDefaults,
        )

        assertEquals(time, alarm.time)
        assertEquals(emptyList<Int>(), alarm.daysOfWeek)
        assertTrue(alarm.isEnabled)
        assertEquals("Quick alarm", alarm.label)
        assertEquals("content://sounds/quick", alarm.soundUri)
        assertEquals("COMEDIAN", alarm.aiPersona)
        assertEquals("Ada", alarm.userName)

        assertEquals(11, alarm.snoozeDurationMinutes)
        assertTrue(alarm.isGentleWake)
        assertEquals(7, alarm.crescendoDurationMinutes)
        assertEquals(2, alarm.mathDifficulty)
        assertEquals(4, alarm.mathProblemCount)
        assertTrue(alarm.mathGraduallyIncreaseDifficulty)
        assertTrue(alarm.smileToDismiss)
        assertEquals("NONE", alarm.smileFallbackMethod)
        assertFalse(alarm.isBriefingEnabled)
        assertFalse(alarm.isTtsEnabled)
        assertFalse(alarm.isVibrate)
        assertFalse(alarm.isSoundEnabled)
        assertTrue(alarm.isEvasiveSnooze)
        assertEquals(2, alarm.evasiveSnoozesBeforeMoving)
        assertFalse(alarm.isSmoothFadeOut)
        assertFalse(alarm.isSnoozeEnabled)
        assertTrue(alarm.isSmartWakeupEnabled)
        assertEquals(9, alarm.wakeupCheckDelayMinutes)
        assertEquals(45, alarm.wakeupCheckTimeoutSeconds)
        assertEquals(12, alarm.briefingTimeoutSeconds)
        assertEquals("PULSE", alarm.vibrationPattern)
        assertEquals(15, alarm.vibrationCrescendoStartGapSeconds)

        // Buddy / voice challenge stay constructor defaults (off / null)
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
    fun create_blankBriefingUserName_mapsToNullUserName() {
        val alarm = QuickAlarmFactory.create(
            resolvedTime = LocalTime.of(9, 0),
            label = "Quick alarm",
            defaults = nonDefaultDefaults.copy(briefingUserName = "   "),
        )
        assertNull(alarm.userName)
    }
}

package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.model.Alarm
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlarmEditorSaveTest {

    @Test
    fun build_existingDisabledAlarm_keepsEveryEditedFieldAndLeavesItOff() {
        val existing = Alarm(
            id = "alarm-7",
            time = LocalTime.of(1, 2),
            label = "Old",
            isEnabled = false,
            aiPersona = "COACH",
            vibrationPattern = "BASIC",
            isSnoozeEnabled = true,
        )
        val saved = AlarmEditorSave.build(existing, fullDraft())

        assertEquals(expected(id = "alarm-7", isEnabled = false), saved)
    }

    @Test
    fun build_newAlarm_isEnabledAndStoresABlankLabelAsNull() {
        val saved = AlarmEditorSave.build(null, fullDraft().copy(label = "   "))

        assertTrue(saved.isEnabled)
        assertNull(saved.label)
        assertEquals("ZEN", saved.aiPersona)
        assertEquals("HEARTBEAT", saved.vibrationPattern)
        assertFalse(saved.id.isBlank())
    }

    @Test
    fun build_smileWithNoFallback_storesMathDifficultyZero() {
        val saved = AlarmEditorSave.build(
            null,
            fullDraft().copy(smileToDismiss = true, smileFallbackMethod = "NONE", mathDifficulty = 3),
        )

        assertEquals(0, saved.mathDifficulty)
        assertEquals("NONE", saved.smileFallbackMethod)
        assertTrue(saved.smileToDismiss)
    }

    private fun expected(id: String, isEnabled: Boolean) = Alarm(
        id = id,
        time = LocalTime.of(8, 15),
        label = "School",
        isEnabled = isEnabled,
        daysOfWeek = listOf(1, 3),
        isVibrate = false,
        soundUri = "content://ringtone/1",
        isGentleWake = true,
        crescendoDurationMinutes = 4,
        mathDifficulty = 2,
        mathProblemCount = 6,
        mathGraduallyIncreaseDifficulty = true,
        snoozeDurationMinutes = 9,
        isSnoozeEnabled = false,
        buddyPhoneNumber = "+15551212",
        buddyAlertDelayMinutes = 11,
        buddyName = "Sam",
        userName = "Elroi",
        buddyMessage = "Up",
        notifyBuddyOnSet = true,
        notifyBuddyOnChangeOrDismiss = true,
        buddyLifecycleSetMessage = "set",
        buddyLifecycleScheduleChangedMessage = "changed",
        buddyLifecycleDismissedMessage = "dismissed",
        smileToDismiss = true,
        smileFallbackMethod = "MATH",
        isBriefingEnabled = false,
        isTtsEnabled = false,
        isEvasiveSnooze = true,
        evasiveSnoozesBeforeMoving = 2,
        isSmoothFadeOut = false,
        isSoundEnabled = false,
        isSmartWakeupEnabled = true,
        isVoiceChallengeEnabled = true,
        wakeupCheckDelayMinutes = 7,
        wakeupCheckTimeoutSeconds = 40,
        briefingTimeoutSeconds = 25,
        vibrationPattern = "HEARTBEAT",
        vibrationCrescendoStartGapSeconds = 12,
        aiPersona = "ZEN",
    )

    private fun fullDraft() = AlarmEditorDraft(
        time = LocalTime.of(8, 15),
        label = "School",
        isGentleWake = true,
        crescendoDurationMinutes = 4,
        buddyEnabled = true,
        buddyPhone = "+15551212",
        buddyName = "Sam",
        buddyUserName = "Elroi",
        buddyMessage = "Up",
        buddyLifecycleSetMessage = "set",
        buddyLifecycleScheduleChangedMessage = "changed",
        buddyLifecycleDismissedMessage = "dismissed",
        buddyAlertDelayMinutes = 11,
        notifyBuddyOnSet = true,
        notifyBuddyOnChangeOrDismiss = true,
        daysOfWeek = listOf(1, 3),
        mathDifficulty = 2,
        mathProblemCount = 6,
        mathGraduallyIncreaseDifficulty = true,
        smileToDismiss = true,
        smileFallbackMethod = "MATH",
        snoozeDurationMinutes = 9,
        isSnoozeEnabled = false,
        isTtsEnabled = false,
        isBriefingEnabled = false,
        aiPersona = "ZEN",
        isEvasiveSnooze = true,
        evasiveSnoozesBeforeMoving = 2,
        isSmoothFadeOut = false,
        isVibrate = false,
        isSoundEnabled = false,
        soundUri = "content://ringtone/1",
        isSmartWakeupEnabled = true,
        isVoiceChallengeEnabled = true,
        wakeupCheckDelayMinutes = 7,
        wakeupCheckTimeoutSeconds = 40,
        briefingTimeoutSeconds = 25,
        vibrationPattern = "HEARTBEAT",
        vibrationCrescendoStartGapSeconds = 12,
    )
}

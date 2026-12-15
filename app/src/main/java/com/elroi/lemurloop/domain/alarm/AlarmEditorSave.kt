package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.model.Alarm
import java.time.LocalTime

/**
 * One save for the alarm editor. The check button and the bottom Save button
 * used to write different subsets of the row. This is their union.
 */
data class AlarmEditorDraft(
    val time: LocalTime,
    val label: String,
    val isGentleWake: Boolean,
    val crescendoDurationMinutes: Int,
    val buddyEnabled: Boolean,
    val buddyPhone: String,
    val buddyName: String,
    val buddyUserName: String,
    val buddyMessage: String,
    val buddyLifecycleSetMessage: String,
    val buddyLifecycleScheduleChangedMessage: String,
    val buddyLifecycleDismissedMessage: String,
    val buddyAlertDelayMinutes: Int,
    val notifyBuddyOnSet: Boolean,
    val notifyBuddyOnChangeOrDismiss: Boolean,
    val daysOfWeek: List<Int>,
    val mathDifficulty: Int,
    val mathProblemCount: Int,
    val mathGraduallyIncreaseDifficulty: Boolean,
    val smileToDismiss: Boolean,
    val smileFallbackMethod: String,
    val snoozeDurationMinutes: Int,
    val isSnoozeEnabled: Boolean,
    val isTtsEnabled: Boolean,
    val isBriefingEnabled: Boolean,
    val aiPersona: String?,
    val isEvasiveSnooze: Boolean,
    val evasiveSnoozesBeforeMoving: Int,
    val isSmoothFadeOut: Boolean,
    val isVibrate: Boolean,
    val isSoundEnabled: Boolean,
    val soundUri: String?,
    val isSmartWakeupEnabled: Boolean,
    val isVoiceChallengeEnabled: Boolean,
    val wakeupCheckDelayMinutes: Int,
    val wakeupCheckTimeoutSeconds: Int,
    val briefingTimeoutSeconds: Int,
    val vibrationPattern: String,
    val vibrationCrescendoStartGapSeconds: Int,
)

object AlarmEditorSave {
    fun build(existing: Alarm?, draft: AlarmEditorDraft): Alarm {
        val base = existing ?: Alarm(time = draft.time)
        val buddyOn = draft.buddyEnabled
        return base.copy(
            time = draft.time,
            label = draft.label.takeIf { it.isNotBlank() },
            isEnabled = existing?.isEnabled ?: true,
            daysOfWeek = draft.daysOfWeek,
            isVibrate = draft.isVibrate,
            soundUri = draft.soundUri,
            isGentleWake = draft.isGentleWake,
            crescendoDurationMinutes = draft.crescendoDurationMinutes,
            mathDifficulty = if (draft.smileToDismiss && draft.smileFallbackMethod == "NONE") {
                0
            } else {
                draft.mathDifficulty
            },
            mathProblemCount = draft.mathProblemCount,
            mathGraduallyIncreaseDifficulty = draft.mathGraduallyIncreaseDifficulty,
            snoozeDurationMinutes = draft.snoozeDurationMinutes,
            buddyPhoneNumber = draft.buddyPhone.takeIf { buddyOn && it.isNotBlank() },
            buddyAlertDelayMinutes = draft.buddyAlertDelayMinutes,
            buddyName = if (buddyOn) draft.buddyName.ifBlank { null } else null,
            userName = draft.buddyUserName.ifBlank { null },
            buddyMessage = if (buddyOn) draft.buddyMessage.ifBlank { null } else null,
            notifyBuddyOnSet = buddyOn && draft.notifyBuddyOnSet,
            notifyBuddyOnChangeOrDismiss = buddyOn && draft.notifyBuddyOnChangeOrDismiss,
            buddyLifecycleSetMessage = if (buddyOn) draft.buddyLifecycleSetMessage.ifBlank { null } else null,
            buddyLifecycleScheduleChangedMessage = if (buddyOn) {
                draft.buddyLifecycleScheduleChangedMessage.ifBlank { null }
            } else {
                null
            },
            buddyLifecycleDismissedMessage = if (buddyOn) {
                draft.buddyLifecycleDismissedMessage.ifBlank { null }
            } else {
                null
            },
            smileToDismiss = draft.smileToDismiss,
            smileFallbackMethod = draft.smileFallbackMethod,
            isBriefingEnabled = draft.isBriefingEnabled,
            isTtsEnabled = draft.isTtsEnabled,
            isEvasiveSnooze = draft.isEvasiveSnooze,
            evasiveSnoozesBeforeMoving = draft.evasiveSnoozesBeforeMoving,
            isSmoothFadeOut = draft.isSmoothFadeOut,
            isSoundEnabled = draft.isSoundEnabled,
            isSnoozeEnabled = draft.isSnoozeEnabled,
            isSmartWakeupEnabled = draft.isSmartWakeupEnabled,
            isVoiceChallengeEnabled = draft.isVoiceChallengeEnabled,
            wakeupCheckDelayMinutes = draft.wakeupCheckDelayMinutes,
            wakeupCheckTimeoutSeconds = draft.wakeupCheckTimeoutSeconds,
            briefingTimeoutSeconds = draft.briefingTimeoutSeconds,
            vibrationPattern = draft.vibrationPattern,
            vibrationCrescendoStartGapSeconds = draft.vibrationCrescendoStartGapSeconds,
            aiPersona = draft.aiPersona,
        )
    }
}

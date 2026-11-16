package com.elroi.lemurloop.domain.model

import java.time.LocalTime
import java.util.UUID

data class Alarm(
    val id: String = UUID.randomUUID().toString(),
    val time: LocalTime,
    val label: String? = null,
    val isEnabled: Boolean = true,
    val daysOfWeek: List<Int> = emptyList(), // 1 = Monday, 7 = Sunday
    val isVibrate: Boolean = true,
    val soundUri: String? = null,
    val isGentleWake: Boolean = false,
    val crescendoDurationMinutes: Int = 1, // 0 = instant full volume, 1-20 min fade-in
    val mathDifficulty: Int = 0, // 0 = None, 1 = Easy, 2 = Medium, 3 = Hard
    val mathProblemCount: Int = 1, // 1-10 max problems
    val mathGraduallyIncreaseDifficulty: Boolean = false,
    val snoozeDurationMinutes: Int = 5,
    val buddyPhoneNumber: String? = null,
    val buddyAlertDelayMinutes: Int = 5,
    val buddyName: String? = null,
    val userName: String? = null,
    val buddyMessage: String? = null,
    /** Opt-in: SMS buddy when alarm is saved (new alarm heads-up). */
    val notifyBuddyOnSet: Boolean = false,
    /** Opt-in: SMS buddy on material schedule edits and when user dismisses a firing alarm. */
    val notifyBuddyOnChangeOrDismiss: Boolean = false,
    /** Optional full text for heads-up SMS when a new alarm is saved; placeholders {name},{label},{time},{repeat}. */
    val buddyLifecycleSetMessage: String? = null,
    /** Optional SMS when the schedule changes materially; placeholders {name},{label},{time},{repeat}. */
    val buddyLifecycleScheduleChangedMessage: String? = null,
    /** Optional SMS when a ringing alarm is dismissed; placeholders {name},{label},{time},{repeat}. */
    val buddyLifecycleDismissedMessage: String? = null,
    val smileToDismiss: Boolean = false,
    val smileFallbackMethod: String = "MATH", // "NONE" or "MATH"
    val isBriefingEnabled: Boolean = true,
    val isTtsEnabled: Boolean = true,
    val isEvasiveSnooze: Boolean = false,
    val evasiveSnoozesBeforeMoving: Int = 0,
    val isSmoothFadeOut: Boolean = true,
    val isSoundEnabled: Boolean = true,
    val isSnoozeEnabled: Boolean = true,
    val isSmartWakeupEnabled: Boolean = false,
    /** Opt-in ("Answer out loud"): speak the Smart Wakeup math check and accept a spoken answer. */
    val isVoiceChallengeEnabled: Boolean = false,
    val wakeupCheckDelayMinutes: Int = 3,
    val wakeupCheckTimeoutSeconds: Int = 60,
    val briefingTimeoutSeconds: Int = 30,
    val vibrationPattern: String = "BASIC", // BASIC, PULSE, HEARTBEAT, STACCATO
    val vibrationCrescendoStartGapSeconds: Int = 30,
    /** Per-alarm override of the global AI persona (COACH/COMEDIAN/ZEN/HYPEMAN/SURPRISE). Null = use the global default. */
    val aiPersona: String? = null
)

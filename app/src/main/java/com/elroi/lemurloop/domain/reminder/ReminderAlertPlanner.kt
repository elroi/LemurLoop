package com.elroi.lemurloop.domain.reminder

/**
 * How a fired reminder is shown. Pure: callers supply device state.
 * Medium/High never use SYSTEM_ALERT_WINDOW.
 */
enum class ReminderSurface {
    NONE,
    LOW_SHADE,
    MEDIUM_BANNER,
    HIGH_FULLSCREEN
}

enum class ReminderLaunch {
    NONE,
    /** Low shade on the channel-default notification. */
    SHADE,
    /** Locked or idle, and full-screen intent is allowed. */
    FULL_SCREEN_INTENT,
    /** Unlocked, or full-screen intent denied. Heads-up plus tap. */
    HEADS_UP_TAP,
    /**
     * An alarm or timer ring is already active. Shade only, no audio,
     * no full-screen intent, no ring service.
     */
    NOTIFICATION_ONLY
}

data class ReminderDeviceState(
    val notificationsEnabled: Boolean,
    /** Screen on and keyguard unlocked (device in use). */
    val inUse: Boolean,
    val fullScreenIntentAllowed: Boolean,
    val competingRingActive: Boolean
)

data class ReminderAlertPlan(
    val surface: ReminderSurface,
    val launch: ReminderLaunch,
    val activityClassName: String?,
    val startRingService: Boolean,
    val playSound: Boolean,
    val soundUri: String?,
    val vibrate: Boolean,
    val looping: Boolean,
    val maxPlaybackMillis: Long
)

data class ReminderCapabilityWarnings(
    val notificationsDenied: Boolean,
    val fullScreenIntentDenied: Boolean
)

object ReminderPlayback {
    /** Cap so a long custom URI cannot become an alarm-length ring. */
    const val MAX_ONE_SHOT_MILLIS = 5_000L
}

object ReminderAlertPlanner {
    fun plan(reminder: Reminder, state: ReminderDeviceState): ReminderAlertPlan {
        if (!state.notificationsEnabled) {
            return silent(ReminderSurface.NONE, ReminderLaunch.NONE, activityClassName = null)
        }
        val surface = surfaceFor(reminder.priority)
        if (state.competingRingActive) {
            return silent(
                surface = surface,
                launch = ReminderLaunch.NOTIFICATION_ONLY,
                activityClassName = activityFor(surface)
            )
        }
        if (reminder.priority == ReminderPriority.LOW) {
            return silent(ReminderSurface.LOW_SHADE, ReminderLaunch.SHADE, activityClassName = null)
        }
        val playSound = reminder.isSoundEnabled
        val soundUri = if (playSound) {
            reminder.soundUri?.trim()?.takeIf { it.isNotEmpty() }
        } else {
            null
        }
        val vibrate = reminder.isVibrate
        val launch = if (!state.inUse && state.fullScreenIntentAllowed) {
            ReminderLaunch.FULL_SCREEN_INTENT
        } else {
            ReminderLaunch.HEADS_UP_TAP
        }
        return ReminderAlertPlan(
            surface = surface,
            launch = launch,
            activityClassName = activityFor(surface),
            startRingService = playSound || vibrate,
            playSound = playSound,
            soundUri = soundUri,
            vibrate = vibrate,
            looping = false,
            maxPlaybackMillis = ReminderPlayback.MAX_ONE_SHOT_MILLIS
        )
    }

    /**
     * Notification left after the one-shot cue. Stays a heads-up.
     * [ReminderLaunch.NOTIFICATION_ONLY] is the competing alarm/timer path and never starts this cue.
     * A full-screen intent is not repeated: posting it again would relaunch the activity.
     */
    fun lingerAfterCue(plan: ReminderAlertPlan): ReminderAlertPlan {
        val launch = when (plan.launch) {
            ReminderLaunch.HEADS_UP_TAP,
            ReminderLaunch.FULL_SCREEN_INTENT -> ReminderLaunch.HEADS_UP_TAP
            else -> plan.launch
        }
        return plan.copy(
            launch = launch,
            startRingService = false,
            playSound = false,
            soundUri = null,
            vibrate = false,
            looping = false
        )
    }

    /**
     * A system heads-up does not peek while this app's UI is already in front.
     * Open the Medium banner then. Do not cover another app, and do not open High from here.
     */
    fun openBannerWhileUiInFront(plan: ReminderAlertPlan, uiInForeground: Boolean): Boolean {
        return uiInForeground &&
            plan.launch == ReminderLaunch.HEADS_UP_TAP &&
            plan.surface == ReminderSurface.MEDIUM_BANNER &&
            !plan.activityClassName.isNullOrBlank()
    }

    private fun surfaceFor(priority: ReminderPriority): ReminderSurface {
        return when (priority) {
            ReminderPriority.LOW -> ReminderSurface.LOW_SHADE
            ReminderPriority.MEDIUM -> ReminderSurface.MEDIUM_BANNER
            ReminderPriority.HIGH -> ReminderSurface.HIGH_FULLSCREEN
        }
    }

    private fun activityFor(surface: ReminderSurface): String? {
        return when (surface) {
            ReminderSurface.MEDIUM_BANNER -> ReminderIntents.BANNER_COMPONENT
            ReminderSurface.HIGH_FULLSCREEN -> ReminderIntents.FULLSCREEN_COMPONENT
            ReminderSurface.LOW_SHADE, ReminderSurface.NONE -> null
        }
    }

    private fun silent(
        surface: ReminderSurface,
        launch: ReminderLaunch,
        activityClassName: String?
    ) = ReminderAlertPlan(
        surface = surface,
        launch = launch,
        activityClassName = activityClassName,
        startRingService = false,
        playSound = false,
        soundUri = null,
        vibrate = false,
        looping = false,
        maxPlaybackMillis = ReminderPlayback.MAX_ONE_SHOT_MILLIS
    )
}

/**
 * Editor/list warnings (shown in PR4). Low does not use full-screen intent.
 */
fun reminderCapabilityWarnings(
    notificationsEnabled: Boolean,
    fullScreenIntentAllowed: Boolean,
    priority: ReminderPriority
): ReminderCapabilityWarnings {
    val fullScreenMatters = priority == ReminderPriority.MEDIUM || priority == ReminderPriority.HIGH
    return ReminderCapabilityWarnings(
        notificationsDenied = !notificationsEnabled,
        fullScreenIntentDenied = fullScreenMatters && !fullScreenIntentAllowed
    )
}

/**
 * One-shot playback owner. Stop is idempotent. A new start replaces the previous cue.
 */
class ReminderRingController(
    private val play: () -> Unit,
    private val stopPlayback: () -> Unit
) {
    var activeReminderId: Long? = null
        private set

    fun start(reminderId: Long, plan: ReminderAlertPlan) {
        if (!plan.startRingService) return
        check(!plan.looping) { "Reminder ring must not loop" }
        if (activeReminderId != null) {
            stopPlayback()
        }
        activeReminderId = reminderId
        play()
    }

    fun onDismiss() = stop()

    fun onSwipe() = stop()

    fun onActivityFinish() = stop()

    fun onPlaybackComplete() = stop()

    private fun stop() {
        if (activeReminderId == null) return
        stopPlayback()
        activeReminderId = null
    }
}

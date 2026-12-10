package com.elroi.lemurloop.domain.reminder

data class ReminderIntentSpec(
    val dataUri: String,
    val action: String,
    val requestCode: Int,
    val componentClassName: String,
    val reminderId: Long
)

object ReminderIntents {
    const val FIRE_ACTION = "com.elroi.lemurloop.action.REMINDER_FIRED"
    const val SHOW_ACTION = "com.elroi.lemurloop.action.OPEN_REMINDER"
    const val DISMISS_ACTION = "com.elroi.lemurloop.action.DISMISS_REMINDER"
    const val EXTRA_REMINDER_ID = "com.elroi.lemurloop.extra.REMINDER_ID"
    const val EXTRA_SCHEDULED_FIRE_EPOCH_MILLIS =
        "com.elroi.lemurloop.extra.REMINDER_SCHEDULED_FIRE_EPOCH_MILLIS"
    const val EXTRA_OPEN_REMINDERS = "com.elroi.lemurloop.extra.OPEN_REMINDERS"
    const val FIRE_COMPONENT = "com.elroi.lemurloop.receiver.ReminderReceiver"
    const val SHOW_COMPONENT = "com.elroi.lemurloop.MainActivity"
    const val BANNER_COMPONENT = "com.elroi.lemurloop.ui.activity.ReminderAlertActivity"
    const val FULLSCREEN_COMPONENT = "com.elroi.lemurloop.ui.activity.ReminderFullscreenActivity"
    const val REQUEST_CODE = 0
    private const val DATA_PREFIX = "lemurloop://reminder/"

    fun dataUri(reminderId: Long): String = "$DATA_PREFIX$reminderId"

    fun fire(reminderId: Long): ReminderIntentSpec = spec(
        reminderId = reminderId,
        action = FIRE_ACTION,
        componentClassName = FIRE_COMPONENT
    )

    fun show(reminderId: Long): ReminderIntentSpec = spec(
        reminderId = reminderId,
        action = SHOW_ACTION,
        componentClassName = SHOW_COMPONENT
    )

    fun dismiss(reminderId: Long): ReminderIntentSpec = spec(
        reminderId = reminderId,
        action = DISMISS_ACTION,
        componentClassName = FIRE_COMPONENT
    )

    fun cancel(reminderId: Long): ReminderIntentSpec = fire(reminderId)

    fun wantsReminders(action: String?, openRemindersExtra: Boolean): Boolean {
        return action == SHOW_ACTION || openRemindersExtra
    }

    fun reminderId(uri: String?): Long? {
        if (uri == null || !uri.startsWith(DATA_PREFIX)) return null
        return uri.removePrefix(DATA_PREFIX).toLongOrNull()
    }

    /** Extra when it is present, otherwise the `lemurloop://reminder/{id}` data URI. */
    fun reminderIdOf(extraId: Long, dataUri: String?): Long? {
        if (extraId >= 0L) return extraId
        return reminderId(dataUri)
    }

    private fun spec(
        reminderId: Long,
        action: String,
        componentClassName: String
    ) = ReminderIntentSpec(
        dataUri = dataUri(reminderId),
        action = action,
        requestCode = REQUEST_CODE,
        componentClassName = componentClassName,
        reminderId = reminderId
    )
}

enum class ReminderScheduleMode {
    SetExactAndAllowWhileIdle,
    SetAndAllowWhileIdle
}

/**
 * Prefer exact-while-idle; never [android.app.AlarmManager.setAlarmClock].
 */
fun reminderScheduleMode(canScheduleExactAlarms: Boolean): ReminderScheduleMode {
    return if (canScheduleExactAlarms) {
        ReminderScheduleMode.SetExactAndAllowWhileIdle
    } else {
        ReminderScheduleMode.SetAndAllowWhileIdle
    }
}

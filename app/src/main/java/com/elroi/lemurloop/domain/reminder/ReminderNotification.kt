package com.elroi.lemurloop.domain.reminder

/**
 * Reminder notification constants. Ids must stay outside
 * {2, 111, 220, 221, 222, 223}. Shade/missed posts use [shadeTag] / [missedTag]
 * so multiple reminders can coexist with a shared numeric id.
 */
object ReminderNotification {
    const val SHADE_ID = 224
    const val RING_ID = 225
    const val MISSED_ID = 226

    const val LOW_CHANNEL_ID = "reminder_low"
    const val ALERT_CHANNEL_ID = "reminder_alert"
    const val ALERT_QUIET_CHANNEL_ID = "reminder_alert_quiet"
    const val MISSED_CHANNEL_ID = "reminder_missed"

    fun shadeTag(reminderId: Long): String = "reminder_shade_$reminderId"
    fun missedTag(reminderId: Long): String = "reminder_missed_$reminderId"
    fun alertTag(reminderId: Long): String = "reminder_alert_$reminderId"
}

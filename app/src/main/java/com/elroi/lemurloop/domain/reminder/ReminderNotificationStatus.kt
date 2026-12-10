package com.elroi.lemurloop.domain.reminder

/** Whether the app may post notifications. The editor and list show a warning when this is false. */
fun interface ReminderNotificationStatus {
    fun notificationsEnabled(): Boolean
}

package com.elroi.lemurloop.data.reminder

import android.app.NotificationManager
import android.content.Context
import com.elroi.lemurloop.domain.reminder.ReminderNotificationStatus

class AndroidReminderNotificationStatus(
    private val context: Context,
) : ReminderNotificationStatus {
    override fun notificationsEnabled(): Boolean {
        return context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    }
}

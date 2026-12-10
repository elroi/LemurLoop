package com.elroi.lemurloop.data.reminder

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import com.elroi.lemurloop.domain.alarm.AlarmRingSession
import com.elroi.lemurloop.domain.reminder.ReminderDeviceState
import com.elroi.lemurloop.domain.timer.TimerRingSession

class AndroidReminderDeviceState(
    private val context: Context
) {
    fun current(): ReminderDeviceState {
        val notifications = context.getSystemService(NotificationManager::class.java)
        val power = context.getSystemService(PowerManager::class.java)
        val keyguard = context.getSystemService(KeyguardManager::class.java)
        val fullScreenAllowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            notifications.canUseFullScreenIntent()
        } else {
            true
        }
        val inUse = power.isInteractive && !keyguard.isKeyguardLocked
        return ReminderDeviceState(
            notificationsEnabled = notifications.areNotificationsEnabled(),
            inUse = inUse,
            fullScreenIntentAllowed = fullScreenAllowed,
            competingRingActive = AlarmRingSession.isRunning() || TimerRingSession.isRunning()
        )
    }
}

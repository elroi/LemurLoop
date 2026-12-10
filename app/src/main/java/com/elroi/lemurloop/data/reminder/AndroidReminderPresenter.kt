package com.elroi.lemurloop.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderAlertPlan
import com.elroi.lemurloop.domain.reminder.ReminderIntents
import com.elroi.lemurloop.domain.reminder.ReminderNotification
import com.elroi.lemurloop.domain.reminder.ReminderPresenter

class AndroidReminderPresenter(
    private val context: Context
) : ReminderPresenter {

    private val manager = context.getSystemService(NotificationManager::class.java)

    override fun presentLow(reminder: Reminder) {
        ensureLowChannel()
        val title = reminder.title.ifBlank {
            context.getString(R.string.reminder_notification_default_title)
        }
        val notification = NotificationCompat.Builder(context, ReminderNotification.LOW_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(context.getString(R.string.reminder_notification_tap_body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(showPendingIntent(reminder.id))
            .addAction(
                0,
                context.getString(R.string.reminder_notification_dismiss),
                dismissPendingIntent(reminder.id)
            )
            .build()
        manager.notify(
            ReminderNotification.shadeTag(reminder.id),
            ReminderNotification.SHADE_ID,
            notification
        )
    }

    override fun presentAlert(reminder: Reminder, plan: ReminderAlertPlan) {
        val title = reminder.title.ifBlank {
            context.getString(R.string.reminder_notification_default_title)
        }
        ReminderAlertNotifications.post(context, reminder.id, title, plan)
    }

    override fun presentQuietMissed(reminder: Reminder) {
        ensureMissedChannel()
        val title = reminder.title.ifBlank {
            context.getString(R.string.reminder_notification_default_title)
        }
        val notification = NotificationCompat.Builder(context, ReminderNotification.MISSED_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.reminder_missed_title))
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(showPendingIntent(reminder.id))
            .build()
        manager.notify(
            ReminderNotification.missedTag(reminder.id),
            ReminderNotification.MISSED_ID,
            notification
        )
    }

    override fun cancelShade(reminderId: Long) {
        manager.cancel(ReminderNotification.shadeTag(reminderId), ReminderNotification.SHADE_ID)
    }

    override fun cancelMissed(reminderId: Long) {
        manager.cancel(ReminderNotification.missedTag(reminderId), ReminderNotification.MISSED_ID)
    }

    override fun cancelAlert(reminderId: Long) {
        ReminderAlertNotifications.cancel(context, reminderId)
    }

    private fun ensureLowChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val existing = manager.getNotificationChannel(ReminderNotification.LOW_CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            ReminderNotification.LOW_CHANNEL_ID,
            context.getString(R.string.reminder_low_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        // Channel-default sound/vibration only; ignore per-reminder soundUri for Low.
        manager.createNotificationChannel(channel)
    }

    private fun ensureMissedChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val existing = manager.getNotificationChannel(ReminderNotification.MISSED_CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            ReminderNotification.MISSED_CHANNEL_ID,
            context.getString(R.string.reminder_missed_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        channel.setSound(null, null)
        channel.enableVibration(false)
        manager.createNotificationChannel(channel)
    }

    private fun showPendingIntent(reminderId: Long): PendingIntent {
        val spec = ReminderIntents.show(reminderId)
        val intent = Intent(spec.action).apply {
            setClassName(context, spec.componentClassName)
            data = Uri.parse(spec.dataUri)
            putExtra(ReminderIntents.EXTRA_REMINDER_ID, reminderId)
            putExtra(ReminderIntents.EXTRA_OPEN_REMINDERS, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        return PendingIntent.getActivity(
            context,
            spec.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun dismissPendingIntent(reminderId: Long): PendingIntent {
        val spec = ReminderIntents.dismiss(reminderId)
        val intent = Intent(spec.action).apply {
            setClassName(context, spec.componentClassName)
            data = Uri.parse(spec.dataUri)
            putExtra(ReminderIntents.EXTRA_REMINDER_ID, reminderId)
        }
        return PendingIntent.getBroadcast(
            context,
            spec.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

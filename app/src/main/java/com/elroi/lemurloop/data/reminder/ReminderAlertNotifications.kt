package com.elroi.lemurloop.data.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.reminder.ReminderAlertPlan
import com.elroi.lemurloop.domain.reminder.ReminderIntents
import com.elroi.lemurloop.domain.reminder.ReminderLaunch
import com.elroi.lemurloop.domain.reminder.ReminderNotification

/**
 * Medium/High notification. Channel sound and vibration stay off so
 * [com.elroi.lemurloop.service.ReminderRingService] can stop the one-shot cue.
 */
object ReminderAlertNotifications {

    fun post(context: Context, reminderId: Long, title: String, plan: ReminderAlertPlan) {
        val manager = context.getSystemService(NotificationManager::class.java)
        ensureChannels(context, manager)
        manager.notify(
            ReminderNotification.alertTag(reminderId),
            ReminderNotification.RING_ID,
            build(context, reminderId, title, plan)
        )
    }

    fun cancel(context: Context, reminderId: Long) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.cancel(ReminderNotification.alertTag(reminderId), ReminderNotification.RING_ID)
        manager.cancel(ReminderNotification.RING_ID)
    }

    fun build(context: Context, reminderId: Long, title: String, plan: ReminderAlertPlan): Notification {
        val manager = context.getSystemService(NotificationManager::class.java)
        ensureChannels(context, manager)
        val quiet = plan.launch == ReminderLaunch.NOTIFICATION_ONLY
        val channel = if (quiet) {
            ReminderNotification.ALERT_QUIET_CHANNEL_ID
        } else {
            ReminderNotification.ALERT_CHANNEL_ID
        }
        val content = contentIntent(context, reminderId, plan)
        val dismiss = dismissIntent(context, reminderId)
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title.ifBlank { context.getString(R.string.reminder_notification_default_title) })
            .setContentText(context.getString(R.string.reminder_notification_tap_body))
            .setContentIntent(content)
            .setDeleteIntent(dismiss)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .addAction(0, context.getString(R.string.reminder_notification_dismiss), dismiss)
        if (quiet) {
            builder
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setSilent(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
        } else {
            builder
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            if (plan.launch == ReminderLaunch.FULL_SCREEN_INTENT) {
                builder.setFullScreenIntent(content, true)
            }
        }
        return builder.build()
    }

    private fun ensureChannels(context: Context, manager: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (manager.getNotificationChannel(ReminderNotification.ALERT_CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                ReminderNotification.ALERT_CHANNEL_ID,
                context.getString(R.string.reminder_alert_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.setSound(null, null)
            channel.enableVibration(false)
            channel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            manager.createNotificationChannel(channel)
        }
        if (manager.getNotificationChannel(ReminderNotification.ALERT_QUIET_CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                ReminderNotification.ALERT_QUIET_CHANNEL_ID,
                context.getString(R.string.reminder_alert_quiet_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.setSound(null, null)
            channel.enableVibration(false)
            manager.createNotificationChannel(channel)
        }
    }

    private fun contentIntent(context: Context, reminderId: Long, plan: ReminderAlertPlan): PendingIntent {
        val className = plan.activityClassName ?: ReminderIntents.SHOW_COMPONENT
        val intent = Intent(ReminderIntents.SHOW_ACTION).apply {
            setClassName(context, className)
            data = Uri.parse(ReminderIntents.dataUri(reminderId))
            putExtra(ReminderIntents.EXTRA_REMINDER_ID, reminderId)
            if (plan.activityClassName == null) {
                putExtra(ReminderIntents.EXTRA_OPEN_REMINDERS, true)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun dismissIntent(context: Context, reminderId: Long): PendingIntent {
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

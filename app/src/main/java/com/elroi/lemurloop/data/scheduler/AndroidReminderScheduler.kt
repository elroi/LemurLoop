package com.elroi.lemurloop.data.scheduler

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.elroi.lemurloop.domain.reminder.ReminderIntents
import com.elroi.lemurloop.domain.reminder.ReminderScheduleMode
import com.elroi.lemurloop.domain.reminder.reminderScheduleMode
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler

/**
 * Arms reminder triggers via [AlarmManager.setExactAndAllowWhileIdle] (or inexact fallback).
 * Never calls [AlarmManager.setAlarmClock].
 */
class AndroidReminderScheduler(
    private val context: Context
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    @SuppressLint("ScheduleExactAlarm")
    override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) {
        val fire = pendingBroadcast(reminderId, triggerAtEpochMillis)
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        when (reminderScheduleMode(canExact)) {
            ReminderScheduleMode.SetExactAndAllowWhileIdle -> {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtEpochMillis,
                    fire
                )
            }
            ReminderScheduleMode.SetAndAllowWhileIdle -> {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtEpochMillis,
                    fire
                )
            }
        }
    }

    override fun cancel(reminderId: Long) {
        alarmManager.cancel(pendingBroadcast(reminderId, scheduledFireEpochMillis = null))
    }

    private fun pendingBroadcast(
        reminderId: Long,
        scheduledFireEpochMillis: Long?
    ): PendingIntent {
        val spec = ReminderIntents.fire(reminderId)
        val intent = Intent(spec.action).apply {
            setClassName(context, spec.componentClassName)
            data = Uri.parse(spec.dataUri)
            putExtra(ReminderIntents.EXTRA_REMINDER_ID, reminderId)
            if (scheduledFireEpochMillis != null) {
                putExtra(
                    ReminderIntents.EXTRA_SCHEDULED_FIRE_EPOCH_MILLIS,
                    scheduledFireEpochMillis
                )
            }
        }
        return PendingIntent.getBroadcast(
            context,
            spec.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

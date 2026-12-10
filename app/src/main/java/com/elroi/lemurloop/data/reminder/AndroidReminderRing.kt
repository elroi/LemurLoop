package com.elroi.lemurloop.data.reminder

import android.content.Context
import android.content.Intent
import android.os.Build
import com.elroi.lemurloop.domain.reminder.ReminderAlertPlan
import com.elroi.lemurloop.domain.reminder.ReminderIntents
import com.elroi.lemurloop.domain.reminder.ReminderRing
import com.elroi.lemurloop.service.ReminderRingService

class AndroidReminderRing(
    private val context: Context
) : ReminderRing {

    override fun start(reminderId: Long, plan: ReminderAlertPlan) {
        val intent = Intent(context, ReminderRingService::class.java).apply {
            action = ReminderRingService.ACTION_START
            putExtra(ReminderIntents.EXTRA_REMINDER_ID, reminderId)
            putExtra(ReminderRingService.EXTRA_LAUNCH, plan.launch.name)
            putExtra(ReminderRingService.EXTRA_SURFACE, plan.surface.name)
            putExtra(ReminderRingService.EXTRA_PLAY_SOUND, plan.playSound)
            putExtra(ReminderRingService.EXTRA_VIBRATE, plan.vibrate)
            putExtra(ReminderRingService.EXTRA_ACTIVITY, plan.activityClassName)
            putExtra(ReminderRingService.EXTRA_MAX_MILLIS, plan.maxPlaybackMillis)
            if (!plan.soundUri.isNullOrBlank()) {
                putExtra(ReminderRingService.EXTRA_SOUND_URI, plan.soundUri)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    override fun stop(reminderId: Long) {
        context.startService(
            Intent(context, ReminderRingService::class.java).apply {
                action = ReminderRingService.ACTION_STOP
                putExtra(ReminderIntents.EXTRA_REMINDER_ID, reminderId)
            }
        )
    }
}

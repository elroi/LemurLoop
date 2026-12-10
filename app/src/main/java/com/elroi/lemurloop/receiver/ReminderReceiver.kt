package com.elroi.lemurloop.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.elroi.lemurloop.domain.reminder.ReminderFireHandler
import com.elroi.lemurloop.domain.reminder.ReminderIntents
import com.elroi.lemurloop.domain.reminder.ReminderPresenter
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * AlarmManager fire + notification dismiss for reminders.
 * Loads the Room row by id (extras / data URI carry id only).
 */
class ReminderReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface ReminderReceiverEntryPoint {
        fun reminderFireHandler(): ReminderFireHandler
        fun reminderPresenter(): ReminderPresenter
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        val reminderId = intent.getLongExtra(ReminderIntents.EXTRA_REMINDER_ID, -1L)
            .takeIf { it >= 0L }
            ?: ReminderIntents.reminderId(intent.dataString)
            ?: return

        when (intent.action) {
            ReminderIntents.DISMISS_ACTION -> {
                val entryPoint = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    ReminderReceiverEntryPoint::class.java
                )
                entryPoint.reminderPresenter().cancelShade(reminderId)
            }
            ReminderIntents.FIRE_ACTION -> {
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val entryPoint = EntryPointAccessors.fromApplication(
                            context.applicationContext,
                            ReminderReceiverEntryPoint::class.java
                        )
                        entryPoint.reminderFireHandler().onFired(
                            reminderId = reminderId,
                            nowEpochMillis = System.currentTimeMillis()
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Reminder fire failed for id=$reminderId", e)
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    private companion object {
        const val TAG = "ReminderReceiver"
    }
}

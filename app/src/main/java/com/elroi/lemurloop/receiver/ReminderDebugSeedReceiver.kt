package com.elroi.lemurloop.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.elroi.lemurloop.BuildConfig
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderPriority
import com.elroi.lemurloop.domain.reminder.ReminderRepeatMode
import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/**
 * Debug-only Room seed for reminder device smoke. Default priority is Low.
 *
 * adb shell am broadcast -a com.elroi.lemurloop.action.DEBUG_SEED_LOW_REMINDER \
 *   -n com.elroi.lemurloop/.receiver.ReminderDebugSeedReceiver \
 *   --es priority MEDIUM --es title "Medium smoke" --ei delay_seconds 20
 *
 * priority: LOW, MEDIUM, or HIGH. Optional extras: delay_seconds (default 60), title.
 *
 * Arms AlarmManager at now+delay directly (does not rely on minute-rounded timeOfDay).
 */
class ReminderDebugSeedReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Entry {
        fun reminderRepository(): ReminderRepository
        fun reminderScheduler(): ReminderScheduler
    }

    override fun onReceive(context: Context, intent: Intent?) {
        Log.i(TAG, "onReceive action=${intent?.action} debug=${BuildConfig.DEBUG}")
        if (!BuildConfig.DEBUG) return
        if (intent?.action != ACTION) {
            Log.w(TAG, "Ignoring unexpected action=${intent?.action}")
            return
        }

        val delaySeconds = intent.getIntExtra(EXTRA_DELAY_SECONDS, 60).coerceIn(5, 3600)
        val priority = when (intent.getStringExtra(EXTRA_PRIORITY)?.uppercase()) {
            "MEDIUM" -> ReminderPriority.MEDIUM
            "HIGH" -> ReminderPriority.HIGH
            else -> ReminderPriority.LOW
        }
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "${priority.name} smoke"
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.i(TAG, "Seeding title=$title delay=$delaySeconds")
                val entry = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    Entry::class.java
                )
                val now = Instant.now()
                val trigger = now.plusSeconds(delaySeconds.toLong()).toEpochMilli()
                val local = Instant.ofEpochMilli(trigger).atZone(ZoneId.systemDefault()).toLocalTime()
                val reminder = Reminder(
                    title = title,
                    isEnabled = true,
                    priority = priority,
                    repeatMode = ReminderRepeatMode.NONE,
                    timeOfDay = LocalTime.of(local.hour, local.minute),
                    createdAtEpochMillis = now.toEpochMilli(),
                    updatedAtEpochMillis = now.toEpochMilli()
                )
                val id = entry.reminderRepository().upsert(reminder)
                entry.reminderScheduler().schedule(id, trigger)
                entry.reminderRepository().upsert(
                    reminder.copy(
                        id = id,
                        lastScheduledEpochMillis = trigger,
                        updatedAtEpochMillis = now.toEpochMilli()
                    )
                )
                Log.i(TAG, "Seeded ${priority.name} reminder id=$id triggerAt=$trigger (delay=${delaySeconds}s)")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to seed Low reminder", e)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION = "com.elroi.lemurloop.action.DEBUG_SEED_LOW_REMINDER"
        const val EXTRA_DELAY_SECONDS = "delay_seconds"
        const val EXTRA_TITLE = "title"
        const val EXTRA_PRIORITY = "priority"
        private const val TAG = "ReminderDebugSeed"
    }
}

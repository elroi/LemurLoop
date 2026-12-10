package com.elroi.lemurloop.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import com.elroi.lemurloop.domain.repository.AlarmRepository
import com.elroi.lemurloop.domain.scheduler.AlarmScheduler
import com.elroi.lemurloop.domain.stopwatch.StopwatchBootClearCoordinator
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface BootReceiverEntryPoint {
        fun alarmRepository(): AlarmRepository
        fun alarmScheduler(): AlarmScheduler
        fun timerBootReconciler(): com.elroi.lemurloop.domain.timer.TimerBootReconciler
        fun reminderReconciler(): com.elroi.lemurloop.domain.reminder.ReminderReconciler
        fun stopwatchController(): com.elroi.lemurloop.domain.stopwatch.StopwatchController
        fun stopwatchBootClearCoordinator(): StopwatchBootClearCoordinator
    }

    override fun onReceive(context: Context, intent: Intent) {
        val restoreAlarms = intent.action == Intent.ACTION_BOOT_COMPLETED
        val reconcileTimers = com.elroi.lemurloop.domain.timer.TimerClockEvents.reconciles(intent.action)
        val reconcileReminders = com.elroi.lemurloop.domain.timer.TimerClockEvents.reconciles(intent.action)
        val clearStopwatch = intent.action == Intent.ACTION_BOOT_COMPLETED
        // Same action string as TimerClockEvents.TIME_SET (not Intent.ACTION_TIME_CHANGED).
        val refreshStopwatchWhen =
            intent.action == com.elroi.lemurloop.domain.timer.TimerClockEvents.TIME_SET
        if (!restoreAlarms && !reconcileTimers && !reconcileReminders && !clearStopwatch && !refreshStopwatchWhen) return

        Log.d("BootReceiver", "Restoring scheduled work for ${intent.action}")

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val entryPoint = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    BootReceiverEntryPoint::class.java
                )
                if (restoreAlarms) {
                    try {
                        val alarms = entryPoint.alarmRepository().getAllAlarms().first()
                        var count = 0
                        for (alarm in alarms) {
                            if (alarm.isEnabled) {
                                entryPoint.alarmScheduler().schedule(alarm)
                                count++
                            }
                        }
                        Log.d("BootReceiver", "Rescheduled $count alarm(s) after reboot")
                    } catch (e: Exception) {
                        Log.e("BootReceiver", "Failed to restore alarms", e)
                    }
                }
                if (reconcileTimers) {
                    try {
                        entryPoint.timerBootReconciler().reconcile(System.currentTimeMillis())
                    } catch (e: Exception) {
                        Log.e("BootReceiver", "Failed to reconcile timers", e)
                    }
                }
                if (reconcileReminders) {
                    try {
                        entryPoint.reminderReconciler().reconcile(System.currentTimeMillis())
                    } catch (e: Exception) {
                        Log.e("BootReceiver", "Failed to reconcile reminders", e)
                    }
                }
                // Stopwatch: clear at most once per BOOT_COUNT (never on TIME_SET).
                // Same-boot BOOT_COMPLETED redelivery must not wipe Soft restore (G2).
                if (clearStopwatch) {
                    try {
                        val bootCount = Settings.Global.getInt(
                            context.contentResolver,
                            Settings.Global.BOOT_COUNT,
                            0
                        )
                        val cleared = entryPoint.stopwatchBootClearCoordinator()
                            .handleBootCompleted(
                                currentBootCount = bootCount,
                                elapsedRealtimeMillis = SystemClock.elapsedRealtime()
                            )
                        if (cleared) {
                            Log.d("BootReceiver", "Cleared stopwatch after boot count=$bootCount")
                        } else {
                            Log.d(
                                "BootReceiver",
                                "Skipped stopwatch clear; already handled boot count=$bootCount"
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("BootReceiver", "Failed to clear stopwatch after reboot", e)
                    }
                } else if (refreshStopwatchWhen) {
                    // TIME_SET while Running: refresh notification wall-clock `when` only.
                    try {
                        entryPoint.stopwatchController().refreshRunningNotificationWhen()
                    } catch (e: Exception) {
                        Log.e("BootReceiver", "Failed to refresh stopwatch notification when", e)
                    }
                }
            } catch (e: Exception) {
                Log.e("BootReceiver", "Failed to restore scheduled work", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

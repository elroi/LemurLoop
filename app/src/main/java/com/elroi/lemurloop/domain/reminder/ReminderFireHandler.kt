package com.elroi.lemurloop.domain.reminder

import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import java.time.Instant
import java.time.ZoneId

/**
 * AlarmManager fire path: reschedule (or disable) **before** presenting.
 * Loads the row from Room using id only (stale-broadcast safe).
 */
class ReminderFireHandler(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
    private val presenter: ReminderPresenter,
    private val ring: ReminderRing = object : ReminderRing {
        override fun start(reminderId: Long, plan: ReminderAlertPlan) = Unit
        override fun stop(reminderId: Long) = Unit
    },
    private val deviceState: () -> ReminderDeviceState = {
        ReminderDeviceState(
            notificationsEnabled = true,
            inUse = false,
            fullScreenIntentAllowed = true,
            competingRingActive = false
        )
    },
    private val zoneId: () -> ZoneId = { ZoneId.systemDefault() }
) {
    suspend fun onFired(reminderId: Long, nowEpochMillis: Long) {
        val reminder = repository.getById(reminderId) ?: return
        if (!reminder.isEnabled) {
            scheduler.cancel(reminderId)
            return
        }

        val now = Instant.ofEpochMilli(nowEpochMillis)
        // Reschedule before presenting.
        when (reminder.repeatMode) {
            ReminderRepeatMode.NONE -> {
                scheduler.cancel(reminderId)
                repository.upsert(
                    reminder.copy(
                        isEnabled = false,
                        lastScheduledEpochMillis = null,
                        updatedAtEpochMillis = nowEpochMillis
                    )
                )
            }
            else -> {
                val next = ReminderOccurrenceCalculator.calculateNextOccurrence(
                    reminder,
                    now,
                    zoneId()
                )
                if (next == null) {
                    scheduler.cancel(reminderId)
                    repository.upsert(
                        reminder.copy(
                            isEnabled = false,
                            lastScheduledEpochMillis = null,
                            updatedAtEpochMillis = nowEpochMillis
                        )
                    )
                } else {
                    val trigger = next.toEpochMilli()
                    scheduler.schedule(reminderId, trigger)
                    repository.upsert(
                        reminder.copy(
                            lastScheduledEpochMillis = trigger,
                            updatedAtEpochMillis = nowEpochMillis
                        )
                    )
                }
            }
        }

        val plan = ReminderAlertPlanner.plan(reminder, deviceState())
        when {
            plan.surface == ReminderSurface.NONE -> Unit
            plan.launch == ReminderLaunch.NOTIFICATION_ONLY -> presenter.presentAlert(reminder, plan)
            plan.surface == ReminderSurface.LOW_SHADE -> presenter.presentLow(reminder)
            plan.startRingService -> ring.start(reminder.id, plan)
            else -> presenter.presentAlert(reminder, plan)
        }
    }
}

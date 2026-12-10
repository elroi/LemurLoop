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

        // PR2: Low shade path (Medium/High Activities land in PR3).
        presenter.presentLow(reminder)
    }
}

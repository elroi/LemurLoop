package com.elroi.lemurloop.domain.reminder

import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import java.time.Instant
import java.time.ZoneId

/**
 * Insert/update then schedule only after Room returns the id.
 * Persists [Reminder.lastScheduledEpochMillis] for reconcile missed-fire.
 */
class ReminderArming(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
    private val zoneId: () -> ZoneId = { ZoneId.systemDefault() }
) {
    suspend fun saveAndArm(reminder: Reminder, nowEpochMillis: Long): Long {
        val id = repository.upsert(reminder)
        val stored = repository.getById(id) ?: reminder.copy(id = id)
        return armExisting(stored, nowEpochMillis)
    }

    suspend fun armExisting(reminder: Reminder, nowEpochMillis: Long): Long {
        if (!reminder.isEnabled) {
            scheduler.cancel(reminder.id)
            repository.upsert(reminder.copy(lastScheduledEpochMillis = null))
            return reminder.id
        }
        val next = ReminderOccurrenceCalculator.calculateNextOccurrence(
            reminder,
            Instant.ofEpochMilli(nowEpochMillis),
            zoneId()
        )
        if (next == null) {
            scheduler.cancel(reminder.id)
            repository.upsert(
                reminder.copy(
                    isEnabled = false,
                    lastScheduledEpochMillis = null,
                    updatedAtEpochMillis = nowEpochMillis
                )
            )
            return reminder.id
        }
        val trigger = next.toEpochMilli()
        scheduler.schedule(reminder.id, trigger)
        repository.upsert(
            reminder.copy(
                lastScheduledEpochMillis = trigger,
                updatedAtEpochMillis = nowEpochMillis
            )
        )
        return reminder.id
    }
}

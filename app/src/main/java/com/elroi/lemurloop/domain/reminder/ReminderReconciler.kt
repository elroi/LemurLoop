package com.elroi.lemurloop.domain.reminder

import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import java.time.Instant
import java.time.ZoneId

class ReminderReconciler(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
    private val presenter: ReminderPresenter,
    private val zoneId: () -> ZoneId = { ZoneId.systemDefault() },
    private val onRowError: (reminderId: Long, error: Exception) -> Unit = { _, _ -> }
) {
    suspend fun reconcile(nowEpochMillis: Long) {
        val now = Instant.ofEpochMilli(nowEpochMillis)
        val reminders = repository.getAll()
        val plan = ReminderReconcilePlan.reconcile(reminders, now, zoneId())
        check(!plan.startsRingService) { "Reminder reconcile must not start the ring service." }

        val byId = reminders.associateBy { it.id }

        for (id in plan.cancel.distinct()) {
            runCatchingRow(id) { scheduler.cancel(id) }
        }
        for (item in plan.schedule) {
            runCatchingRow(item.reminderId) {
                scheduler.schedule(item.reminderId, item.triggerAtEpochMillis)
                val row = byId[item.reminderId] ?: repository.getById(item.reminderId) ?: return@runCatchingRow
                repository.upsert(
                    row.copy(
                        lastScheduledEpochMillis = item.triggerAtEpochMillis,
                        updatedAtEpochMillis = nowEpochMillis
                    )
                )
            }
        }
        for (id in plan.disable.distinct()) {
            runCatchingRow(id) {
                val row = byId[id] ?: repository.getById(id) ?: return@runCatchingRow
                repository.upsert(
                    row.copy(
                        isEnabled = false,
                        lastScheduledEpochMillis = null,
                        updatedAtEpochMillis = nowEpochMillis
                    )
                )
            }
        }
        for (id in plan.presentNow) {
            runCatchingRow(id) {
                val row = byId[id] ?: repository.getById(id) ?: return@runCatchingRow
                presenter.presentLow(row)
            }
        }
        for (id in plan.quietMissed) {
            runCatchingRow(id) {
                val row = byId[id] ?: repository.getById(id) ?: return@runCatchingRow
                presenter.presentQuietMissed(row)
            }
        }
    }

    private inline fun runCatchingRow(reminderId: Long, block: () -> Unit) {
        try {
            block()
        } catch (e: Exception) {
            onRowError(reminderId, e)
        }
    }
}

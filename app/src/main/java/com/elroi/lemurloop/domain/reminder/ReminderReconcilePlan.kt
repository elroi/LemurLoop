package com.elroi.lemurloop.domain.reminder

import java.time.Instant
import java.time.ZoneId

data class ReminderScheduleAt(
    val reminderId: Long,
    val triggerAtEpochMillis: Long
)

/**
 * Pure boot / clock / app-start reconcile plan.
 * Never starts a ring service ([startsRingService] is always false).
 */
data class ReminderReconcilePlan(
    val schedule: List<ReminderScheduleAt>,
    val cancel: List<Long>,
    val presentNow: List<Long>,
    val quietMissed: List<Long>,
    val disable: List<Long>,
    val startsRingService: Boolean = false
) {
    companion object {
        const val LATE_PRESENT_WINDOW_MILLIS = 60_000L

        fun reconcile(
            reminders: List<Reminder>,
            now: Instant,
            zone: ZoneId = ZoneId.systemDefault()
        ): ReminderReconcilePlan {
            val schedule = mutableListOf<ReminderScheduleAt>()
            val cancel = mutableListOf<Long>()
            val presentNow = mutableListOf<Long>()
            val quietMissed = mutableListOf<Long>()
            val disable = mutableListOf<Long>()
            val nowEpoch = now.toEpochMilli()

            for (reminder in reminders) {
                if (!reminder.isEnabled) {
                    cancel += reminder.id
                    continue
                }

                val lastScheduled = reminder.lastScheduledEpochMillis
                if (lastScheduled != null && lastScheduled <= nowEpoch) {
                    classifyOverdue(
                        reminder = reminder,
                        lastScheduledEpochMillis = lastScheduled,
                        now = now,
                        zone = zone,
                        schedule = schedule,
                        cancel = cancel,
                        presentNow = presentNow,
                        quietMissed = quietMissed,
                        disable = disable
                    )
                    continue
                }

                if (lastScheduled != null && lastScheduled > nowEpoch) {
                    schedule += ReminderScheduleAt(reminder.id, lastScheduled)
                    continue
                }

                val next = ReminderOccurrenceCalculator.calculateNextOccurrence(reminder, now, zone)
                if (next == null) {
                    disable += reminder.id
                    cancel += reminder.id
                } else {
                    schedule += ReminderScheduleAt(reminder.id, next.toEpochMilli())
                }
            }

            return ReminderReconcilePlan(
                schedule = schedule,
                cancel = cancel,
                presentNow = presentNow,
                quietMissed = quietMissed,
                disable = disable,
                startsRingService = false
            )
        }

        private fun classifyOverdue(
            reminder: Reminder,
            lastScheduledEpochMillis: Long,
            now: Instant,
            zone: ZoneId,
            schedule: MutableList<ReminderScheduleAt>,
            cancel: MutableList<Long>,
            presentNow: MutableList<Long>,
            quietMissed: MutableList<Long>,
            disable: MutableList<Long>
        ) {
            val lateness = now.toEpochMilli() - lastScheduledEpochMillis
            val fireLateModes = reminder.repeatMode == ReminderRepeatMode.NONE ||
                reminder.repeatMode == ReminderRepeatMode.EVERY_N_HOURS

            if (fireLateModes) {
                if (lateness > LATE_PRESENT_WINDOW_MILLIS) {
                    quietMissed += reminder.id
                } else {
                    presentNow += reminder.id
                }
                when (reminder.repeatMode) {
                    ReminderRepeatMode.NONE -> {
                        disable += reminder.id
                        cancel += reminder.id
                    }
                    ReminderRepeatMode.EVERY_N_HOURS -> {
                        val next = ReminderOccurrenceCalculator.calculateNextOccurrence(
                            reminder,
                            now,
                            zone
                        )
                        if (next == null) {
                            disable += reminder.id
                            cancel += reminder.id
                        } else {
                            schedule += ReminderScheduleAt(reminder.id, next.toEpochMilli())
                        }
                    }
                    else -> Unit
                }
                return
            }

            // Calendar modes: skip to next future slot (no catch-up present).
            val next = ReminderOccurrenceCalculator.calculateNextOccurrence(reminder, now, zone)
            if (next == null) {
                disable += reminder.id
                cancel += reminder.id
            } else {
                schedule += ReminderScheduleAt(reminder.id, next.toEpochMilli())
            }
        }
    }
}

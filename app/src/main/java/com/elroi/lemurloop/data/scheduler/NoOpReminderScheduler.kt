package com.elroi.lemurloop.data.scheduler

import com.elroi.lemurloop.domain.scheduler.ReminderScheduler

/** PR1 placeholder until Android AlarmManager wiring in PR2. */
class NoOpReminderScheduler : ReminderScheduler {
    override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) = Unit
    override fun cancel(reminderId: Long) = Unit
}

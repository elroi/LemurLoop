package com.elroi.lemurloop.domain.scheduler

/**
 * Arms / cancels reminder AlarmManager triggers. PR1 ships the port for wipe;
 * Android implementation lands in PR2.
 */
interface ReminderScheduler {
    fun schedule(reminderId: Long, triggerAtEpochMillis: Long)
    fun cancel(reminderId: Long)
}

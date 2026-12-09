package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler

class ReminderDataWiper(
    private val reminderRepository: ReminderRepository,
    private val reminderScheduler: ReminderScheduler
) {
    suspend fun wipe() {
        val reminders = reminderRepository.getAll()
        for (reminder in reminders) {
            reminderScheduler.cancel(reminder.id)
        }
        reminderRepository.deleteAll()
    }
}

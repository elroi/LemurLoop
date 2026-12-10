package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.domain.reminder.ReminderAlertPlan
import com.elroi.lemurloop.domain.reminder.ReminderPresenter
import com.elroi.lemurloop.domain.reminder.ReminderRing
import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler

class ReminderDataWiper(
    private val reminderRepository: ReminderRepository,
    private val reminderScheduler: ReminderScheduler,
    private val reminderPresenter: ReminderPresenter,
    private val ring: ReminderRing = object : ReminderRing {
        override fun start(reminderId: Long, plan: ReminderAlertPlan) = Unit
        override fun stop(reminderId: Long) = Unit
    }
) {
    suspend fun wipe() {
        val reminders = reminderRepository.getAll()
        for (reminder in reminders) {
            reminderScheduler.cancel(reminder.id)
            reminderPresenter.cancelShade(reminder.id)
            reminderPresenter.cancelMissed(reminder.id)
            reminderPresenter.cancelAlert(reminder.id)
            ring.stop(reminder.id)
        }
        reminderRepository.deleteAll()
    }
}

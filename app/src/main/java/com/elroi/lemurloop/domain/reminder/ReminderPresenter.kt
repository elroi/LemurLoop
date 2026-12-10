package com.elroi.lemurloop.domain.reminder

/** Posts / cancels reminder shade and quiet-missed notifications. */
interface ReminderPresenter {
    fun presentLow(reminder: Reminder)
    fun presentQuietMissed(reminder: Reminder)
    fun cancelShade(reminderId: Long)
    fun cancelMissed(reminderId: Long)
}

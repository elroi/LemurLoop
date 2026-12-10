package com.elroi.lemurloop.domain.reminder

/** Posts / cancels reminder shade and quiet-missed notifications. */
interface ReminderPresenter {
    fun presentLow(reminder: Reminder)
    fun presentQuietMissed(reminder: Reminder)
    /** Medium/High visual alert, or a silent notification while another ring is active. */
    fun presentAlert(reminder: Reminder, plan: ReminderAlertPlan)
    fun cancelShade(reminderId: Long)
    fun cancelMissed(reminderId: Long)
    fun cancelAlert(reminderId: Long)
}

/** Starts and stops the one-shot Medium/High ring. Does not loop. */
interface ReminderRing {
    fun start(reminderId: Long, plan: ReminderAlertPlan)
    fun stop(reminderId: Long)
}

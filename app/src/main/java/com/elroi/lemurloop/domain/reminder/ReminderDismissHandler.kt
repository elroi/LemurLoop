package com.elroi.lemurloop.domain.reminder

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Notification Dismiss and [ReminderIntents.DISMISS_ACTION].
 * Cancels the alert, stops the one-shot ring, and finishes the activity
 * showing this reminder id. On-screen Dismiss and Back still stop the ring
 * from the activity.
 */
@Singleton
class ReminderDismissHandler @Inject constructor(
    private val presenter: ReminderPresenter,
    private val ring: ReminderRing,
    private val showing: ReminderShowingSession
) {
    fun dismiss(reminderId: Long) {
        presenter.cancelShade(reminderId)
        presenter.cancelAlert(reminderId)
        ring.stop(reminderId)
        showing.finishIfShowing(reminderId)
    }
}

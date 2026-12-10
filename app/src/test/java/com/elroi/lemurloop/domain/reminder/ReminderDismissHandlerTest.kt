package com.elroi.lemurloop.domain.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderDismissHandlerTest {

    @Test
    fun dismiss_showingMatchingId_stopsRingAndFinishesOnlyThatId() {
        val finished = mutableListOf<Long>()
        val session = ReminderShowingSession()
        session.register(4L) { finished += 4L }
        session.register(9L) { finished += 9L }
        val presenter = FakePresenter()
        val ring = FakeRing()
        val handler = ReminderDismissHandler(presenter, ring, session)

        handler.dismiss(4L)

        assertEquals(listOf(4L), finished)
        assertEquals(listOf(4L), ring.stopped)
        assertEquals(listOf(4L), presenter.shadeCancelled)
        assertEquals(listOf(4L), presenter.alertCancelled)
    }

    @Test
    fun dismiss_nothingShowing_stopsRingWithoutFinish() {
        val finished = mutableListOf<Long>()
        val session = ReminderShowingSession()
        val presenter = FakePresenter()
        val ring = FakeRing()
        val handler = ReminderDismissHandler(presenter, ring, session)

        handler.dismiss(4L)

        assertEquals(emptyList<Long>(), finished)
        assertEquals(listOf(4L), ring.stopped)
        assertEquals(listOf(4L), presenter.shadeCancelled)
        assertEquals(listOf(4L), presenter.alertCancelled)
    }

    @Test
    fun dismiss_afterRegistrationCleared_doesNotFinishThatActivity() {
        var finishes = 0
        val session = ReminderShowingSession()
        val handle = session.register(4L) { finishes += 1 }
        session.unregister(handle)
        val ring = FakeRing()

        ReminderDismissHandler(FakePresenter(), ring, session).dismiss(4L)

        assertEquals(0, finishes)
        assertEquals(listOf(4L), ring.stopped)
    }

    @Test
    fun register_replacingSameId_unregisterOldHandleLeavesTheNewOne() {
        val finished = mutableListOf<String>()
        val session = ReminderShowingSession()
        val first = session.register(4L) { finished += "first" }
        session.register(4L) { finished += "second" }

        session.unregister(first)
        session.finishIfShowing(4L)

        assertEquals(listOf("second"), finished)
    }

    @Test
    fun register_negativeId_isIgnored() {
        val session = ReminderShowingSession()
        assertNull(session.register(-1L) { error("should not finish") })
        session.finishIfShowing(-1L)
    }

    private class FakePresenter : ReminderPresenter {
        val shadeCancelled = mutableListOf<Long>()
        val alertCancelled = mutableListOf<Long>()

        override fun presentLow(reminder: Reminder) = Unit

        override fun presentQuietMissed(reminder: Reminder) = Unit

        override fun presentAlert(reminder: Reminder, plan: ReminderAlertPlan) = Unit

        override fun cancelShade(reminderId: Long) {
            shadeCancelled += reminderId
        }

        override fun cancelMissed(reminderId: Long) = Unit

        override fun cancelAlert(reminderId: Long) {
            alertCancelled += reminderId
        }
    }

    private class FakeRing : ReminderRing {
        val stopped = mutableListOf<Long>()

        override fun start(reminderId: Long, plan: ReminderAlertPlan) = Unit

        override fun stop(reminderId: Long) {
            stopped += reminderId
        }
    }
}

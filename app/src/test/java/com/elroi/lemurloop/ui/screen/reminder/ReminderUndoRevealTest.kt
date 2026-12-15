package com.elroi.lemurloop.ui.screen.reminder

import com.elroi.lemurloop.domain.reminder.Reminder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderUndoRevealTest {

    @Test
    fun reminderIndexToReveal_missingId_returnsNull() {
        assertNull(reminderIndexToReveal(listOf(Reminder(id = 1L)), null))
        assertNull(reminderIndexToReveal(listOf(Reminder(id = 1L)), 9L))
    }

    @Test
    fun reminderIndexToReveal_presentId_returnsItsIndex() {
        val reminders = listOf(Reminder(id = 4L), Reminder(id = 9L))
        assertEquals(0, reminderIndexToReveal(reminders, 4L))
        assertEquals(1, reminderIndexToReveal(reminders, 9L))
    }
}

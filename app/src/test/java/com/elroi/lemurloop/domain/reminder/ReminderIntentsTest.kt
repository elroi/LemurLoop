package com.elroi.lemurloop.domain.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ReminderIntentsTest {

    @Test
    fun fire_usesReminderDataUriAndIdOnlyContract() {
        val spec = ReminderIntents.fire(42L)
        assertEquals("lemurloop://reminder/42", spec.dataUri)
        assertEquals(ReminderIntents.FIRE_ACTION, spec.action)
        assertEquals(ReminderIntents.FIRE_COMPONENT, spec.componentClassName)
        assertEquals(42L, spec.reminderId)
        assertEquals(42L, ReminderIntents.reminderId(spec.dataUri))
        assertEquals(spec, ReminderIntents.cancel(42L))
    }

    @Test
    fun show_usesDistinctActionFromFire() {
        val fire = ReminderIntents.fire(3L)
        val show = ReminderIntents.show(3L)
        assertEquals(fire.dataUri, show.dataUri)
        assertNotEquals(fire.action, show.action)
        assertEquals(ReminderIntents.SHOW_COMPONENT, show.componentClassName)
    }

    @Test
    fun dismiss_usesReceiverComponentAndDistinctAction() {
        val dismiss = ReminderIntents.dismiss(3L)
        assertEquals(ReminderIntents.DISMISS_ACTION, dismiss.action)
        assertEquals(ReminderIntents.FIRE_COMPONENT, dismiss.componentClassName)
        assertEquals("lemurloop://reminder/3", dismiss.dataUri)
    }

    @Test
    fun reminderIdOf_usesExtraThenDataUri() {
        assertEquals(8L, ReminderIntents.reminderIdOf(8L, null))
        assertEquals(8L, ReminderIntents.reminderIdOf(-1L, "lemurloop://reminder/8"))
        assertEquals(null, ReminderIntents.reminderIdOf(-1L, null))
        assertEquals(null, ReminderIntents.reminderIdOf(-1L, "lemurloop://reminder/nope"))
    }

    @Test
    fun wantsReminders_matchesShowActionOrExtra() {
        assertEquals(true, ReminderIntents.wantsReminders(ReminderIntents.SHOW_ACTION, false))
        assertEquals(true, ReminderIntents.wantsReminders(null, true))
        assertEquals(false, ReminderIntents.wantsReminders(ReminderIntents.FIRE_ACTION, false))
    }

    @Test
    fun reminderScheduleMode_neverUsesSetAlarmClock() {
        assertEquals(
            ReminderScheduleMode.SetExactAndAllowWhileIdle,
            reminderScheduleMode(canScheduleExactAlarms = true)
        )
        assertEquals(
            ReminderScheduleMode.SetAndAllowWhileIdle,
            reminderScheduleMode(canScheduleExactAlarms = false)
        )
    }
}

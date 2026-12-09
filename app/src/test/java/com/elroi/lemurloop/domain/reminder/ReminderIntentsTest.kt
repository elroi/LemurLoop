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

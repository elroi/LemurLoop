package com.elroi.lemurloop.domain.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderNotificationIdTest {

    @Test
    fun reminderNotificationIds_areOutsideReservedSet_andDistinct() {
        val reserved = setOf(2, 111, 220, 221, 222, 223)
        val reminderIds = setOf(
            ReminderNotification.SHADE_ID,
            ReminderNotification.RING_ID,
            ReminderNotification.MISSED_ID
        )
        assertEquals(3, reminderIds.size)
        for (id in reminderIds) {
            assertFalse("id $id collides with reserved set", reserved.contains(id))
        }
        assertTrue(ReminderNotification.shadeTag(7L).contains("7"))
        assertTrue(ReminderNotification.missedTag(7L).contains("7"))
        assertTrue(ReminderNotification.alertTag(7L).contains("7"))
        assertFalse(ReminderNotification.shadeTag(1L) == ReminderNotification.shadeTag(2L))
        assertFalse(ReminderNotification.alertTag(1L) == ReminderNotification.shadeTag(1L))
    }
}

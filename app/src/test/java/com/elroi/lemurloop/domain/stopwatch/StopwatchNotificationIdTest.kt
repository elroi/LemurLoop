package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class StopwatchNotificationIdTest {

    @Test
    fun notificationId_is223_andOutsideReservedSet() {
        assertEquals(223, StopwatchNotification.ID)
        assertEquals("stopwatch_session", StopwatchNotification.CHANNEL_ID)
        val reserved = setOf(2, 111, 220, 221, 222)
        assertFalse(reserved.contains(StopwatchNotification.ID))
    }
}

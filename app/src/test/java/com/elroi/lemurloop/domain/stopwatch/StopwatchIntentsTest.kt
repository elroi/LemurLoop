package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchIntentsTest {

    @Test
    fun show_opensStopwatchTabViaMainActivity() {
        val show = StopwatchIntents.show()
        assertEquals("lemurloop://stopwatch", show.dataUri)
        assertEquals(StopwatchIntents.SHOW_ACTION, show.action)
        assertEquals("com.elroi.lemurloop.MainActivity", show.componentClassName)
        assertTrue(show.opensStopwatchTab)
    }

    @Test
    fun wantsStopwatchTab_fromActionOrExtra() {
        assertTrue(StopwatchIntents.wantsStopwatchTab(StopwatchIntents.SHOW_ACTION, false))
        assertTrue(StopwatchIntents.wantsStopwatchTab("other", true))
        assertFalse(StopwatchIntents.wantsStopwatchTab("other", false))
    }
}

package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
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

    @Test
    fun actionSpecs_includeTargetSpecificDataUriAndId() {
        val pause = StopwatchActionIntents.pause(7L)
        assertEquals("lemurloop://stopwatch/action/pause/7", pause.dataUri)
        assertEquals(StopwatchActionIntents.ACTION_PAUSE, pause.action)
        assertEquals(7L, pause.stopwatchId)
        assertEquals(StopwatchActionIntents.ACTION_COMPONENT, pause.componentClassName)
    }

    @Test
    fun actionPendingIntentIdentity_differsAcrossIds() {
        val a = StopwatchActionIntents.pause(1L)
        val b = StopwatchActionIntents.pause(2L)
        assertNotEquals(a.dataUri, b.dataUri)
        assertNotEquals(a.requestCode, b.requestCode)
    }

    @Test
    fun parseId_prefersExtraThenUri() {
        assertEquals(9L, StopwatchActionIntents.parseId("lemurloop://stopwatch/action/pause/3", 9L))
        assertEquals(3L, StopwatchActionIntents.parseId("lemurloop://stopwatch/action/pause/3", 0L))
        assertNull(StopwatchActionIntents.parseId(null, 0L))
    }
}

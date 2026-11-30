package com.elroi.lemurloop.domain.stopwatch

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchBootClearCoordinatorTest {

    @Test
    fun handleBootCompleted_sameBoot_skipsForceClear() = runBlocking {
        val controller = RecordingController()
        val store = FakeBootClearStore(lastHandled = 12)
        val coordinator = StopwatchBootClearCoordinator(controller, store)

        val cleared = coordinator.handleBootCompleted(
            currentBootCount = 12,
            elapsedRealtimeMillis = 1_000L
        )

        assertFalse(cleared)
        assertEquals(0, controller.forceClearCalls)
        assertEquals(12, store.lastHandled)
    }

    @Test
    fun handleBootCompleted_newBoot_forceClearsAndRecordsBootCount() = runBlocking {
        val controller = RecordingController()
        val store = FakeBootClearStore(lastHandled = 12)
        val coordinator = StopwatchBootClearCoordinator(controller, store)

        val cleared = coordinator.handleBootCompleted(
            currentBootCount = 13,
            elapsedRealtimeMillis = 1_000L
        )

        assertTrue(cleared)
        assertEquals(1, controller.forceClearCalls)
        assertEquals(13, store.lastHandled)
    }

    @Test
    fun handleBootCompleted_firstDeliveryLongUptime_skipsButRecordsBootCount() = runBlocking {
        val controller = RecordingController()
        val store = FakeBootClearStore(lastHandled = null)
        val coordinator = StopwatchBootClearCoordinator(controller, store)

        val cleared = coordinator.handleBootCompleted(
            currentBootCount = 7,
            elapsedRealtimeMillis = 172_000_000L
        )

        assertFalse(cleared)
        assertEquals(0, controller.forceClearCalls)
        assertEquals(7, store.lastHandled)
    }

    @Test
    fun handleBootCompleted_firstDeliveryFreshBoot_forceClears() = runBlocking {
        val controller = RecordingController()
        val store = FakeBootClearStore(lastHandled = null)
        val coordinator = StopwatchBootClearCoordinator(controller, store)

        val cleared = coordinator.handleBootCompleted(
            currentBootCount = 1,
            elapsedRealtimeMillis = 20_000L
        )

        assertTrue(cleared)
        assertEquals(1, controller.forceClearCalls)
        assertEquals(1, store.lastHandled)
    }

    private class RecordingController : StopwatchBootClearActions {
        var forceClearCalls = 0
        override suspend fun forceClear() {
            forceClearCalls++
        }
    }

    private class FakeBootClearStore(
        var lastHandled: Int?
    ) : StopwatchBootClearStore {
        override suspend fun getLastHandledBootCount(): Int? = lastHandled
        override suspend fun setLastHandledBootCount(bootCount: Int) {
            lastHandled = bootCount
        }
    }
}

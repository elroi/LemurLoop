package com.elroi.lemurloop.domain.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderRingControllerTest {

    @Test
    fun start_playsOneShotWithoutLooping() {
        val events = mutableListOf<String>()
        val controller = controller(events)
        val plan = ringingPlan()

        controller.start(4L, plan)

        assertEquals(listOf("play"), events)
        assertEquals(4L, controller.activeReminderId)
        assertFalseLoop(plan)
    }

    @Test
    fun stopReasons_stopPlaybackAndClearActive() {
        val events = mutableListOf<String>()
        val controller = controller(events)
        controller.start(4L, ringingPlan())

        controller.onDismiss()
        assertEquals(listOf("play", "stop"), events)
        assertNull(controller.activeReminderId)

        controller.start(5L, ringingPlan())
        controller.onSwipe()
        controller.start(6L, ringingPlan())
        controller.onActivityFinish()
        controller.start(7L, ringingPlan())
        controller.onPlaybackComplete()

        assertEquals(
            listOf("play", "stop", "play", "stop", "play", "stop", "play", "stop"),
            events
        )
        assertNull(controller.activeReminderId)
    }

    @Test
    fun start_whenVisualOnly_doesNotPlay() {
        val events = mutableListOf<String>()
        val controller = controller(events)

        controller.start(4L, ringingPlan().copy(startRingService = false, playSound = false, vibrate = false))

        assertEquals(emptyList<String>(), events)
        assertNull(controller.activeReminderId)
    }

    @Test
    fun start_replacesPreviousOneShot() {
        val events = mutableListOf<String>()
        val controller = controller(events)

        controller.start(1L, ringingPlan())
        controller.start(2L, ringingPlan())

        assertEquals(listOf("play", "stop", "play"), events)
        assertEquals(2L, controller.activeReminderId)
    }

    @Test
    fun stop_whenIdle_isIdempotent() {
        val events = mutableListOf<String>()
        val controller = controller(events)

        controller.onDismiss()
        controller.onSwipe()
        controller.onActivityFinish()

        assertEquals(emptyList<String>(), events)
    }

    private fun controller(events: MutableList<String>) = ReminderRingController(
        play = { events += "play" },
        stopPlayback = { events += "stop" }
    )

    private fun ringingPlan() = ReminderAlertPlan(
        surface = ReminderSurface.MEDIUM_BANNER,
        launch = ReminderLaunch.FULL_SCREEN_INTENT,
        activityClassName = ReminderIntents.BANNER_COMPONENT,
        startRingService = true,
        playSound = true,
        soundUri = null,
        vibrate = true,
        looping = false,
        maxPlaybackMillis = ReminderPlayback.MAX_ONE_SHOT_MILLIS
    )

    private fun assertFalseLoop(plan: ReminderAlertPlan) {
        org.junit.Assert.assertFalse(plan.looping)
        org.junit.Assert.assertEquals(ReminderPlayback.MAX_ONE_SHOT_MILLIS, plan.maxPlaybackMillis)
    }
}

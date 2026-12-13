package com.elroi.lemurloop.domain.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderAlertPlannerTest {

    @Test
    fun plan_low_isShadeWithoutRing() {
        val plan = ReminderAlertPlanner.plan(reminder(ReminderPriority.LOW), ready())

        assertEquals(ReminderSurface.LOW_SHADE, plan.surface)
        assertEquals(ReminderLaunch.SHADE, plan.launch)
        assertFalse(plan.startRingService)
        assertFalse(plan.playSound)
        assertFalse(plan.vibrate)
        assertFalse(plan.looping)
    }

    @Test
    fun plan_lowIgnoresCustomSoundUri() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.LOW, soundUri = "content://custom", isVibrate = true),
            ready()
        )

        assertFalse(plan.playSound)
        assertNull(plan.soundUri)
        assertFalse(plan.startRingService)
    }

    @Test
    fun plan_mediumLocked_usesFullScreenBanner() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM, soundUri = "content://custom"),
            ready(inUse = false, fullScreenIntentAllowed = true)
        )

        assertEquals(ReminderSurface.MEDIUM_BANNER, plan.surface)
        assertEquals(ReminderLaunch.FULL_SCREEN_INTENT, plan.launch)
        assertEquals(ReminderIntents.BANNER_COMPONENT, plan.activityClassName)
        assertTrue(plan.startRingService)
        assertTrue(plan.playSound)
        assertEquals("content://custom", plan.soundUri)
        assertTrue(plan.vibrate)
        assertFalse(plan.looping)
        assertEquals(ReminderPlayback.MAX_ONE_SHOT_MILLIS, plan.maxPlaybackMillis)
    }

    @Test
    fun plan_mediumUnlocked_isHeadsUpTapWithoutOverlay() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM),
            ready(inUse = true, fullScreenIntentAllowed = true)
        )

        assertEquals(ReminderLaunch.HEADS_UP_TAP, plan.launch)
        assertEquals(ReminderSurface.MEDIUM_BANNER, plan.surface)
        assertTrue(plan.startRingService)
        assertFalse(plan.looping)
    }

    @Test
    fun plan_mediumFullScreenIntentDenied_isHeadsUpTap() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM),
            ready(inUse = false, fullScreenIntentAllowed = false)
        )

        assertEquals(ReminderLaunch.HEADS_UP_TAP, plan.launch)
        assertTrue(plan.startRingService)
    }

    @Test
    fun plan_highLocked_usesFullscreenActivity() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.HIGH),
            ready(inUse = false)
        )

        assertEquals(ReminderSurface.HIGH_FULLSCREEN, plan.surface)
        assertEquals(ReminderLaunch.FULL_SCREEN_INTENT, plan.launch)
        assertEquals(ReminderIntents.FULLSCREEN_COMPONENT, plan.activityClassName)
        assertTrue(plan.startRingService)
        assertFalse(plan.looping)
    }

    @Test
    fun plan_highUnlocked_isHeadsUpTap() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.HIGH),
            ready(inUse = true)
        )

        assertEquals(ReminderLaunch.HEADS_UP_TAP, plan.launch)
        assertEquals(ReminderSurface.HIGH_FULLSCREEN, plan.surface)
    }

    @Test
    fun plan_notificationsDenied_presentsNothing() {
        for (priority in ReminderPriority.entries) {
            val plan = ReminderAlertPlanner.plan(
                reminder(priority),
                ready(notificationsEnabled = false)
            )
            assertEquals(priority.name, ReminderSurface.NONE, plan.surface)
            assertEquals(ReminderLaunch.NONE, plan.launch)
            assertFalse(plan.startRingService)
            assertFalse(plan.playSound)
            assertFalse(plan.vibrate)
        }
    }

    @Test
    fun plan_competingRing_isSilentNotificationOnly() {
        for (priority in ReminderPriority.entries) {
            val plan = ReminderAlertPlanner.plan(
                reminder(priority, soundUri = "content://custom", isVibrate = true),
                ready(competingRingActive = true, inUse = false)
            )
            assertEquals(priority.name, ReminderLaunch.NOTIFICATION_ONLY, plan.launch)
            assertFalse(priority.name, plan.startRingService)
            assertFalse(priority.name, plan.playSound)
            assertFalse(priority.name, plan.vibrate)
            assertFalse(plan.looping)
            assertTrue(plan.surface != ReminderSurface.NONE)
        }
    }

    @Test
    fun plan_mediumSoundOff_canVibrateWithoutAudio() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM, isSoundEnabled = false, isVibrate = true, soundUri = "content://x"),
            ready()
        )

        assertFalse(plan.playSound)
        assertNull(plan.soundUri)
        assertTrue(plan.vibrate)
        assertTrue(plan.startRingService)
        assertFalse(plan.looping)
    }

    @Test
    fun plan_mediumSoundAndVibrateOff_isVisualOnly() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM, isSoundEnabled = false, isVibrate = false),
            ready(inUse = false)
        )

        assertFalse(plan.startRingService)
        assertEquals(ReminderLaunch.FULL_SCREEN_INTENT, plan.launch)
        assertFalse(plan.playSound)
        assertFalse(plan.vibrate)
    }

    @Test
    fun plan_blankSoundUri_usesDefaultNotificationSound() {
        val plan = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.HIGH, soundUri = "  "),
            ready()
        )

        assertTrue(plan.playSound)
        assertNull(plan.soundUri)
    }

    @Test
    fun lingerAfterCue_unlockedMedium_staysHeadsUp() {
        val fired = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM),
            ready(inUse = true)
        )

        val lingered = ReminderAlertPlanner.lingerAfterCue(fired)

        assertEquals(ReminderLaunch.HEADS_UP_TAP, lingered.launch)
        assertEquals(ReminderSurface.MEDIUM_BANNER, lingered.surface)
        assertEquals(ReminderIntents.BANNER_COMPONENT, lingered.activityClassName)
        assertFalse(lingered.startRingService)
        assertFalse(lingered.playSound)
        assertNull(lingered.soundUri)
        assertFalse(lingered.vibrate)
        assertFalse(lingered.looping)
    }

    @Test
    fun lingerAfterCue_fullScreen_doesNotRefireFullScreenOrGoQuiet() {
        val fired = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM),
            ready(inUse = false, fullScreenIntentAllowed = true)
        )

        val lingered = ReminderAlertPlanner.lingerAfterCue(fired)

        assertEquals(ReminderLaunch.HEADS_UP_TAP, lingered.launch)
        assertEquals(ReminderSurface.MEDIUM_BANNER, lingered.surface)
        assertFalse(lingered.startRingService)
    }

    @Test
    fun openBannerWhileUiInFront_mediumHeadsUp_opensOnlyWhenUiIsInFront() {
        val headsUp = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM),
            ready(inUse = true)
        )

        assertTrue(ReminderAlertPlanner.openBannerWhileUiInFront(headsUp, uiInForeground = true))
        assertFalse(ReminderAlertPlanner.openBannerWhileUiInFront(headsUp, uiInForeground = false))
    }

    @Test
    fun openBannerWhileUiInFront_highAndCompeting_stayClosed() {
        val high = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.HIGH),
            ready(inUse = true)
        )
        val competing = ReminderAlertPlanner.plan(
            reminder(ReminderPriority.MEDIUM),
            ready(competingRingActive = true, inUse = true)
        )

        assertFalse(ReminderAlertPlanner.openBannerWhileUiInFront(high, uiInForeground = true))
        assertFalse(ReminderAlertPlanner.openBannerWhileUiInFront(competing, uiInForeground = true))
    }

    @Test
    fun reminderCapabilityWarnings_flagsDeniedSurfacesForMediumAndHigh() {
        val denied = reminderCapabilityWarnings(
            notificationsEnabled = false,
            fullScreenIntentAllowed = false,
            priority = ReminderPriority.MEDIUM
        )
        assertTrue(denied.notificationsDenied)
        assertTrue(denied.fullScreenIntentDenied)

        val low = reminderCapabilityWarnings(
            notificationsEnabled = true,
            fullScreenIntentAllowed = false,
            priority = ReminderPriority.LOW
        )
        assertFalse(low.notificationsDenied)
        assertFalse(low.fullScreenIntentDenied)

        val clear = reminderCapabilityWarnings(
            notificationsEnabled = true,
            fullScreenIntentAllowed = true,
            priority = ReminderPriority.HIGH
        )
        assertFalse(clear.notificationsDenied)
        assertFalse(clear.fullScreenIntentDenied)
    }

    private fun reminder(
        priority: ReminderPriority,
        soundUri: String? = null,
        isSoundEnabled: Boolean = true,
        isVibrate: Boolean = true
    ) = Reminder(
        id = 7L,
        title = "Pay rent",
        priority = priority,
        soundUri = soundUri,
        isSoundEnabled = isSoundEnabled,
        isVibrate = isVibrate
    )

    private fun ready(
        notificationsEnabled: Boolean = true,
        fullScreenIntentAllowed: Boolean = true,
        inUse: Boolean = false,
        competingRingActive: Boolean = false
    ) = ReminderDeviceState(
        notificationsEnabled = notificationsEnabled,
        fullScreenIntentAllowed = fullScreenIntentAllowed,
        inUse = inUse,
        competingRingActive = competingRingActive
    )
}

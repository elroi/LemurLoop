package com.elroi.lemurloop.domain.reminder

import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset

class ReminderFireHandlerTest {

    private val zone = ZoneOffset.UTC
    private val now = Instant.parse("2026-12-09T12:00:00Z").toEpochMilli()

    @Test
    fun onFired_none_disablesBeforePresenting() = runBlocking {
        val reminder = Reminder(
            id = 1L,
            title = "One shot",
            isEnabled = true,
            priority = ReminderPriority.LOW,
            repeatMode = ReminderRepeatMode.NONE,
            timeOfDay = LocalTime.of(12, 0),
            lastScheduledEpochMillis = now,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L
        )
        val repo = MemoryRepo(listOf(reminder))
        val scheduler = MemoryScheduler()
        val presenter = MemoryPresenter()
        val events = mutableListOf<String>()
        val handler = ReminderFireHandler(
            repository = repo,
            scheduler = object : ReminderScheduler by scheduler {
                override fun cancel(reminderId: Long) {
                    events += "cancel"
                    scheduler.cancel(reminderId)
                }
            },
            presenter = object : ReminderPresenter by presenter {
                override fun presentLow(reminder: Reminder) {
                    events += "present"
                    presenter.presentLow(reminder)
                }
            },
            zoneId = { zone }
        )

        handler.onFired(1L, now)

        assertEquals(listOf("cancel", "present"), events)
        assertFalse(repo.getById(1L)!!.isEnabled)
        assertNull(repo.getById(1L)!!.lastScheduledEpochMillis)
        assertEquals(listOf(1L), presenter.low)
    }

    @Test
    fun onFired_mediumLocked_startsOneShotAndSkipsShade() = runBlocking {
        val reminder = sample(id = 3L, priority = ReminderPriority.MEDIUM, soundUri = "content://custom")
        val repo = MemoryRepo(listOf(reminder))
        val ring = MemoryRing()
        val presenter = MemoryPresenter()
        val handler = handler(
            repo,
            presenter = presenter,
            ring = ring,
            deviceState = locked()
        )

        handler.onFired(3L, now)

        assertTrue(presenter.low.isEmpty())
        assertTrue(presenter.alerts.isEmpty())
        assertEquals(1, ring.started.size)
        val plan = ring.started.single().plan
        assertEquals(ReminderSurface.MEDIUM_BANNER, plan.surface)
        assertEquals(ReminderLaunch.FULL_SCREEN_INTENT, plan.launch)
        assertTrue(plan.startRingService)
        assertFalse(plan.looping)
        assertEquals("content://custom", plan.soundUri)
    }

    @Test
    fun onFired_mediumUnlocked_startsHeadsUpOneShot() = runBlocking {
        val repo = MemoryRepo(listOf(sample(id = 4L, priority = ReminderPriority.MEDIUM)))
        val ring = MemoryRing()
        val handler = handler(repo, ring = ring, deviceState = locked().copy(inUse = true))

        handler.onFired(4L, now)

        assertEquals(ReminderLaunch.HEADS_UP_TAP, ring.started.single().plan.launch)
        assertEquals(ReminderSurface.MEDIUM_BANNER, ring.started.single().plan.surface)
    }

    @Test
    fun onFired_highLocked_startsFullscreenOneShot() = runBlocking {
        val repo = MemoryRepo(listOf(sample(id = 5L, priority = ReminderPriority.HIGH)))
        val ring = MemoryRing()
        val handler = handler(repo, ring = ring, deviceState = locked())

        handler.onFired(5L, now)

        assertEquals(ReminderSurface.HIGH_FULLSCREEN, ring.started.single().plan.surface)
        assertEquals(ReminderLaunch.FULL_SCREEN_INTENT, ring.started.single().plan.launch)
    }

    @Test
    fun onFired_mediumFullScreenIntentDenied_startsHeadsUp() = runBlocking {
        val repo = MemoryRepo(listOf(sample(id = 6L, priority = ReminderPriority.MEDIUM)))
        val ring = MemoryRing()
        val handler = handler(
            repo,
            ring = ring,
            deviceState = locked().copy(fullScreenIntentAllowed = false)
        )

        handler.onFired(6L, now)

        assertEquals(ReminderLaunch.HEADS_UP_TAP, ring.started.single().plan.launch)
    }

    @Test
    fun onFired_competingRing_postsNotificationOnly() = runBlocking {
        val repo = MemoryRepo(listOf(sample(id = 8L, priority = ReminderPriority.HIGH, soundUri = "content://x")))
        val ring = MemoryRing()
        val presenter = MemoryPresenter()
        val handler = handler(
            repo,
            presenter = presenter,
            ring = ring,
            deviceState = locked().copy(competingRingActive = true)
        )

        handler.onFired(8L, now)

        assertTrue(ring.started.isEmpty())
        assertEquals(1, presenter.alerts.size)
        assertEquals(ReminderLaunch.NOTIFICATION_ONLY, presenter.alerts.single().plan.launch)
        assertFalse(presenter.alerts.single().plan.playSound)
        assertFalse(presenter.alerts.single().plan.startRingService)
    }

    @Test
    fun onFired_notificationsDenied_presentsNothing() = runBlocking {
        val repo = MemoryRepo(listOf(sample(id = 9L, priority = ReminderPriority.MEDIUM)))
        val ring = MemoryRing()
        val presenter = MemoryPresenter()
        val handler = handler(
            repo,
            presenter = presenter,
            ring = ring,
            deviceState = locked().copy(notificationsEnabled = false)
        )

        handler.onFired(9L, now)

        assertTrue(presenter.low.isEmpty())
        assertTrue(presenter.alerts.isEmpty())
        assertTrue(ring.started.isEmpty())
    }

    @Test
    fun onFired_mediumSilent_postsVisualWithoutRing() = runBlocking {
        val repo = MemoryRepo(
            listOf(sample(id = 10L, priority = ReminderPriority.MEDIUM, isSoundEnabled = false, isVibrate = false))
        )
        val ring = MemoryRing()
        val presenter = MemoryPresenter()
        val handler = handler(repo, presenter = presenter, ring = ring, deviceState = locked())

        handler.onFired(10L, now)

        assertTrue(ring.started.isEmpty())
        assertEquals(ReminderLaunch.FULL_SCREEN_INTENT, presenter.alerts.single().plan.launch)
        assertFalse(presenter.alerts.single().plan.startRingService)
    }

    @Test
    fun onFired_reschedulesBeforeStartingRing() = runBlocking {
        val reminder = sample(
            id = 11L,
            priority = ReminderPriority.MEDIUM,
            repeatMode = ReminderRepeatMode.WEEKLY,
            daysOfWeek = listOf(3)
        )
        val repo = MemoryRepo(listOf(reminder))
        val scheduler = MemoryScheduler()
        val ring = MemoryRing()
        val events = mutableListOf<String>()
        val handler = ReminderFireHandler(
            repository = repo,
            scheduler = object : ReminderScheduler by scheduler {
                override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) {
                    events += "schedule"
                    scheduler.schedule(reminderId, triggerAtEpochMillis)
                }
            },
            presenter = MemoryPresenter(),
            ring = object : ReminderRing by ring {
                override fun start(reminderId: Long, plan: ReminderAlertPlan) {
                    events += "start"
                    ring.start(reminderId, plan)
                }
            },
            deviceState = { locked() },
            zoneId = { zone }
        )

        handler.onFired(11L, now)

        assertEquals(listOf("schedule", "start"), events)
    }

    @Test
    fun onFired_weekly_reschedulesNextBeforePresenting() = runBlocking {
        val reminder = Reminder(
            id = 2L,
            title = "Weekly",
            isEnabled = true,
            priority = ReminderPriority.LOW,
            repeatMode = ReminderRepeatMode.WEEKLY,
            timeOfDay = LocalTime.of(12, 0),
            daysOfWeek = listOf(3), // Wednesday
            lastScheduledEpochMillis = now,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L
        )
        val repo = MemoryRepo(listOf(reminder))
        val scheduler = MemoryScheduler()
        val presenter = MemoryPresenter()
        val events = mutableListOf<String>()
        val handler = ReminderFireHandler(
            repository = repo,
            scheduler = object : ReminderScheduler by scheduler {
                override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) {
                    events += "schedule"
                    scheduler.schedule(reminderId, triggerAtEpochMillis)
                }
            },
            presenter = object : ReminderPresenter by presenter {
                override fun presentLow(reminder: Reminder) {
                    events += "present"
                    presenter.presentLow(reminder)
                }
            },
            zoneId = { zone }
        )

        handler.onFired(2L, now)

        assertEquals(listOf("schedule", "present"), events)
        assertTrue(repo.getById(2L)!!.isEnabled)
        assertEquals(1, scheduler.scheduled.size)
        assertEquals(scheduler.scheduled[0].triggerAtEpochMillis, repo.getById(2L)!!.lastScheduledEpochMillis)
    }

    @Test
    fun onFired_missingRow_isNoOp() = runBlocking {
        val repo = MemoryRepo(emptyList())
        val scheduler = MemoryScheduler()
        val presenter = MemoryPresenter()
        ReminderFireHandler(repo, scheduler, presenter, zoneId = { zone }).onFired(99L, now)
        assertTrue(scheduler.scheduled.isEmpty())
        assertTrue(presenter.low.isEmpty())
    }

    private class MemoryRepo(seed: List<Reminder>) : ReminderRepository {
        private val rows = seed.associateBy { it.id }.toMutableMap()
        override fun observeAll(): Flow<List<Reminder>> = flowOf(rows.values.toList())
        override suspend fun getAll(): List<Reminder> = rows.values.toList()
        override suspend fun getById(id: Long): Reminder? = rows[id]
        override suspend fun upsert(reminder: Reminder): Long {
            rows[reminder.id] = reminder
            return reminder.id
        }
        override suspend fun delete(id: Long) { rows.remove(id) }
        override suspend fun deleteAll() { rows.clear() }
        override suspend fun count(): Int = rows.size
    }

    private class MemoryScheduler : ReminderScheduler {
        data class Scheduled(val reminderId: Long, val triggerAtEpochMillis: Long)
        val scheduled = mutableListOf<Scheduled>()
        val cancelled = mutableListOf<Long>()
        override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) {
            scheduled += Scheduled(reminderId, triggerAtEpochMillis)
        }
        override fun cancel(reminderId: Long) {
            cancelled += reminderId
        }
    }

    private fun sample(
        id: Long,
        priority: ReminderPriority,
        soundUri: String? = null,
        isSoundEnabled: Boolean = true,
        isVibrate: Boolean = true,
        repeatMode: ReminderRepeatMode = ReminderRepeatMode.NONE,
        daysOfWeek: List<Int> = emptyList()
    ) = Reminder(
        id = id,
        title = "Reminder $id",
        isEnabled = true,
        priority = priority,
        soundUri = soundUri,
        isSoundEnabled = isSoundEnabled,
        isVibrate = isVibrate,
        repeatMode = repeatMode,
        timeOfDay = LocalTime.of(12, 0),
        daysOfWeek = daysOfWeek,
        lastScheduledEpochMillis = now,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L
    )

    private fun locked() = ReminderDeviceState(
        notificationsEnabled = true,
        inUse = false,
        fullScreenIntentAllowed = true,
        competingRingActive = false
    )

    private fun handler(
        repo: MemoryRepo,
        presenter: MemoryPresenter = MemoryPresenter(),
        ring: ReminderRing = MemoryRing(),
        scheduler: ReminderScheduler = MemoryScheduler(),
        deviceState: ReminderDeviceState
    ) = ReminderFireHandler(
        repository = repo,
        scheduler = scheduler,
        presenter = presenter,
        ring = ring,
        deviceState = { deviceState },
        zoneId = { zone }
    )

    private class MemoryPresenter : ReminderPresenter {
        val low = mutableListOf<Long>()
        val missed = mutableListOf<Long>()
        val alerts = mutableListOf<Alert>()
        data class Alert(val id: Long, val plan: ReminderAlertPlan)
        override fun presentLow(reminder: Reminder) { low += reminder.id }
        override fun presentQuietMissed(reminder: Reminder) { missed += reminder.id }
        override fun presentAlert(reminder: Reminder, plan: ReminderAlertPlan) {
            alerts += Alert(reminder.id, plan)
        }
        override fun cancelShade(reminderId: Long) = Unit
        override fun cancelMissed(reminderId: Long) = Unit
        override fun cancelAlert(reminderId: Long) = Unit
    }

    private class MemoryRing : ReminderRing {
        data class Started(val reminderId: Long, val plan: ReminderAlertPlan)
        val started = mutableListOf<Started>()
        val stopped = mutableListOf<Long>()
        override fun start(reminderId: Long, plan: ReminderAlertPlan) {
            started += Started(reminderId, plan)
        }
        override fun stop(reminderId: Long) {
            stopped += reminderId
        }
    }
}

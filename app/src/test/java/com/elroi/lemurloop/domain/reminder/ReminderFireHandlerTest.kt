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
        ReminderFireHandler(repo, scheduler, presenter, { zone }).onFired(99L, now)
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

    private class MemoryPresenter : ReminderPresenter {
        val low = mutableListOf<Long>()
        val missed = mutableListOf<Long>()
        override fun presentLow(reminder: Reminder) { low += reminder.id }
        override fun presentQuietMissed(reminder: Reminder) { missed += reminder.id }
        override fun cancelShade(reminderId: Long) = Unit
        override fun cancelMissed(reminderId: Long) = Unit
    }
}

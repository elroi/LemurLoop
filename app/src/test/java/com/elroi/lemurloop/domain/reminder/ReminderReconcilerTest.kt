package com.elroi.lemurloop.domain.reminder

import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset

class ReminderReconcilerTest {

    private val zone = ZoneOffset.UTC
    private val now = Instant.parse("2026-12-09T12:00:00Z").toEpochMilli()

    @Test
    fun reconcile_appliesScheduleDisablePresentAndMissed_withoutRingService() = runBlocking {
        val future = Reminder(
            id = 1L,
            title = "Future",
            isEnabled = true,
            timeOfDay = LocalTime.of(15, 0),
            lastScheduledEpochMillis = now + 60_000L,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L
        )
        val missedNone = Reminder(
            id = 2L,
            title = "Missed",
            isEnabled = true,
            repeatMode = ReminderRepeatMode.NONE,
            timeOfDay = LocalTime.of(11, 0),
            lastScheduledEpochMillis = now - 120_000L,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L
        )
        val repo = MemoryRepo(listOf(future, missedNone))
        val scheduler = MemoryScheduler()
        val presenter = MemoryPresenter()

        ReminderReconciler(repo, scheduler, presenter, { zone }).reconcile(now)

        assertEquals(listOf(MemoryScheduler.Scheduled(1L, now + 60_000L)), scheduler.scheduled)
        assertTrue(scheduler.cancelled.contains(2L))
        assertEquals(listOf(2L), presenter.missed)
        assertTrue(presenter.low.isEmpty())
        assertFalse(repo.getById(2L)!!.isEnabled)
    }

    @Test
    fun reconcile_rowFailure_doesNotAbortOtherRows() = runBlocking {
        val ok = Reminder(
            id = 1L,
            title = "Ok",
            isEnabled = true,
            timeOfDay = LocalTime.of(15, 0),
            lastScheduledEpochMillis = now + 10_000L,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L
        )
        val bad = Reminder(
            id = 2L,
            title = "Bad",
            isEnabled = true,
            timeOfDay = LocalTime.of(16, 0),
            lastScheduledEpochMillis = now + 20_000L,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L
        )
        val repo = MemoryRepo(listOf(ok, bad))
        val errors = mutableListOf<Long>()
        val scheduler = object : ReminderScheduler {
            override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) {
                if (reminderId == 2L) throw IllegalStateException("boom")
            }
            override fun cancel(reminderId: Long) = Unit
        }

        ReminderReconciler(
            repository = repo,
            scheduler = scheduler,
            presenter = MemoryPresenter(),
            zoneId = { zone },
            onRowError = { id, _ -> errors += id }
        ).reconcile(now)

        assertEquals(listOf(2L), errors)
        assertEquals(now + 10_000L, repo.getById(1L)!!.lastScheduledEpochMillis)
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
        override fun presentAlert(reminder: Reminder, plan: com.elroi.lemurloop.domain.reminder.ReminderAlertPlan) = Unit
        override fun cancelShade(reminderId: Long) = Unit
        override fun cancelMissed(reminderId: Long) = Unit
        override fun cancelAlert(reminderId: Long) = Unit
    }
}

package com.elroi.lemurloop.domain.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset

class ReminderReconcilePlanTest {

    private val zone = ZoneOffset.UTC
    private val now = Instant.parse("2026-12-09T12:00:00Z")

    @Test
    fun reconcile_disabled_cancelsAndDoesNotSchedule() {
        val reminder = base(id = 1L).copy(isEnabled = false, lastScheduledEpochMillis = now.toEpochMilli() + 60_000L)
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)

        assertEquals(listOf(1L), plan.cancel)
        assertTrue(plan.schedule.isEmpty())
        assertTrue(plan.presentNow.isEmpty())
        assertTrue(plan.quietMissed.isEmpty())
        assertTrue(plan.disable.isEmpty())
        assertFalse(plan.startsRingService)
    }

    @Test
    fun reconcile_futureScheduled_rearmsAtLastScheduled() {
        val trigger = now.plusSeconds(300).toEpochMilli()
        val reminder = base(id = 2L).copy(lastScheduledEpochMillis = trigger)
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)

        assertEquals(listOf(ReminderScheduleAt(2L, trigger)), plan.schedule)
        assertTrue(plan.cancel.isEmpty())
        assertTrue(plan.presentNow.isEmpty())
        assertTrue(plan.quietMissed.isEmpty())
    }

    @Test
    fun reconcile_calendarWeekly_overdue_skipsToNextFutureSlot() {
        // Tuesday 10:00 was scheduled; now Wednesday 12:00 → skip to next Tuesday 10:00.
        val lastDue = Instant.parse("2026-12-08T10:00:00Z") // Tuesday
        val reminder = base(id = 3L).copy(
            repeatMode = ReminderRepeatMode.WEEKLY,
            timeOfDay = LocalTime.of(10, 0),
            daysOfWeek = listOf(2), // Tuesday
            lastScheduledEpochMillis = lastDue.toEpochMilli()
        )
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)

        val next = ReminderOccurrenceCalculator.calculateNextOccurrence(reminder, now, zone)!!
        assertEquals(listOf(ReminderScheduleAt(3L, next.toEpochMilli())), plan.schedule)
        assertTrue(plan.presentNow.isEmpty())
        assertTrue(plan.quietMissed.isEmpty())
        assertTrue(plan.disable.isEmpty())
    }

    @Test
    fun reconcile_none_overdueWithin60s_presentsNowAndDisables() {
        val due = now.minusSeconds(30)
        val reminder = base(id = 4L).copy(
            repeatMode = ReminderRepeatMode.NONE,
            timeOfDay = LocalTime.of(11, 59, 30),
            lastScheduledEpochMillis = due.toEpochMilli()
        )
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)

        assertEquals(listOf(4L), plan.presentNow)
        assertEquals(listOf(4L), plan.disable)
        assertEquals(listOf(4L), plan.cancel)
        assertTrue(plan.schedule.isEmpty())
        assertTrue(plan.quietMissed.isEmpty())
    }

    @Test
    fun reconcile_none_overdueMoreThan60s_quietMissedAndDisables() {
        val due = now.minusSeconds(120)
        val reminder = base(id = 5L).copy(
            repeatMode = ReminderRepeatMode.NONE,
            timeOfDay = LocalTime.of(11, 58),
            lastScheduledEpochMillis = due.toEpochMilli()
        )
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)

        assertEquals(listOf(5L), plan.quietMissed)
        assertEquals(listOf(5L), plan.disable)
        assertEquals(listOf(5L), plan.cancel)
        assertTrue(plan.presentNow.isEmpty())
        assertTrue(plan.schedule.isEmpty())
    }

    @Test
    fun reconcile_everyNHours_overdueMoreThan60s_quietMissedThenSchedulesNext() {
        val anchor = Instant.parse("2026-12-09T08:00:00Z")
        val due = Instant.parse("2026-12-09T10:00:00Z") // 2h after anchor; now is 12:00 → 2h late
        val reminder = base(id = 6L).copy(
            repeatMode = ReminderRepeatMode.EVERY_N_HOURS,
            timeOfDay = LocalTime.of(8, 0),
            intervalHours = 2,
            nHoursAnchorEpochMillis = anchor.toEpochMilli(),
            lastScheduledEpochMillis = due.toEpochMilli()
        )
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)

        assertEquals(listOf(6L), plan.quietMissed)
        assertTrue(plan.disable.isEmpty())
        val next = ReminderOccurrenceCalculator.calculateNextOccurrence(reminder, now, zone)!!
        assertEquals(listOf(ReminderScheduleAt(6L, next.toEpochMilli())), plan.schedule)
        assertTrue(plan.presentNow.isEmpty())
    }

    @Test
    fun reconcile_everyNHours_overdueWithin60s_presentsNowThenSchedulesNext() {
        val due = now.minusSeconds(45)
        val reminder = base(id = 7L).copy(
            repeatMode = ReminderRepeatMode.EVERY_N_HOURS,
            timeOfDay = LocalTime.of(11, 59, 15),
            intervalHours = 1,
            nHoursAnchorEpochMillis = Instant.parse("2026-12-09T09:59:15Z").toEpochMilli(),
            lastScheduledEpochMillis = due.toEpochMilli()
        )
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)

        assertEquals(listOf(7L), plan.presentNow)
        val next = ReminderOccurrenceCalculator.calculateNextOccurrence(reminder, now, zone)!!
        assertEquals(listOf(ReminderScheduleAt(7L, next.toEpochMilli())), plan.schedule)
        assertTrue(plan.quietMissed.isEmpty())
        assertTrue(plan.disable.isEmpty())
    }

    @Test
    fun reconcile_enabledWithNoLastScheduled_armsNextOccurrence() {
        val reminder = base(id = 8L).copy(
            timeOfDay = LocalTime.of(15, 0),
            lastScheduledEpochMillis = null
        )
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)
        val next = ReminderOccurrenceCalculator.calculateNextOccurrence(reminder, now, zone)!!

        assertEquals(listOf(ReminderScheduleAt(8L, next.toEpochMilli())), plan.schedule)
        assertTrue(plan.cancel.isEmpty())
    }

    @Test
    fun reconcile_pastActiveTillWithNoNext_disablesAndCancels() {
        val reminder = base(id = 9L).copy(
            timeOfDay = LocalTime.of(15, 0),
            activeTillEpochMillis = now.minusSeconds(3600).toEpochMilli(),
            lastScheduledEpochMillis = null
        )
        val plan = ReminderReconcilePlan.reconcile(listOf(reminder), now, zone)

        assertEquals(listOf(9L), plan.disable)
        assertEquals(listOf(9L), plan.cancel)
        assertTrue(plan.schedule.isEmpty())
    }

    @Test
    fun reconcile_planNeverStartsRingService() {
        val plan = ReminderReconcilePlan.reconcile(emptyList(), now, zone)
        assertFalse(plan.startsRingService)
    }

    private fun base(id: Long) = Reminder(
        id = id,
        title = "R$id",
        isEnabled = true,
        priority = ReminderPriority.LOW,
        repeatMode = ReminderRepeatMode.NONE,
        timeOfDay = LocalTime.of(15, 0),
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L
    )
}

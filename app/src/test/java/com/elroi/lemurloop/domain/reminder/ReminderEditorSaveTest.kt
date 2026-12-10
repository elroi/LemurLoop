package com.elroi.lemurloop.domain.reminder

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderEditorSaveTest {

    private val utc = ZoneOffset.UTC
    private val now = Instant.parse("2026-06-20T12:00:00Z").toEpochMilli()

    @Test
    fun prepare_weeklyMode_clearsModeIrrelevantFields() {
        val draft = base().copy(
            repeatMode = ReminderRepeatMode.WEEKLY,
            timeOfDay = LocalTime.of(8, 0),
            daysOfWeek = listOf(3, 1, 1),
            dayOfMonth = 31,
            monthOfYear = 2,
            intervalHours = 4,
            nHoursAnchorEpochMillis = 1L,
            dailyTimes = listOf(LocalTime.of(10, 0)),
            title = "  Pills  ",
        )

        val saved = ReminderEditorSave.prepare(draft, now, utc)

        assertEquals("Pills", saved.title)
        assertEquals(listOf(1, 3), saved.daysOfWeek)
        assertEquals(LocalTime.of(8, 0), saved.timeOfDay)
        assertNull(saved.dayOfMonth)
        assertNull(saved.monthOfYear)
        assertNull(saved.intervalHours)
        assertNull(saved.nHoursAnchorEpochMillis)
        assertEquals(emptyList<LocalTime>(), saved.dailyTimes)
    }

    @Test
    fun prepare_everyNHoursWithActiveFrom_resetsAnchorToThatDateAtTime() {
        val activeFrom = Instant.parse("2026-06-15T00:00:00Z").toEpochMilli()
        val draft = base().copy(
            repeatMode = ReminderRepeatMode.EVERY_N_HOURS,
            timeOfDay = LocalTime.of(9, 30),
            intervalHours = 6,
            activeFromEpochMillis = activeFrom,
            daysOfWeek = listOf(1),
            dayOfMonth = 4,
            nHoursAnchorEpochMillis = 99L,
            dailyTimes = listOf(LocalTime.NOON),
        )

        val saved = ReminderEditorSave.prepare(draft, now, utc)

        assertEquals(
            Instant.parse("2026-06-15T09:30:00Z").toEpochMilli(),
            saved.nHoursAnchorEpochMillis,
        )
        assertEquals(6, saved.intervalHours)
        assertEquals(emptyList<Int>(), saved.daysOfWeek)
        assertNull(saved.dayOfMonth)
        assertEquals(emptyList<LocalTime>(), saved.dailyTimes)
    }

    @Test
    fun prepare_everyNHoursWithoutActiveFrom_resetsAnchorToSaveDateAtTime() {
        val draft = base().copy(
            repeatMode = ReminderRepeatMode.EVERY_N_HOURS,
            timeOfDay = LocalTime.of(9, 30),
            intervalHours = 2,
            activeFromEpochMillis = null,
            nHoursAnchorEpochMillis = 99L,
        )

        val saved = ReminderEditorSave.prepare(draft, now, utc)

        assertEquals(
            Instant.parse("2026-06-20T09:30:00Z").toEpochMilli(),
            saved.nHoursAnchorEpochMillis,
        )
    }

    @Test
    fun prepare_severalTimesADay_clearsTimeOfDayAndSortsDailyTimes() {
        val draft = base().copy(
            repeatMode = ReminderRepeatMode.SEVERAL_TIMES_A_DAY,
            timeOfDay = LocalTime.of(8, 0),
            daysOfWeek = listOf(1, 2),
            dayOfMonth = 3,
            monthOfYear = 4,
            intervalHours = 5,
            nHoursAnchorEpochMillis = 6L,
            dailyTimes = listOf(LocalTime.of(18, 0), LocalTime.of(9, 0), LocalTime.of(9, 0)),
        )

        val saved = ReminderEditorSave.prepare(draft, now, utc)

        assertNull(saved.timeOfDay)
        assertEquals(listOf(LocalTime.of(9, 0), LocalTime.of(18, 0)), saved.dailyTimes)
        assertEquals(emptyList<Int>(), saved.daysOfWeek)
        assertNull(saved.dayOfMonth)
        assertNull(saved.monthOfYear)
        assertNull(saved.intervalHours)
        assertNull(saved.nHoursAnchorEpochMillis)
    }

    @Test
    fun endOfDay_includesSameDayMorning() {
        val zone = ZoneId.of("Asia/Jerusalem")
        val date = LocalDate.of(2026, 6, 15)
        val till = ReminderActiveWindow.endOfDay(date, zone)
        val morning = LocalDateTime.of(date, LocalTime.of(9, 0)).atZone(zone).toInstant()

        assertTrue(morning.toEpochMilli() <= till)
        assertEquals(date, ReminderActiveWindow.localDateOf(till, zone))
        assertTrue(ReminderActiveWindow.startOfDay(date, zone) <= morning.toEpochMilli())
    }

    @Test
    fun datePickerUtcMillis_readsTheUtcCalendarDate() {
        val utcMidnight = Instant.parse("2026-06-15T00:00:00Z").toEpochMilli()

        assertEquals(
            LocalDate.of(2026, 6, 15),
            ReminderActiveWindow.datePickerUtcMillisToLocalDate(utcMidnight),
        )
    }

    private fun base() = Reminder(title = "Reminder")
}

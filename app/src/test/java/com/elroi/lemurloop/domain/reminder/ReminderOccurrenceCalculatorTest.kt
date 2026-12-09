package com.elroi.lemurloop.domain.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class ReminderOccurrenceCalculatorTest {

    private val zone: ZoneId = ZoneId.of("UTC")

    @Test
    fun calculateNextOccurrence_tableDriven_matchesScheduleSemantics() {
        data class Case(
            val name: String,
            val reminder: Reminder,
            val now: Instant,
            val expected: Instant?
        )

        val cases = listOf(
            // NONE: today still future
            Case(
                name = "none_todayFuture",
                reminder = base(repeatMode = ReminderRepeatMode.NONE, timeOfDay = LocalTime.of(15, 0)),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2026, 3, 10, 15, 0)
            ),
            // NONE: today's time passed → tomorrow
            Case(
                name = "none_tomorrowWhenPassed",
                reminder = base(repeatMode = ReminderRepeatMode.NONE, timeOfDay = LocalTime.of(8, 0)),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2026, 3, 11, 8, 0)
            ),
            // NONE: missing time → null
            Case(
                name = "none_missingTime_null",
                reminder = base(repeatMode = ReminderRepeatMode.NONE, timeOfDay = null),
                now = instant(2026, 3, 10, 9, 0),
                expected = null
            ),
            // NONE: strictly after now (exact now does not fire)
            Case(
                name = "none_exactNow_skipsToTomorrow",
                reminder = base(repeatMode = ReminderRepeatMode.NONE, timeOfDay = LocalTime.of(9, 0)),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2026, 3, 11, 9, 0)
            ),
            // WEEKLY: next matching weekday
            Case(
                name = "weekly_nextWednesday",
                // 2026-03-10 is Tuesday
                reminder = base(
                    repeatMode = ReminderRepeatMode.WEEKLY,
                    timeOfDay = LocalTime.of(7, 30),
                    daysOfWeek = listOf(3) // Wednesday
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2026, 3, 11, 7, 30)
            ),
            // WEEKLY: empty days → null
            Case(
                name = "weekly_emptyDays_null",
                reminder = base(
                    repeatMode = ReminderRepeatMode.WEEKLY,
                    timeOfDay = LocalTime.of(7, 0),
                    daysOfWeek = emptyList()
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = null
            ),
            // MONTHLY: skip Feb 31 → March 31
            Case(
                name = "monthly_skipInvalidFeb31",
                reminder = base(
                    repeatMode = ReminderRepeatMode.MONTHLY,
                    timeOfDay = LocalTime.of(10, 0),
                    dayOfMonth = 31
                ),
                now = instant(2026, 2, 1, 0, 0),
                expected = instant(2026, 3, 31, 10, 0)
            ),
            // MONTHLY: same month still future
            Case(
                name = "monthly_sameMonthFuture",
                reminder = base(
                    repeatMode = ReminderRepeatMode.MONTHLY,
                    timeOfDay = LocalTime.of(10, 0),
                    dayOfMonth = 15
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2026, 3, 15, 10, 0)
            ),
            // ANNUAL: skip non-leap Feb 29
            Case(
                name = "annual_skipNonLeapFeb29",
                reminder = base(
                    repeatMode = ReminderRepeatMode.ANNUAL,
                    timeOfDay = LocalTime.of(6, 0),
                    dayOfMonth = 29,
                    monthOfYear = 2
                ),
                now = instant(2025, 3, 1, 0, 0), // after 2024 leap; next leap 2028
                expected = instant(2028, 2, 29, 6, 0)
            ),
            // ANNUAL: normal next year
            Case(
                name = "annual_nextYearWhenPassed",
                reminder = base(
                    repeatMode = ReminderRepeatMode.ANNUAL,
                    timeOfDay = LocalTime.of(8, 0),
                    dayOfMonth = 1,
                    monthOfYear = 1
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2027, 1, 1, 8, 0)
            ),
            // EVERY_N_HOURS: next slot from anchor
            Case(
                name = "everyNHours_nextSlot",
                reminder = base(
                    repeatMode = ReminderRepeatMode.EVERY_N_HOURS,
                    timeOfDay = LocalTime.of(9, 0),
                    intervalHours = 4,
                    nHoursAnchorEpochMillis = instant(2026, 3, 10, 9, 0).toEpochMilli()
                ),
                now = instant(2026, 3, 10, 10, 0),
                expected = instant(2026, 3, 10, 13, 0)
            ),
            // EVERY_N_HOURS: missing anchor → null
            Case(
                name = "everyNHours_missingAnchor_null",
                reminder = base(
                    repeatMode = ReminderRepeatMode.EVERY_N_HOURS,
                    intervalHours = 4,
                    nHoursAnchorEpochMillis = null
                ),
                now = instant(2026, 3, 10, 10, 0),
                expected = null
            ),
            // EVERY_N_HOURS: interval out of range → null
            Case(
                name = "everyNHours_intervalOutOfRange_null",
                reminder = base(
                    repeatMode = ReminderRepeatMode.EVERY_N_HOURS,
                    intervalHours = 0,
                    nHoursAnchorEpochMillis = instant(2026, 3, 10, 9, 0).toEpochMilli()
                ),
                now = instant(2026, 3, 10, 10, 0),
                expected = null
            ),
            // SEVERAL_TIMES_A_DAY: later today
            Case(
                name = "severalTimes_laterToday",
                reminder = base(
                    repeatMode = ReminderRepeatMode.SEVERAL_TIMES_A_DAY,
                    dailyTimes = listOf(LocalTime.of(8, 0), LocalTime.of(12, 0), LocalTime.of(18, 0))
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2026, 3, 10, 12, 0)
            ),
            // SEVERAL_TIMES_A_DAY: roll to tomorrow first time
            Case(
                name = "severalTimes_tomorrowWhenAllPassed",
                reminder = base(
                    repeatMode = ReminderRepeatMode.SEVERAL_TIMES_A_DAY,
                    dailyTimes = listOf(LocalTime.of(8, 0), LocalTime.of(12, 0))
                ),
                now = instant(2026, 3, 10, 13, 0),
                expected = instant(2026, 3, 11, 8, 0)
            ),
            // SEVERAL_TIMES_A_DAY: empty → null
            Case(
                name = "severalTimes_empty_null",
                reminder = base(
                    repeatMode = ReminderRepeatMode.SEVERAL_TIMES_A_DAY,
                    dailyTimes = emptyList()
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = null
            ),
            // activeTill inclusive at exact boundary
            Case(
                name = "activeTill_inclusiveExact",
                reminder = base(
                    repeatMode = ReminderRepeatMode.NONE,
                    timeOfDay = LocalTime.of(15, 0),
                    activeTillEpochMillis = instant(2026, 3, 10, 15, 0).toEpochMilli()
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2026, 3, 10, 15, 0)
            ),
            // past activeTill → null
            Case(
                name = "activeTill_past_null",
                reminder = base(
                    repeatMode = ReminderRepeatMode.NONE,
                    timeOfDay = LocalTime.of(15, 0),
                    activeTillEpochMillis = instant(2026, 3, 9, 23, 59).toEpochMilli()
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = null
            ),
            // activeFrom pushes first fire forward
            Case(
                name = "activeFrom_pushesForward",
                reminder = base(
                    repeatMode = ReminderRepeatMode.NONE,
                    timeOfDay = LocalTime.of(8, 0),
                    activeFromEpochMillis = instant(2026, 3, 12, 0, 0).toEpochMilli()
                ),
                now = instant(2026, 3, 10, 9, 0),
                expected = instant(2026, 3, 12, 8, 0)
            )
        )

        for (case in cases) {
            val actual = ReminderOccurrenceCalculator.calculateNextOccurrence(
                reminder = case.reminder,
                now = case.now,
                zone = zone
            )
            assertEquals(case.name, case.expected, actual)
        }
    }

    @Test
    fun calculateNextOccurrence_weeklyIgnoresDayOfMonth() {
        val reminder = base(
            repeatMode = ReminderRepeatMode.WEEKLY,
            timeOfDay = LocalTime.of(7, 0),
            daysOfWeek = listOf(2), // Tuesday — now is Tuesday 2026-03-10 but time passed
            dayOfMonth = 1 // must be ignored
        )
        val actual = ReminderOccurrenceCalculator.calculateNextOccurrence(
            reminder = reminder,
            now = instant(2026, 3, 10, 9, 0),
            zone = zone
        )
        assertEquals(instant(2026, 3, 17, 7, 0), actual)
    }

    private fun base(
        repeatMode: ReminderRepeatMode,
        timeOfDay: LocalTime? = LocalTime.of(9, 0),
        daysOfWeek: List<Int> = emptyList(),
        dayOfMonth: Int? = null,
        monthOfYear: Int? = null,
        intervalHours: Int? = null,
        nHoursAnchorEpochMillis: Long? = null,
        dailyTimes: List<LocalTime> = emptyList(),
        activeFromEpochMillis: Long? = null,
        activeTillEpochMillis: Long? = null
    ) = Reminder(
        id = 1L,
        title = "t",
        repeatMode = repeatMode,
        timeOfDay = timeOfDay,
        daysOfWeek = daysOfWeek,
        dayOfMonth = dayOfMonth,
        monthOfYear = monthOfYear,
        intervalHours = intervalHours,
        nHoursAnchorEpochMillis = nHoursAnchorEpochMillis,
        dailyTimes = dailyTimes,
        activeFromEpochMillis = activeFromEpochMillis,
        activeTillEpochMillis = activeTillEpochMillis
    )

    private fun instant(year: Int, month: Int, day: Int, hour: Int, minute: Int): Instant {
        return LocalDateTime.of(LocalDate.of(year, month, day), LocalTime.of(hour, minute))
            .atZone(zone)
            .toInstant()
    }
}

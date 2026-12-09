package com.elroi.lemurloop.domain.reminder

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

/**
 * Pure next-fire calculator. Occurrences are strictly after [now].
 * Returns null when nothing can be scheduled inside the active window.
 */
object ReminderOccurrenceCalculator {

    private const val MAX_DAY_SCAN = 400
    private const val MAX_MONTH_SCAN = 48
    private const val MAX_YEAR_SCAN = 8

    fun calculateNextOccurrence(
        reminder: Reminder,
        now: Instant,
        zone: ZoneId = ZoneId.systemDefault()
    ): Instant? {
        val from = reminder.activeFromEpochMillis?.let(Instant::ofEpochMilli)
        val till = reminder.activeTillEpochMillis?.let(Instant::ofEpochMilli)
        var cursor = now
        for (i in 0 until MAX_DAY_SCAN) {
            val candidate = nextRaw(reminder, cursor, zone) ?: return null
            if (from != null && candidate < from) {
                // Search as if "now" is just before the window so the first in-window slot wins.
                cursor = from.minusMillis(1)
                continue
            }
            if (till != null && candidate > till) return null
            return candidate
        }
        return null
    }

    private fun nextRaw(reminder: Reminder, now: Instant, zone: ZoneId): Instant? {
        return when (reminder.repeatMode) {
            ReminderRepeatMode.NONE -> nextNone(reminder, now, zone)
            ReminderRepeatMode.WEEKLY -> nextWeekly(reminder, now, zone)
            ReminderRepeatMode.MONTHLY -> nextMonthly(reminder, now, zone)
            ReminderRepeatMode.ANNUAL -> nextAnnual(reminder, now, zone)
            ReminderRepeatMode.EVERY_N_HOURS -> nextEveryNHours(reminder, now)
            ReminderRepeatMode.SEVERAL_TIMES_A_DAY -> nextSeveralTimes(reminder, now, zone)
        }
    }

    private fun nextNone(reminder: Reminder, now: Instant, zone: ZoneId): Instant? {
        val time = reminder.timeOfDay ?: return null
        return nextDailyAtTime(time, now, zone, dayLimit = MAX_DAY_SCAN)
    }

    private fun nextWeekly(reminder: Reminder, now: Instant, zone: ZoneId): Instant? {
        val time = reminder.timeOfDay ?: return null
        val days = reminder.daysOfWeek.filter { it in 1..7 }.toSet()
        if (days.isEmpty()) return null
        var date = LocalDate.ofInstant(now, zone)
        repeat(MAX_DAY_SCAN) {
            if (date.dayOfWeek.value in days) {
                val candidate = at(date, time, zone)
                if (candidate > now) return candidate
            }
            date = date.plusDays(1)
        }
        return null
    }

    private fun nextMonthly(reminder: Reminder, now: Instant, zone: ZoneId): Instant? {
        val time = reminder.timeOfDay ?: return null
        val dayOfMonth = reminder.dayOfMonth ?: return null
        if (dayOfMonth !in 1..31) return null
        var yearMonth = YearMonth.from(LocalDate.ofInstant(now, zone))
        repeat(MAX_MONTH_SCAN) {
            val length = yearMonth.lengthOfMonth()
            if (dayOfMonth <= length) {
                val candidate = at(yearMonth.atDay(dayOfMonth), time, zone)
                if (candidate > now) return candidate
            }
            yearMonth = yearMonth.plusMonths(1)
        }
        return null
    }

    private fun nextAnnual(reminder: Reminder, now: Instant, zone: ZoneId): Instant? {
        val time = reminder.timeOfDay ?: return null
        val dayOfMonth = reminder.dayOfMonth ?: return null
        val month = reminder.monthOfYear ?: return null
        if (dayOfMonth !in 1..31 || month !in 1..12) return null
        var year = LocalDate.ofInstant(now, zone).year
        repeat(MAX_YEAR_SCAN) {
            val yearMonth = YearMonth.of(year, month)
            if (dayOfMonth <= yearMonth.lengthOfMonth()) {
                val candidate = at(yearMonth.atDay(dayOfMonth), time, zone)
                if (candidate > now) return candidate
            }
            year += 1
        }
        return null
    }

    private fun nextEveryNHours(reminder: Reminder, now: Instant): Instant? {
        val intervalHours = reminder.intervalHours ?: return null
        if (intervalHours !in 1..24) return null
        val anchorMillis = reminder.nHoursAnchorEpochMillis ?: return null
        val intervalMillis = intervalHours * 3_600_000L
        val nowMillis = now.toEpochMilli()
        if (anchorMillis > nowMillis) return Instant.ofEpochMilli(anchorMillis)
        val steps = (nowMillis - anchorMillis) / intervalMillis + 1
        return Instant.ofEpochMilli(anchorMillis + steps * intervalMillis)
    }

    private fun nextSeveralTimes(reminder: Reminder, now: Instant, zone: ZoneId): Instant? {
        val times = reminder.dailyTimes.distinct().sorted()
        if (times.isEmpty()) return null
        var date = LocalDate.ofInstant(now, zone)
        repeat(MAX_DAY_SCAN) {
            for (time in times) {
                val candidate = at(date, time, zone)
                if (candidate > now) return candidate
            }
            date = date.plusDays(1)
        }
        return null
    }

    private fun nextDailyAtTime(
        time: LocalTime,
        now: Instant,
        zone: ZoneId,
        dayLimit: Int
    ): Instant? {
        var date = LocalDate.ofInstant(now, zone)
        repeat(dayLimit) {
            val candidate = at(date, time, zone)
            if (candidate > now) return candidate
            date = date.plusDays(1)
        }
        return null
    }

    private fun at(date: LocalDate, time: LocalTime, zone: ZoneId): Instant {
        return LocalDateTime.of(date, time).atZone(zone).toInstant()
    }
}

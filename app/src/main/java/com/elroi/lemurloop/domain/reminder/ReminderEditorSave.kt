package com.elroi.lemurloop.domain.reminder

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Editor save shape. Clears repeat fields the current mode does not use, and
 * resets the every-N-hours anchor. The occurrence calculator still ignores
 * leftover fields; this is what gets stored.
 */
object ReminderEditorSave {
    fun prepare(reminder: Reminder, nowEpochMillis: Long, zone: ZoneId): Reminder {
        val titled = reminder.copy(title = reminder.title.trim())
        return when (titled.repeatMode) {
            ReminderRepeatMode.NONE -> titled.copy(
                daysOfWeek = emptyList(),
                dayOfMonth = null,
                monthOfYear = null,
                intervalHours = null,
                nHoursAnchorEpochMillis = null,
                dailyTimes = emptyList(),
            )
            ReminderRepeatMode.WEEKLY -> titled.copy(
                daysOfWeek = titled.daysOfWeek.filter { it in 1..7 }.distinct().sorted(),
                dayOfMonth = null,
                monthOfYear = null,
                intervalHours = null,
                nHoursAnchorEpochMillis = null,
                dailyTimes = emptyList(),
            )
            ReminderRepeatMode.MONTHLY -> titled.copy(
                daysOfWeek = emptyList(),
                monthOfYear = null,
                intervalHours = null,
                nHoursAnchorEpochMillis = null,
                dailyTimes = emptyList(),
            )
            ReminderRepeatMode.ANNUAL -> titled.copy(
                daysOfWeek = emptyList(),
                intervalHours = null,
                nHoursAnchorEpochMillis = null,
                dailyTimes = emptyList(),
            )
            ReminderRepeatMode.EVERY_N_HOURS -> titled.copy(
                daysOfWeek = emptyList(),
                dayOfMonth = null,
                monthOfYear = null,
                dailyTimes = emptyList(),
                nHoursAnchorEpochMillis = everyNHoursAnchor(titled, nowEpochMillis, zone),
            )
            ReminderRepeatMode.SEVERAL_TIMES_A_DAY -> titled.copy(
                timeOfDay = null,
                daysOfWeek = emptyList(),
                dayOfMonth = null,
                monthOfYear = null,
                intervalHours = null,
                nHoursAnchorEpochMillis = null,
                dailyTimes = titled.dailyTimes.distinct().sorted(),
            )
        }
    }

    /**
     * Anchor is [activeFrom]'s calendar date at [Reminder.timeOfDay] when active-from
     * is set; otherwise the save-time local date at that time.
     */
    private fun everyNHoursAnchor(reminder: Reminder, nowEpochMillis: Long, zone: ZoneId): Long? {
        val time = reminder.timeOfDay ?: return null
        val interval = reminder.intervalHours ?: return null
        if (interval !in 1..24) return null
        val date = reminder.activeFromEpochMillis?.let { millis ->
            Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
        } ?: Instant.ofEpochMilli(nowEpochMillis).atZone(zone).toLocalDate()
        return LocalDateTime.of(date, time).atZone(zone).toInstant().toEpochMilli()
    }
}

/** Local-date bounds for Active from / Active till. Till is the inclusive end of that day. */
object ReminderActiveWindow {
    fun startOfDay(date: LocalDate, zone: ZoneId): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun endOfDay(date: LocalDate, zone: ZoneId): Long =
        date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

    fun localDateOf(epochMillis: Long, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

    /** Material date picker reports the selected day as UTC midnight. */
    fun datePickerUtcMillisToLocalDate(utcMillis: Long): LocalDate =
        Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
}

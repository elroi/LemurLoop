package com.elroi.lemurloop.domain.reminder

import java.time.LocalTime

enum class ReminderPriority {
    LOW,
    MEDIUM,
    HIGH
}

enum class ReminderRepeatMode {
    NONE,
    ANNUAL,
    MONTHLY,
    WEEKLY,
    EVERY_N_HOURS,
    SEVERAL_TIMES_A_DAY
}

enum class ReminderIcon {
    STAR,
    HEART,
    ENVELOPE,
    BELL,
    CHECKLIST
}

/**
 * Reminder domain row. Schedule fields are interpreted per [ReminderRepeatMode]
 * by [ReminderOccurrenceCalculator]; mode-irrelevant fields are ignored.
 */
data class Reminder(
    val id: Long = 0L,
    val title: String = "",
    val iconId: ReminderIcon = ReminderIcon.BELL,
    val isEnabled: Boolean = true,
    val priority: ReminderPriority = ReminderPriority.LOW,
    val soundUri: String? = null,
    val isSoundEnabled: Boolean = true,
    val isVibrate: Boolean = true,
    val repeatMode: ReminderRepeatMode = ReminderRepeatMode.NONE,
    val timeOfDay: LocalTime? = null,
    /** ISO-8601 day-of-week: 1 = Monday … 7 = Sunday. */
    val daysOfWeek: List<Int> = emptyList(),
    val dayOfMonth: Int? = null,
    val monthOfYear: Int? = null,
    val intervalHours: Int? = null,
    /** Frozen EVERY_N_HOURS phase origin; reset on save/edit. */
    val nHoursAnchorEpochMillis: Long? = null,
    val dailyTimes: List<LocalTime> = emptyList(),
    val activeFromEpochMillis: Long? = null,
    val activeTillEpochMillis: Long? = null,
    /** Last AlarmManager trigger armed for this row; used by reconcile missed-fire. */
    val lastScheduledEpochMillis: Long? = null,
    val createdAtEpochMillis: Long = 0L,
    val updatedAtEpochMillis: Long = 0L
)

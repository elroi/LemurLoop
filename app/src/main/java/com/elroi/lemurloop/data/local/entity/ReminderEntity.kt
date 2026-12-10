package com.elroi.lemurloop.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderIcon
import com.elroi.lemurloop.domain.reminder.ReminderPriority
import com.elroi.lemurloop.domain.reminder.ReminderRepeatMode
import java.time.LocalTime

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val iconId: String,
    val isEnabled: Boolean,
    val priority: String,
    val soundUri: String?,
    val isSoundEnabled: Boolean,
    val isVibrate: Boolean,
    val repeatMode: String,
    val timeOfDayHour: Int?,
    val timeOfDayMinute: Int?,
    val daysOfWeek: String,
    val dayOfMonth: Int?,
    val monthOfYear: Int?,
    val intervalHours: Int?,
    val nHoursAnchorEpochMillis: Long?,
    val dailyTimes: String,
    val activeFromEpochMillis: Long?,
    val activeTillEpochMillis: Long?,
    val lastScheduledEpochMillis: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
) {
    fun toDomain(): Reminder {
        return Reminder(
            id = id,
            title = title,
            iconId = runCatching { ReminderIcon.valueOf(iconId) }.getOrDefault(ReminderIcon.BELL),
            isEnabled = isEnabled,
            priority = runCatching { ReminderPriority.valueOf(priority) }.getOrDefault(ReminderPriority.LOW),
            soundUri = soundUri,
            isSoundEnabled = isSoundEnabled,
            isVibrate = isVibrate,
            repeatMode = runCatching { ReminderRepeatMode.valueOf(repeatMode) }
                .getOrDefault(ReminderRepeatMode.NONE),
            timeOfDay = timeOfDayHour?.let { h ->
                timeOfDayMinute?.let { m -> LocalTime.of(h, m) }
            },
            daysOfWeek = if (daysOfWeek.isBlank()) {
                emptyList()
            } else {
                daysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }
            },
            dayOfMonth = dayOfMonth,
            monthOfYear = monthOfYear,
            intervalHours = intervalHours,
            nHoursAnchorEpochMillis = nHoursAnchorEpochMillis,
            dailyTimes = parseDailyTimes(dailyTimes),
            activeFromEpochMillis = activeFromEpochMillis,
            activeTillEpochMillis = activeTillEpochMillis,
            lastScheduledEpochMillis = lastScheduledEpochMillis,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = updatedAtEpochMillis
        )
    }

    companion object {
        fun fromDomain(reminder: Reminder): ReminderEntity {
            return ReminderEntity(
                id = reminder.id,
                title = reminder.title,
                iconId = reminder.iconId.name,
                isEnabled = reminder.isEnabled,
                priority = reminder.priority.name,
                soundUri = reminder.soundUri,
                isSoundEnabled = reminder.isSoundEnabled,
                isVibrate = reminder.isVibrate,
                repeatMode = reminder.repeatMode.name,
                timeOfDayHour = reminder.timeOfDay?.hour,
                timeOfDayMinute = reminder.timeOfDay?.minute,
                daysOfWeek = reminder.daysOfWeek.joinToString(","),
                dayOfMonth = reminder.dayOfMonth,
                monthOfYear = reminder.monthOfYear,
                intervalHours = reminder.intervalHours,
                nHoursAnchorEpochMillis = reminder.nHoursAnchorEpochMillis,
                dailyTimes = reminder.dailyTimes
                    .distinct()
                    .sorted()
                    .joinToString(",") { "%02d:%02d".format(it.hour, it.minute) },
                activeFromEpochMillis = reminder.activeFromEpochMillis,
                activeTillEpochMillis = reminder.activeTillEpochMillis,
                lastScheduledEpochMillis = reminder.lastScheduledEpochMillis,
                createdAtEpochMillis = reminder.createdAtEpochMillis,
                updatedAtEpochMillis = reminder.updatedAtEpochMillis
            )
        }

        private fun parseDailyTimes(raw: String): List<LocalTime> {
            if (raw.isBlank()) return emptyList()
            return raw.split(",")
                .mapNotNull { token ->
                    val parts = token.trim().split(":")
                    if (parts.size != 2) return@mapNotNull null
                    val hour = parts[0].toIntOrNull() ?: return@mapNotNull null
                    val minute = parts[1].toIntOrNull() ?: return@mapNotNull null
                    runCatching { LocalTime.of(hour, minute) }.getOrNull()
                }
                .distinct()
                .sorted()
        }
    }
}

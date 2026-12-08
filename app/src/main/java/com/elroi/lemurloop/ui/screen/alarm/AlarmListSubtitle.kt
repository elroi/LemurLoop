package com.elroi.lemurloop.ui.screen.alarm

import android.content.res.Resources
import com.elroi.lemurloop.domain.model.Alarm
import com.elroi.lemurloop.util.AlarmUtils
import java.time.LocalDateTime

/**
 * List-row subtitle for an alarm. Enabled alarms always show a countdown from
 * [AlarmUtils.calculateNextOccurrence] (including one-time alarms whose wall clock
 * has already passed today — those fire tomorrow). Disabled alarms show no subtitle.
 */
object AlarmListSubtitle {

    fun text(
        alarm: Alarm,
        now: LocalDateTime,
        resources: Resources? = null,
    ): String? {
        if (!alarm.isEnabled) return null
        val next = AlarmUtils.calculateNextOccurrence(alarm, now)
        return AlarmUtils.formatTimeUntil(resources, next, now)
    }
}

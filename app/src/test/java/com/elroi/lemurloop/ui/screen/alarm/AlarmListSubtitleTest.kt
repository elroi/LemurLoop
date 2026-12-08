package com.elroi.lemurloop.ui.screen.alarm

import com.elroi.lemurloop.domain.model.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class AlarmListSubtitleTest {

    @Test
    fun subtitle_repeating_enabled_returnsCountdown() {
        val now = LocalDateTime.of(2026, 3, 6, 8, 0, 0) // Friday
        val alarm = Alarm(
            time = LocalTime.of(9, 0),
            daysOfWeek = listOf(1, 2, 3, 4, 5),
            isEnabled = true,
        )
        val text = AlarmListSubtitle.text(alarm, now)
        assertEquals("in 1h", text)
    }

    @Test
    fun subtitle_enabledOneTime_laterToday_returnsCountdown() {
        val now = LocalDateTime.of(2026, 3, 7, 8, 0, 0)
        val alarm = Alarm(
            time = LocalTime.of(9, 30),
            daysOfWeek = emptyList(),
            isEnabled = true,
        )
        val text = AlarmListSubtitle.text(alarm, now)
        assertEquals("in 1h 30m", text)
    }

    @Test
    fun subtitle_enabledOneTime_tomorrowMorning_whenWallTimeAlreadyPast_returnsCountdownNotOnce() {
        // LocalTime-only isOneTimePast would wrongly show "Once" here.
        val now = LocalDateTime.of(2026, 3, 7, 10, 0, 0)
        val alarm = Alarm(
            time = LocalTime.of(7, 0),
            daysOfWeek = emptyList(),
            isEnabled = true,
        )
        val text = AlarmListSubtitle.text(alarm, now)
        assertEquals("in 21h", text)
    }

    @Test
    fun subtitle_disabledOneTime_returnsNull() {
        val now = LocalDateTime.of(2026, 3, 7, 10, 0, 0)
        val alarm = Alarm(
            time = LocalTime.of(7, 0),
            daysOfWeek = emptyList(),
            isEnabled = false,
        )
        assertNull(AlarmListSubtitle.text(alarm, now))
    }
}

package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.model.Alarm
import com.elroi.lemurloop.util.AlarmUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class QuickAlarmDurationTest {

    @Test
    fun appendDigit_buildsHhMmFromTheRight() {
        var state = QuickAlarmDuration.Empty
        state = state.appendDigit(5)
        assertEquals(0, state.hours)
        assertEquals(5, state.minutes)
        state = state.appendDigit(9)
        assertEquals(0, state.hours)
        assertEquals(59, state.minutes)
        // 059 + 2 → 592 (5h 92m) refused — state unchanged
        val refused = state.appendDigit(2)
        assertEquals(state, refused)
        // Valid longer entry: 1, 3, 0, 5 → 13h 05m
        val h1305 = QuickAlarmDuration.Empty
            .appendDigit(1)
            .appendDigit(3)
            .appendDigit(0)
            .appendDigit(5)
        assertEquals(13, h1305.hours)
        assertEquals(5, h1305.minutes)
    }

    @Test
    fun appendDigit_0059_accepted() {
        val state = QuickAlarmDuration.Empty
            .appendDigit(0)
            .appendDigit(0)
            .appendDigit(5)
            .appendDigit(9)
        assertEquals(0, state.hours)
        assertEquals(59, state.minutes)
        assertEquals(59, state.totalMinutes)
    }

    @Test
    fun appendDigit_0060_refused() {
        val before = QuickAlarmDuration.Empty
            .appendDigit(0)
            .appendDigit(0)
            .appendDigit(6)
        // "006" alone is 0h 06m — accepted. Appending 0 would make 0060 → refuse.
        val after = before.appendDigit(0)
        assertEquals(before, after)
        assertEquals(6, before.minutes)
    }

    @Test
    fun appendDigit_minuteTensGreaterThan5_refused() {
        // From 00h 05m, digit 6 would yield 00h 56m (ok). From empty, building toward mm tens:
        // After "00", digit 6 → 006 → 0h 6m (ones). Refuse path: 059 + 0 → 590 invalid.
        val at059 = QuickAlarmDuration.Empty
            .appendDigit(0)
            .appendDigit(5)
            .appendDigit(9)
        val refused = at059.appendDigit(0)
        assertEquals(at059, refused)
    }

    @Test
    fun appendDigit_overCap2359_refused() {
        val at2359 = QuickAlarmDuration.Empty
            .appendDigit(2)
            .appendDigit(3)
            .appendDigit(5)
            .appendDigit(9)
        assertEquals(23, at2359.hours)
        assertEquals(59, at2359.minutes)
        val refused = at2359.appendDigit(1)
        assertEquals(at2359, refused)
    }

    @Test
    fun appendDigit_hoursOver23_refused() {
        val at024 = QuickAlarmDuration.Empty
            .appendDigit(2)
            .appendDigit(4)
        // 024 → 0h 24m accepted. Need path to hours 24: 2400.
        val at240 = QuickAlarmDuration.Empty
            .appendDigit(2)
            .appendDigit(4)
            .appendDigit(0)
        // 240 → 2h 40m
        assertEquals(2, at240.hours)
        assertEquals(40, at240.minutes)
        val refused = at240.appendDigit(0) // 2400 → 24h 00m over cap
        assertEquals(at240, refused)
    }

    @Test
    fun backspace_removesLastDigit() {
        // 1,3,0 → 1h 30m; backspace → 0h 13m
        val state = QuickAlarmDuration.Empty
            .appendDigit(1)
            .appendDigit(3)
            .appendDigit(0)
            .backspace()
        assertEquals(0, state.hours)
        assertEquals(13, state.minutes)
        val empty = QuickAlarmDuration.Empty.backspace()
        assertEquals(QuickAlarmDuration.Empty, empty)
    }

    @Test
    fun preset_replacesCurrentEntry() {
        val dirty = QuickAlarmDuration.Empty.appendDigit(9).appendDigit(9)
        val replaced = dirty.withPresetTotalMinutes(30)
        assertEquals(0, replaced.hours)
        assertEquals(30, replaced.minutes)
        assertEquals(120, dirty.withPresetTotalMinutes(120).totalMinutes)
        assertEquals(480, dirty.withPresetTotalMinutes(480).totalMinutes)
    }

    @Test
    fun backspace_fromPreset480_clearsToEmpty() {
        // G5: clear-to-Empty — must not yield invalid 00h 80m from packed 800 / 10.
        val after = QuickAlarmDuration.Empty.withPresetTotalMinutes(480).backspace()
        assertEquals(QuickAlarmDuration.Empty, after)
        assertEquals(0, after.totalMinutes)
        assertTrue(after.minutes in 0..59)
    }

    @Test
    fun backspace_fromPreset30_thenType130_buildsOneHourThirty() {
        // G5: one backspace clears seed/preset; digitCount must be 0 so 1-3-0 is accepted.
        val after = QuickAlarmDuration.Empty
            .withPresetTotalMinutes(30)
            .backspace()
            .appendDigit(1)
            .appendDigit(3)
            .appendDigit(0)
        assertEquals(1, after.hours)
        assertEquals(30, after.minutes)
        assertEquals(90, after.totalMinutes)
    }

    @Test
    fun backspace_fromSeededDefault_clearsToEmpty() {
        val seeded = QuickAlarmDuration.Empty.withSeededTotalMinutes(45)
        assertEquals(45, seeded.totalMinutes)
        assertEquals(QuickAlarmDuration.Empty, seeded.backspace())
    }

    @Test
    fun backspace_whenPackedBecomesZero_digitCountIsZero() {
        // Typed 0,0 leaves packed 0 with a non-zero digitCount today; must collapse to Empty.
        val after = QuickAlarmDuration.Empty
            .appendDigit(0)
            .appendDigit(0)
            .backspace()
            .backspace()
        assertEquals(QuickAlarmDuration.Empty, after)
        val rebuilt = after.appendDigit(1).appendDigit(3).appendDigit(0).appendDigit(5)
        assertEquals(13, rebuilt.hours)
        assertEquals(5, rebuilt.minutes)
    }

    @Test
    fun duration_neverExposesMinutesAbove59() {
        // Even if someone walks intermediate packed values, minutes stay in 0..59.
        var state = QuickAlarmDuration.Empty.withPresetTotalMinutes(480)
        repeat(4) {
            state = state.backspace()
            assertTrue("minutes=${state.minutes} after backspace", state.minutes in 0..59)
        }
        state = QuickAlarmDuration.Empty
        for (digit in listOf(5, 9, 9)) {
            state = state.appendDigit(digit)
            assertTrue("minutes=${state.minutes} after digit $digit", state.minutes in 0..59)
        }
    }

    @Test
    fun canConfirm_falseAtZero_trueOtherwise() {
        assertFalse(QuickAlarmDuration.Empty.canConfirm)
        assertTrue(QuickAlarmDuration.Empty.withPresetTotalMinutes(1).canConfirm)
        assertFalse(QuickAlarmDuration.Empty.withPresetTotalMinutes(0).canConfirm)
    }

    @Test
    fun resolve_exactMinute_noCeil() {
        val now = LocalDateTime.of(2026, 3, 7, 10, 0, 0)
        val resolved = QuickAlarmDuration.resolve(now, totalMinutes = 30)
        assertEquals(LocalDateTime.of(2026, 3, 7, 10, 30, 0), resolved)
    }

    @Test
    fun resolve_withSeconds_ceilsToNextMinute() {
        val now = LocalDateTime.of(2026, 3, 7, 10, 0, 45)
        val resolved = QuickAlarmDuration.resolve(now, totalMinutes = 30)
        // 10:00:45 + 30m = 10:30:45 → ceil → 10:31:00
        assertEquals(LocalDateTime.of(2026, 3, 7, 10, 31, 0), resolved)
    }

    @Test
    fun resolve_ceilCrossesMidnight() {
        val now = LocalDateTime.of(2026, 3, 7, 23, 59, 30)
        val resolved = QuickAlarmDuration.resolve(now, totalMinutes = 1)
        // 23:59:30 + 1m = 00:00:30 next day → ceil → 00:01:00 next day
        assertEquals(LocalDateTime.of(2026, 3, 8, 0, 1, 0), resolved)
    }

    @Test
    fun resolve_matchesAlarmUtils_calculateNextOccurrence() {
        val cases = listOf(
            LocalDateTime.of(2026, 3, 7, 10, 0, 0) to 30,
            LocalDateTime.of(2026, 3, 7, 10, 0, 45) to 30,
            LocalDateTime.of(2026, 3, 7, 23, 59, 30) to 1,
            LocalDateTime.of(2026, 3, 7, 8, 0, 0) to 480,
        )
        for ((now, minutes) in cases) {
            val resolved = QuickAlarmDuration.resolve(now, minutes)
            val alarm = Alarm(time = resolved.toLocalTime(), daysOfWeek = emptyList(), isEnabled = true)
            assertEquals(
                "now=$now minutes=$minutes",
                resolved,
                AlarmUtils.calculateNextOccurrence(alarm, now),
            )
        }
    }

    @Test
    fun resolve_neverSilentPlusOneDay_whenSameWallMinuteWouldEqualNow() {
        // Guard: if we truncated instead of ceil at :00 exactly after duration,
        // equal-now would push AlarmUtils to tomorrow. Ceil+duration>=1 avoids that
        // for normal cases; pin a near-midnight exact case too.
        val now = LocalDateTime.of(2026, 3, 7, 23, 30, 0)
        val resolved = QuickAlarmDuration.resolve(now, totalMinutes = 30)
        assertEquals(LocalDateTime.of(2026, 3, 8, 0, 0, 0), resolved)
        val alarm = Alarm(time = LocalTime.of(0, 0), daysOfWeek = emptyList())
        assertEquals(resolved, AlarmUtils.calculateNextOccurrence(alarm, now))
    }
}

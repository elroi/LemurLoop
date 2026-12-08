package com.elroi.lemurloop.domain.alarm

import java.time.LocalDateTime

/**
 * Digit-entry state for Quick Alarm: up to four HHMM digits, shifted in from the right.
 * Invalid candidates (minute pair > 59, hours > 23, total > 23h59m) are refused unchanged.
 *
 * Preset chips and default-duration seed mark [clearOnBackspace] so the first Backspace
 * returns [Empty] (G5) instead of shifting into invalid minutes (e.g. 480 → 00h 80m).
 */
data class QuickAlarmDuration(
    val hours: Int = 0,
    val minutes: Int = 0,
    private val digitCount: Int = 0,
    private val clearOnBackspace: Boolean = false,
) {
    val totalMinutes: Int get() = hours * 60 + minutes

    val canConfirm: Boolean get() = totalMinutes in 1..MAX_TOTAL_MINUTES

    fun appendDigit(digit: Int): QuickAlarmDuration {
        require(digit in 0..9)
        if (digitCount >= 4) return this
        val currentPacked = hours * 100 + minutes
        val nextPacked = currentPacked * 10 + digit
        val nextHours = nextPacked / 100
        val nextMinutes = nextPacked % 100
        if (!isValid(nextHours, nextMinutes)) return this
        return QuickAlarmDuration(nextHours, nextMinutes, digitCount + 1, clearOnBackspace = false)
    }

    fun backspace(): QuickAlarmDuration {
        if (digitCount == 0) return Empty
        if (clearOnBackspace) return Empty
        val currentPacked = hours * 100 + minutes
        val nextPacked = currentPacked / 10
        if (nextPacked == 0) return Empty
        val nextHours = nextPacked / 100
        val nextMinutes = nextPacked % 100
        if (!isValid(nextHours, nextMinutes)) return Empty
        return QuickAlarmDuration(nextHours, nextMinutes, digitCount - 1, clearOnBackspace = false)
    }

    fun withPresetTotalMinutes(total: Int): QuickAlarmDuration {
        if (total !in 0..MAX_TOTAL_MINUTES) return this
        val h = total / 60
        val m = total % 60
        // Presets replace the entry; treat as a full 4-digit fill when non-zero so further
        // digits refuse until backspace, matching "replace current entry".
        val count = when {
            total == 0 -> 0
            else -> 4
        }
        return QuickAlarmDuration(h, m, count, clearOnBackspace = total > 0)
    }

    /** Same clear-to-Empty semantics as a preset; used when seeding from default duration. */
    fun withSeededTotalMinutes(total: Int): QuickAlarmDuration = withPresetTotalMinutes(total)

    companion object {
        const val MAX_TOTAL_MINUTES: Int = 23 * 60 + 59

        val Empty: QuickAlarmDuration = QuickAlarmDuration()

        fun isValid(hours: Int, minutes: Int): Boolean {
            if (hours !in 0..23) return false
            if (minutes !in 0..59) return false
            return hours * 60 + minutes <= MAX_TOTAL_MINUTES
        }

        /**
         * Resolve fire time from a single confirm-time sample.
         * Adds [totalMinutes], then if the sum still has seconds/nanos, ceils to the next minute
         * so a truncated wall clock never fires early vs the requested offset.
         */
        fun resolve(confirmNow: LocalDateTime, totalMinutes: Int): LocalDateTime {
            require(totalMinutes in 1..MAX_TOTAL_MINUTES) {
                "Quick alarm duration must be 1..$MAX_TOTAL_MINUTES minutes"
            }
            val raw = confirmNow.plusMinutes(totalMinutes.toLong())
            return if (raw.second > 0 || raw.nano > 0) {
                raw.withSecond(0).withNano(0).plusMinutes(1)
            } else {
                raw.withSecond(0).withNano(0)
            }
        }
    }
}

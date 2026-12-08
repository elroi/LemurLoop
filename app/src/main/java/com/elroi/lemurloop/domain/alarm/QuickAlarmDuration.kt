package com.elroi.lemurloop.domain.alarm

import java.time.LocalDateTime

/**
 * Digit-entry state for Quick Alarm: up to four HHMM digits, shifted in from the right.
 * Invalid candidates (minute pair > 59, hours > 23, total > 23h59m) are refused unchanged.
 */
data class QuickAlarmDuration(
    val hours: Int = 0,
    val minutes: Int = 0,
    private val digitCount: Int = 0,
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
        return QuickAlarmDuration(nextHours, nextMinutes, digitCount + 1)
    }

    fun backspace(): QuickAlarmDuration {
        if (digitCount == 0) return Empty
        val currentPacked = hours * 100 + minutes
        val nextPacked = currentPacked / 10
        val nextHours = nextPacked / 100
        val nextMinutes = nextPacked % 100
        return QuickAlarmDuration(nextHours, nextMinutes, digitCount - 1)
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
        return QuickAlarmDuration(h, m, count)
    }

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

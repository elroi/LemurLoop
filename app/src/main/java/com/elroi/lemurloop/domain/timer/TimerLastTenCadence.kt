package com.elroi.lemurloop.domain.timer

/**
 * Timing for the spoken "10 … 1" countdown.
 *
 * Every digit is due at a fixed wall-clock time measured from the timer's end, never relative
 * to when the previous digit finished speaking. Speech length varies per digit and per engine,
 * so chaining on completion drifts, then bunches up and drops digits.
 *
 * The onset lead is how long the TTS engine takes between `speak()` and audio starting. The
 * service measures it and asks for each digit that much early, so the sound lands on the second.
 */
object TimerLastTenCadence {
    const val MAX_ONSET_LEAD_MILLIS = 400L

    /** Used for the first digit, before any latency has been measured. */
    const val INITIAL_ONSET_LEAD_MILLIS = 150L

    fun speakAtEpochMillis(digit: Int, endsAtEpochMillis: Long, onsetLeadMillis: Long): Long =
        endsAtEpochMillis - digit * 1_000L - onsetLeadMillis

    /** Smooths the measured onset latency so one slow utterance doesn't jerk the next. */
    fun nextOnsetLeadMillis(previousLeadMillis: Long?, observedLatencyMillis: Long): Long {
        val observed = observedLatencyMillis.coerceIn(0L, MAX_ONSET_LEAD_MILLIS)
        val previous = previousLeadMillis ?: return observed
        return ((previous + observed) / 2L).coerceIn(0L, MAX_ONSET_LEAD_MILLIS)
    }

    /**
     * Perceptual onset compensation, in milliseconds, to speak a number word this much earlier.
     *
     * [speakAtEpochMillis] starts every word evenly on the beat, but words begin with sounds of
     * different loudness: the vowel in "eight" is audible instantly, while the soft "s" in
     * "seven"/"six" delays the *heard* syllable ~150 ms. So an evenly-scheduled countdown still
     * *sounds* uneven — most audibly the gap before "seven" right after "eight". Speaking late-onset
     * words this much earlier lands their audible energy, not just the engine start, on the second.
     *
     * Values are coarse tiers (0 / [ONSET_TIER_MID_MILLIS] / [ONSET_TIER_LATE_MILLIS]), not exact
     * measurements: the *pattern* (fricative onsets arrive late) holds across TTS voices, the exact
     * milliseconds do not, so precise per-voice tuning would be overfit. Tiers were derived from
     * on-device synthesis (Samsung/Google TTS, 2026-11); see known_bugs.md "Spoken countdown beat".
     * An unmeasured language returns 0 — identical to the plain schedule, so the countdown is never
     * made worse on a locale we have not characterised.
     */
    fun onsetCompensationMillis(language: String, digit: Int): Long =
        ONSET_COMPENSATION_BY_LANGUAGE[normalizeLanguage(language)]?.get(digit) ?: 0L

    const val ONSET_TIER_MID_MILLIS = 80L
    const val ONSET_TIER_LATE_MILLIS = 140L

    /** Android reports Hebrew as both "he" (modern) and "iw" (legacy); treat them as one. */
    private fun normalizeLanguage(language: String): String =
        language.lowercase().let { if (it == "iw") "he" else it }

    private val ONSET_COMPENSATION_BY_LANGUAGE: Map<String, Map<Int, Long>> = mapOf(
        // Digits not listed begin on a vowel/voiced sound and need no nudge (EN: 1, 8, 9).
        "en" to mapOf(
            10 to ONSET_TIER_MID_MILLIS,
            7 to ONSET_TIER_LATE_MILLIS,
            6 to ONSET_TIER_LATE_MILLIS,
            5 to ONSET_TIER_MID_MILLIS,
            4 to ONSET_TIER_MID_MILLIS,
            3 to ONSET_TIER_MID_MILLIS,
            2 to ONSET_TIER_MID_MILLIS,
        ),
        // HE immediate-onset digits (no nudge): 1, 4, 10.
        "he" to mapOf(
            9 to ONSET_TIER_MID_MILLIS,
            8 to ONSET_TIER_LATE_MILLIS,
            7 to ONSET_TIER_MID_MILLIS,
            6 to ONSET_TIER_MID_MILLIS,
            5 to ONSET_TIER_LATE_MILLIS,
            3 to ONSET_TIER_MID_MILLIS,
            2 to ONSET_TIER_MID_MILLIS,
        ),
    )
}

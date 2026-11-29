package com.elroi.lemurloop.domain.timer

import org.junit.Assert.assertEquals
import org.junit.Test

class TimerLastTenCadenceTest {

    private val ends = 100_000L

    @Test
    fun speakAt_isAnchoredToEndTime_notToPreviousUtterance() {
        // Each digit is due exactly one second after the previous one, however long
        // the previous digit took to say. Waiting for speech to finish caused drift.
        val times = (10 downTo 1).map { TimerLastTenCadence.speakAtEpochMillis(it, ends, 0L) }
        assertEquals((10 downTo 1).map { ends - it * 1_000L }, times)
        assertEquals(List(9) { 1_000L }, times.zipWithNext { a, b -> b - a })
    }

    @Test
    fun speakAt_subtractsOnsetLead_soAudioLandsOnTheSecond() {
        assertEquals(ends - 3_000L - 150L, TimerLastTenCadence.speakAtEpochMillis(3, ends, 150L))
    }

    @Test
    fun nextOnsetLead_smoothsAndClamps() {
        assertEquals(0L, TimerLastTenCadence.nextOnsetLeadMillis(0L, -50L))
        assertEquals(
            TimerLastTenCadence.MAX_ONSET_LEAD_MILLIS,
            TimerLastTenCadence.nextOnsetLeadMillis(
                TimerLastTenCadence.MAX_ONSET_LEAD_MILLIS,
                5_000L
            )
        )
        // Halfway between the previous estimate and the new observation.
        assertEquals(150L, TimerLastTenCadence.nextOnsetLeadMillis(100L, 200L))
    }

    @Test
    fun nextOnsetLead_firstObservationIsTakenAsIs() {
        assertEquals(120L, TimerLastTenCadence.nextOnsetLeadMillis(null, 120L))
    }

    @Test
    fun onsetCompensation_pullsLateOnsetWordsEarlier_byCoarseTier() {
        // The soft "s" in "seven"/"six" delays the heard syllable -> latest tier.
        assertEquals(TimerLastTenCadence.ONSET_TIER_LATE_MILLIS, TimerLastTenCadence.onsetCompensationMillis("en", 7))
        assertEquals(TimerLastTenCadence.ONSET_TIER_LATE_MILLIS, TimerLastTenCadence.onsetCompensationMillis("en", 6))
        // "four"/"ten" start with a consonant but land sooner -> mid tier.
        assertEquals(TimerLastTenCadence.ONSET_TIER_MID_MILLIS, TimerLastTenCadence.onsetCompensationMillis("en", 4))
        assertEquals(TimerLastTenCadence.ONSET_TIER_MID_MILLIS, TimerLastTenCadence.onsetCompensationMillis("en", 10))
        // "eight"/"nine"/"one" are audible immediately -> no nudge.
        assertEquals(0L, TimerLastTenCadence.onsetCompensationMillis("en", 8))
        assertEquals(0L, TimerLastTenCadence.onsetCompensationMillis("en", 9))
        assertEquals(0L, TimerLastTenCadence.onsetCompensationMillis("en", 1))
    }

    @Test
    fun onsetCompensation_isLocaleSpecific_andTreatsHeAndIwAlike() {
        // Hebrew has a different late-onset digit set than English.
        assertEquals(TimerLastTenCadence.ONSET_TIER_LATE_MILLIS, TimerLastTenCadence.onsetCompensationMillis("he", 8))
        assertEquals(TimerLastTenCadence.ONSET_TIER_LATE_MILLIS, TimerLastTenCadence.onsetCompensationMillis("iw", 8))
        assertEquals(0L, TimerLastTenCadence.onsetCompensationMillis("he", 1))
        // Digit 8 is immediate in English ("eight", a vowel) but late in Hebrew ("shmone", "sh").
        assertEquals(0L, TimerLastTenCadence.onsetCompensationMillis("en", 8))
    }

    @Test
    fun onsetCompensation_unknownLanguage_isZero_soCadenceIsNeverWorse() {
        (10 downTo 1).forEach {
            assertEquals(0L, TimerLastTenCadence.onsetCompensationMillis("fr", it))
        }
    }
}

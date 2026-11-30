package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Laps persist as a single Room TEXT column (G5). Format:
 * `number,splitMillis,totalMillis` records joined by `;`, newest first.
 * Corrupt TEXT decodes to an empty list (safe read policy).
 */
class StopwatchLapCodecTest {

    @Test
    fun encodeDecode_roundTripsNewestFirst() {
        val laps = listOf(
            StopwatchLap(2, 500L, 1_500L),
            StopwatchLap(1, 1_000L, 1_000L)
        )
        assertEquals(laps, StopwatchLapCodec.decode(StopwatchLapCodec.encode(laps)))
    }

    @Test
    fun encode_empty_isEmptyString() {
        assertEquals("", StopwatchLapCodec.encode(emptyList()))
        assertTrue(StopwatchLapCodec.decode("").isEmpty())
        assertTrue(StopwatchLapCodec.decode(null).isEmpty())
    }

    @Test
    fun decode_corruptText_returnsEmptyLaps() {
        assertTrue(StopwatchLapCodec.decode("not-laps").isEmpty())
        assertTrue(StopwatchLapCodec.decode("1,2").isEmpty())
        assertTrue(StopwatchLapCodec.decode("1,abc,3").isEmpty())
        assertTrue(StopwatchLapCodec.decode("1,2,3;bad").isEmpty())
    }
}

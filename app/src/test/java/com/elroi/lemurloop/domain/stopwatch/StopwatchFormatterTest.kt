package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class StopwatchFormatterTest(
    private val millis: Long,
    private val expected: String
) {

    @Test
    fun formatElapsed_floorsToCentiseconds() {
        assertEquals(expected, formatStopwatchElapsed(millis))
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} -> {1}")
        fun data(): Collection<Array<Any>> = listOf(
            arrayOf(0L, "00:00.00"),
            arrayOf(9L, "00:00.00"),
            arrayOf(10L, "00:00.01"),
            arrayOf(999L, "00:00.99"),
            arrayOf(1_000L, "00:01.00"),
            arrayOf(61_010L, "01:01.01"),
            arrayOf(3_599_990L, "59:59.99"),
            arrayOf(3_600_000L, "1:00:00.00"),
            arrayOf(3_600_010L, "1:00:00.01"),
            arrayOf(36_061_230L, "10:01:01.23"),
            arrayOf(-5L, "00:00.00")
        )
    }
}

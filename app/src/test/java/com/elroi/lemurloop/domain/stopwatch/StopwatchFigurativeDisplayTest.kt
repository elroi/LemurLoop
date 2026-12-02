package com.elroi.lemurloop.domain.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StopwatchFigurativeDisplayTest {

    @Test
    fun split_underOneHour_separatesTimeAndCentiseconds() {
        val parts = splitStopwatchFigurativeDisplay("01:01.01")
        assertEquals("01:01", parts!!.timeText)
        assertEquals(".01", parts.centisecondText)
    }

    @Test
    fun split_hoursForm_keepsUnpaddedHoursInTimePortion() {
        val parts = splitStopwatchFigurativeDisplay("1:00:00.00")
        assertEquals("1:00:00", parts!!.timeText)
        assertEquals(".00", parts.centisecondText)
    }

    @Test
    fun split_twoDigitHours_mapsFullTimePortion() {
        val parts = splitStopwatchFigurativeDisplay("10:01:01.23")
        assertEquals("10:01:01", parts!!.timeText)
        assertEquals(".23", parts.centisecondText)
    }

    @Test
    fun split_missingOrTrailingDot_returnsNull() {
        assertNull(splitStopwatchFigurativeDisplay("01:01"))
        assertNull(splitStopwatchFigurativeDisplay("01:01."))
        assertNull(splitStopwatchFigurativeDisplay(".01"))
        assertNull(splitStopwatchFigurativeDisplay(""))
    }
}

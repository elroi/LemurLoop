package com.elroi.lemurloop.domain.lemurdigits

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LemurGlyphMapperTest {

    @Test
    fun mapChar_digitsAndColon_expectedResult() {
        ('0'..'9').forEach { ch ->
            assertEquals(LemurGlyphKind.digit(ch), LemurGlyphMapper.mapChar(ch))
        }
        assertEquals(LemurGlyphKind.Colon, LemurGlyphMapper.mapChar(':'))
    }

    @Test
    fun mapChar_unknown_returnsNull() {
        assertNull(LemurGlyphMapper.mapChar('A'))
        assertNull(LemurGlyphMapper.mapChar(' '))
        assertNull(LemurGlyphMapper.mapChar('א'))
    }

    @Test
    fun mapPeriodToken_amPm_onlyTwoMarks() {
        assertEquals(LemurGlyphKind.PeriodAm, LemurGlyphMapper.mapPeriodToken("AM"))
        assertEquals(LemurGlyphKind.PeriodPm, LemurGlyphMapper.mapPeriodToken("PM"))
        assertEquals(LemurGlyphKind.PeriodAm, LemurGlyphMapper.mapPeriodToken("am"))
        assertNull(LemurGlyphMapper.mapPeriodToken("M"))
        assertNull(LemurGlyphMapper.mapPeriodToken("A"))
        assertNull(LemurGlyphMapper.mapPeriodToken("אחה״צ"))
    }

    @Test
    fun parseTimeText_countdown_mapsAllGlyphs() {
        val result = LemurGlyphMapper.parseTimeText("04:57:06")
        assertTrue(result is LemurGlyphParseResult.Mapped)
        val mapped = result as LemurGlyphParseResult.Mapped
        assertEquals(
            listOf(
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit4,
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit5,
                LemurGlyphKind.Digit7,
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit6
            ),
            mapped.glyphs
        )
    }

    @Test
    fun parseTimeText_unknownChar_wholeRowFallback() {
        val result = LemurGlyphMapper.parseTimeText("12:3x")
        assertEquals(LemurGlyphParseResult.Fallback, result)
    }

    @Test
    fun advance_colonIsHalfDigit_periodNarrower() {
        assertEquals(60f, LemurGlyphMetrics.advance(LemurGlyphKind.Digit0), 0.001f)
        assertEquals(30f, LemurGlyphMetrics.advance(LemurGlyphKind.Colon), 0.001f)
        assertEquals(48f, LemurGlyphMetrics.advance(LemurGlyphKind.PeriodAm), 0.001f)
        assertEquals(48f, LemurGlyphMetrics.advance(LemurGlyphKind.PeriodPm), 0.001f)
        assertEquals(
            60f * 4f + 30f,
            LemurGlyphMetrics.rowAdvance(
                listOf(
                    LemurGlyphKind.Digit1,
                    LemurGlyphKind.Digit2,
                    LemurGlyphKind.Colon,
                    LemurGlyphKind.Digit3,
                    LemurGlyphKind.Digit4
                )
            ),
            0.001f
        )
    }
}

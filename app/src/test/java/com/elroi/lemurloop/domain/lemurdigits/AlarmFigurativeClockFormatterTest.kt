package com.elroi.lemurloop.domain.lemurdigits

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalTime

class AlarmFigurativeClockFormatterTest {

    @Test
    fun layoutA_24Hour_mapsHourMinuteAndSeconds_noPeriod() {
        val tokens = AlarmFigurativeClockFormatter.layoutA(
            time = LocalTime.of(17, 41, 8),
            is24Hour = true,
            languageTag = "en",
            systemPeriodText = " PM"
        )

        assertEquals(
            listOf(
                LemurGlyphKind.Digit1,
                LemurGlyphKind.Digit7,
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit4,
                LemurGlyphKind.Digit1
            ),
            tokens.hourMinuteGlyphs
        )
        assertEquals(
            listOf(
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit8
            ),
            tokens.secondsGlyphs
        )
        assertEquals(AlarmFigurativePeriod.None, tokens.period)
    }

    @Test
    fun layoutA_english12Hour_morning_usesFigurativeAmMark() {
        val result = AlarmFigurativeClockFormatter.layoutA(
            time = LocalTime.of(7, 5, 42),
            is24Hour = false,
            languageTag = "en-US",
            systemPeriodText = " AM"
        )

        val tokens = result as AlarmFigurativeClockTokens
        assertEquals(
            listOf(
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit7,
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit5
            ),
            tokens.hourMinuteGlyphs
        )
        assertEquals(
            listOf(
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit4,
                LemurGlyphKind.Digit2
            ),
            tokens.secondsGlyphs
        )
        assertEquals(
            AlarmFigurativePeriod.Figurative(LemurGlyphKind.PeriodAm),
            tokens.period
        )
    }

    @Test
    fun layoutA_english12Hour_afternoon_usesFigurativePmMark() {
        val result = AlarmFigurativeClockFormatter.layoutA(
            time = LocalTime.of(15, 30, 9),
            is24Hour = false,
            languageTag = "en",
            systemPeriodText = " PM"
        )

        val tokens = result as AlarmFigurativeClockTokens
        assertEquals(
            listOf(
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit3,
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit3,
                LemurGlyphKind.Digit0
            ),
            tokens.hourMinuteGlyphs
        )
        assertEquals(
            AlarmFigurativePeriod.Figurative(LemurGlyphKind.PeriodPm),
            tokens.period
        )
    }

    @Test
    fun layoutA_hebrew12Hour_periodStaysSystemText_notImageVector() {
        val result = AlarmFigurativeClockFormatter.layoutA(
            time = LocalTime.of(7, 5, 42),
            is24Hour = false,
            languageTag = "he-IL",
            systemPeriodText = " לפנה״צ"
        )

        val tokens = result as AlarmFigurativeClockTokens
        assertEquals(
            listOf(
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit7,
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit5
            ),
            tokens.hourMinuteGlyphs
        )
        assertNull(LemurGlyphMapper.mapPeriodToken(" לפנה״צ"))
        assertEquals(
            AlarmFigurativePeriod.SystemText(" לפנה״צ"),
            tokens.period
        )
    }

    @Test
    fun layoutA_iwLanguageTag_treatedAsHebrewPeriodText() {
        val result = AlarmFigurativeClockFormatter.layoutA(
            time = LocalTime.of(19, 0, 0),
            is24Hour = false,
            languageTag = "iw",
            systemPeriodText = " אחה״צ"
        )

        val tokens = result as AlarmFigurativeClockTokens
        assertEquals(
            AlarmFigurativePeriod.SystemText(" אחה״צ"),
            tokens.period
        )
    }

    @Test
    fun layoutA_usesAsciiDigitsEvenWhenDefaultLocaleWouldLocalize() {
        val result = AlarmFigurativeClockFormatter.layoutA(
            time = LocalTime.of(4, 57, 6),
            is24Hour = true,
            languageTag = "ar",
            systemPeriodText = null
        )

        val tokens = result as AlarmFigurativeClockTokens
        // Mapping only accepts ASCII '0'..'9'; Arabic-Indic digits would force fallback.
        assertEquals(
            listOf(
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit4,
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit5,
                LemurGlyphKind.Digit7
            ),
            tokens.hourMinuteGlyphs
        )
        assertEquals(
            listOf(
                LemurGlyphKind.Colon,
                LemurGlyphKind.Digit0,
                LemurGlyphKind.Digit6
            ),
            tokens.secondsGlyphs
        )
    }
}

package com.elroi.lemurloop.domain.lemurdigits

import java.time.LocalTime
import java.util.Locale

/**
 * Layout A tokens for the ringing-alarm clock: big HH:mm, small :ss, period beside.
 * Digits are always ASCII via [Locale.US] so figurative mapping never sees localized numerals.
 */
sealed class AlarmFigurativePeriod {
    data class Figurative(val kind: LemurGlyphKind) : AlarmFigurativePeriod()
    data class SystemText(val text: String) : AlarmFigurativePeriod()
    data object None : AlarmFigurativePeriod()
}

data class AlarmFigurativeClockTokens(
    val hourMinuteGlyphs: List<LemurGlyphKind>,
    val secondsGlyphs: List<LemurGlyphKind>,
    val period: AlarmFigurativePeriod
)

object AlarmFigurativeClockFormatter {

    fun layoutA(
        time: LocalTime,
        is24Hour: Boolean,
        languageTag: String,
        systemPeriodText: String?
    ): AlarmFigurativeClockTokens {
        val hourMinutePattern = if (is24Hour) "HH:mm" else "hh:mm"
        val hourMinuteText = formatAscii(time, hourMinutePattern)
        val secondsText = ":" + formatAscii(time, "ss")

        val hourMinuteGlyphs = requireMapped(hourMinuteText)
        val secondsGlyphs = requireMapped(secondsText)

        val period = when {
            is24Hour -> AlarmFigurativePeriod.None
            isHebrewLanguage(languageTag) ->
                AlarmFigurativePeriod.SystemText(systemPeriodText.orEmpty())
            else -> {
                val token = if (time.hour < 12) "AM" else "PM"
                val kind = LemurGlyphMapper.mapPeriodToken(token)
                    ?: error("Expected AM/PM period mark for English 12-hour")
                AlarmFigurativePeriod.Figurative(kind)
            }
        }

        return AlarmFigurativeClockTokens(
            hourMinuteGlyphs = hourMinuteGlyphs,
            secondsGlyphs = secondsGlyphs,
            period = period
        )
    }

    fun isHebrewLanguage(languageTag: String): Boolean {
        val language = languageTag.trim().lowercase(Locale.ROOT)
            .substringBefore('-')
            .substringBefore('_')
        return language == "he" || language == "iw"
    }

    private fun formatAscii(time: LocalTime, pattern: String): String =
        time.format(
            java.time.format.DateTimeFormatter.ofPattern(pattern, Locale.US)
        )

    private fun requireMapped(text: String): List<LemurGlyphKind> =
        when (val parsed = LemurGlyphMapper.parseTimeText(text)) {
            is LemurGlyphParseResult.Mapped -> parsed.glyphs
            LemurGlyphParseResult.Fallback ->
                error("Layout A expected mappable ASCII time text, got: $text")
        }
}

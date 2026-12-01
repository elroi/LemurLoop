package com.elroi.lemurloop.domain.lemurdigits

/**
 * Sealed alphabet for figurative lemur time glyphs.
 * Period is two whole marks (AM / PM) — never a separate M.
 */
enum class LemurGlyphKind {
    Digit0, Digit1, Digit2, Digit3, Digit4,
    Digit5, Digit6, Digit7, Digit8, Digit9,
    Colon,
    PeriodAm,
    PeriodPm;

    companion object {
        fun digit(ch: Char): LemurGlyphKind = when (ch) {
            '0' -> Digit0
            '1' -> Digit1
            '2' -> Digit2
            '3' -> Digit3
            '4' -> Digit4
            '5' -> Digit5
            '6' -> Digit6
            '7' -> Digit7
            '8' -> Digit8
            '9' -> Digit9
            else -> error("Not a digit: $ch")
        }
    }
}

sealed class LemurGlyphParseResult {
    data class Mapped(val glyphs: List<LemurGlyphKind>) : LemurGlyphParseResult()
    data object Fallback : LemurGlyphParseResult()
}

object LemurGlyphMetrics {
    const val DIGIT_VIEWPORT_WIDTH = 60f
    const val DIGIT_VIEWPORT_HEIGHT = 100f
    const val COLON_VIEWPORT_WIDTH = 30f
    const val PERIOD_VIEWPORT_WIDTH = 48f

    fun advance(kind: LemurGlyphKind): Float = when (kind) {
        LemurGlyphKind.Colon -> COLON_VIEWPORT_WIDTH
        LemurGlyphKind.PeriodAm, LemurGlyphKind.PeriodPm -> PERIOD_VIEWPORT_WIDTH
        else -> DIGIT_VIEWPORT_WIDTH
    }

    fun rowAdvance(glyphs: List<LemurGlyphKind>): Float =
        glyphs.fold(0f) { acc, g -> acc + advance(g) }
}

object LemurGlyphMapper {
    fun mapChar(ch: Char): LemurGlyphKind? = when (ch) {
        in '0'..'9' -> LemurGlyphKind.digit(ch)
        ':' -> LemurGlyphKind.Colon
        else -> null
    }

    fun mapPeriodToken(token: String): LemurGlyphKind? = when (token.trim().uppercase()) {
        "AM" -> LemurGlyphKind.PeriodAm
        "PM" -> LemurGlyphKind.PeriodPm
        else -> null
    }

    /**
     * Maps a digit/colon time string. Any unknown character forces whole-row fallback.
     * Period tokens are not parsed here — use [mapPeriodToken] beside the row.
     */
    fun parseTimeText(text: String): LemurGlyphParseResult {
        if (text.isEmpty()) return LemurGlyphParseResult.Fallback
        val glyphs = ArrayList<LemurGlyphKind>(text.length)
        for (ch in text) {
            val mapped = mapChar(ch) ?: return LemurGlyphParseResult.Fallback
            glyphs.add(mapped)
        }
        return LemurGlyphParseResult.Mapped(glyphs)
    }
}

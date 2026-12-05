package com.elroi.lemurloop.domain.lemurdigits

/**
 * Shared figurative digit size roles and Compact/Default/Large step.
 *
 * UI converts [scaledSp] → dp via `toDigitHeightDp()` (includes fontScale), then
 * clamps with [clampedHeightDp] against layout constraints — never raw screen width.
 */
enum class FigurativeDigitRole {
    AlarmHourMinute,
    AlarmSeconds,
    TimerFocus,
    TimerKeypadHero,
    TimerList,
    TimerKeypadDigit,
    StopwatchFocus
}

enum class FigurativeDigitSizeStep(val storedValue: String, val multiplier: Float) {
    Compact("compact", 0.85f),
    Default("default", 1.0f),
    Large("large", 1.15f);

    companion object {
        fun fromStored(raw: String?): FigurativeDigitSizeStep =
            entries.firstOrNull { it.storedValue == raw } ?: Default
    }
}

/** Combined figurative flag + size step from one Preferences snapshot. */
data class FigurativeDigitsConfig(
    val enabled: Boolean = DEFAULT_ENABLED,
    val sizeStep: FigurativeDigitSizeStep = FigurativeDigitSizeStep.Default
) {
    companion object {
        /**
         * Fresh-install / missing DataStore key default.
         * Founder accepted default ON 2026-12-02 (was held OFF after 2026-12-01 re-check).
         */
        const val DEFAULT_ENABLED: Boolean = true
    }
}

object FigurativeDigitSizes {
    /**
     * Approximate em-width of one plain `Text` digit / `.` when `fontSize` matches
     * figurative digit height. Used so hybrid stopwatch `.cc` shares the row budget
     * (Large on SM-S928B wrapped when only a fixed 0.78 glyph fraction was reserved).
     */
    const val STOPWATCH_PLAIN_CHAR_WIDTH_EM: Float = 0.62f

    fun baselineSp(role: FigurativeDigitRole): Float = when (role) {
        FigurativeDigitRole.AlarmHourMinute -> 118f
        FigurativeDigitRole.AlarmSeconds -> 54f
        FigurativeDigitRole.TimerFocus,
        FigurativeDigitRole.TimerKeypadHero,
        FigurativeDigitRole.StopwatchFocus -> 72f
        FigurativeDigitRole.TimerList -> 40f
        FigurativeDigitRole.TimerKeypadDigit -> 28f
    }

    fun scaledSp(role: FigurativeDigitRole, step: FigurativeDigitSizeStep): Float =
        baselineSp(role) * step.multiplier

    /**
     * Clamp a height already converted to dp (after fontScale) so the glyph row
     * fits in [maxWidthDp]. Empty glyphs or non-positive width leave height unchanged.
     */
    fun clampedHeightDp(
        scaledHeightDp: Float,
        glyphs: List<LemurGlyphKind>,
        maxWidthDp: Float
    ): Float {
        if (glyphs.isEmpty() || maxWidthDp <= 0f) return scaledHeightDp
        val advance = LemurGlyphMetrics.rowAdvance(glyphs)
        if (advance <= 0f) return scaledHeightDp
        val maxHeightFromAdvance =
            maxWidthDp * (LemurGlyphMetrics.DIGIT_VIEWPORT_HEIGHT / advance)
        return minOf(scaledHeightDp, maxHeightFromAdvance)
    }

    /**
     * Stopwatch Option 2 hybrid: clamp so figurative time **and** plain `.cc`
     * (same visual height) fit [maxWidthDp] on one line.
     */
    fun clampedStopwatchHybridHeightDp(
        scaledHeightDp: Float,
        glyphs: List<LemurGlyphKind>,
        maxWidthDp: Float,
        centisecondTextLength: Int
    ): Float {
        if (glyphs.isEmpty() || maxWidthDp <= 0f) return scaledHeightDp
        val advance = LemurGlyphMetrics.rowAdvance(glyphs)
        if (advance <= 0f) return scaledHeightDp
        val ccChars = centisecondTextLength.coerceAtLeast(0)
        val widthPerHeight =
            (advance / LemurGlyphMetrics.DIGIT_VIEWPORT_HEIGHT) +
                (ccChars * STOPWATCH_PLAIN_CHAR_WIDTH_EM)
        if (widthPerHeight <= 0f) return scaledHeightDp
        return minOf(scaledHeightDp, maxWidthDp / widthPerHeight)
    }
}

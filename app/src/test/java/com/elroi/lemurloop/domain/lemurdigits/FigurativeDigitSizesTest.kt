package com.elroi.lemurloop.domain.lemurdigits

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FigurativeDigitSizesTest {

    private val hourMinuteGlyphs = listOf(
        LemurGlyphKind.Digit1,
        LemurGlyphKind.Digit2,
        LemurGlyphKind.Colon,
        LemurGlyphKind.Digit3,
        LemurGlyphKind.Digit4
    )

    private val countdownGlyphs = listOf(
        LemurGlyphKind.Digit0,
        LemurGlyphKind.Digit4,
        LemurGlyphKind.Colon,
        LemurGlyphKind.Digit5,
        LemurGlyphKind.Digit7,
        LemurGlyphKind.Colon,
        LemurGlyphKind.Digit0,
        LemurGlyphKind.Digit6
    )

    @Test
    fun baselineSp_defaultAlarmHourMinute_is118() {
        assertEquals(118f, FigurativeDigitSizes.baselineSp(FigurativeDigitRole.AlarmHourMinute), 0.001f)
        assertEquals(54f, FigurativeDigitSizes.baselineSp(FigurativeDigitRole.AlarmSeconds), 0.001f)
    }

    @Test
    fun baselineSp_stopwatchFocus_matchesTimerFocus72() {
        assertEquals(72f, FigurativeDigitSizes.baselineSp(FigurativeDigitRole.StopwatchFocus), 0.001f)
        assertEquals(
            FigurativeDigitSizes.scaledSp(FigurativeDigitRole.TimerFocus, FigurativeDigitSizeStep.Default),
            FigurativeDigitSizes.scaledSp(FigurativeDigitRole.StopwatchFocus, FigurativeDigitSizeStep.Default),
            0.001f
        )
        assertEquals(
            72f * 0.85f,
            FigurativeDigitSizes.scaledSp(FigurativeDigitRole.StopwatchFocus, FigurativeDigitSizeStep.Compact),
            0.001f
        )
    }

    @Test
    fun scaledSp_largeTimerFocus_appliesMultiplier() {
        val scaled = FigurativeDigitSizes.scaledSp(
            role = FigurativeDigitRole.TimerFocus,
            step = FigurativeDigitSizeStep.Large
        )
        assertEquals(72f * 1.15f, scaled, 0.001f)
    }

    @Test
    fun scaledSp_compactAndDefault_multipliers() {
        assertEquals(
            40f * 0.85f,
            FigurativeDigitSizes.scaledSp(FigurativeDigitRole.TimerList, FigurativeDigitSizeStep.Compact),
            0.001f
        )
        assertEquals(
            28f,
            FigurativeDigitSizes.scaledSp(FigurativeDigitRole.TimerKeypadDigit, FigurativeDigitSizeStep.Default),
            0.001f
        )
        assertEquals(
            FigurativeDigitSizes.scaledSp(FigurativeDigitRole.TimerFocus, FigurativeDigitSizeStep.Default),
            FigurativeDigitSizes.scaledSp(FigurativeDigitRole.TimerKeypadHero, FigurativeDigitSizeStep.Default),
            0.001f
        )
    }

    @Test
    fun fromStored_nullOrUnknown_defaultsToDefault() {
        assertEquals(FigurativeDigitSizeStep.Default, FigurativeDigitSizeStep.fromStored(null))
        assertEquals(FigurativeDigitSizeStep.Default, FigurativeDigitSizeStep.fromStored(""))
        assertEquals(FigurativeDigitSizeStep.Default, FigurativeDigitSizeStep.fromStored("huge"))
        assertEquals(FigurativeDigitSizeStep.Compact, FigurativeDigitSizeStep.fromStored("compact"))
        assertEquals(FigurativeDigitSizeStep.Default, FigurativeDigitSizeStep.fromStored("default"))
        assertEquals(FigurativeDigitSizeStep.Large, FigurativeDigitSizeStep.fromStored("large"))
    }

    @Test
    fun figurativeDigitsConfig_missingPreference_defaultsEnabledTrue() {
        assertTrue(FigurativeDigitsConfig.DEFAULT_ENABLED)
        assertEquals(
            "Founder accepted Settings default ON (2026-12-02); cold/missing key must be enabled",
            true,
            FigurativeDigitsConfig().enabled
        )
        assertEquals(FigurativeDigitsConfig.DEFAULT_ENABLED, FigurativeDigitsConfig().enabled)
    }

    @Test
    fun clampedHeightDp_countdownAdvance420_at320_capsNear76() {
        // rowAdvance(HH:mm:ss) = 420; maxHeight = 320 * (100/420) ≈ 76.1905
        assertEquals(420f, LemurGlyphMetrics.rowAdvance(countdownGlyphs), 0.001f)
        val clamped = FigurativeDigitSizes.clampedHeightDp(
            scaledHeightDp = 82.8f, // 72 * 1.15 at fontScale 1
            glyphs = countdownGlyphs,
            maxWidthDp = 320f
        )
        assertEquals(320f * (100f / 420f), clamped, 0.01f)
    }

    @Test
    fun clampedHeightDp_hourMinuteAdvance270_at296_capsNear109() {
        assertEquals(270f, LemurGlyphMetrics.rowAdvance(hourMinuteGlyphs), 0.001f)
        val clamped = FigurativeDigitSizes.clampedHeightDp(
            scaledHeightDp = 135.7f, // 118 * 1.15
            glyphs = hourMinuteGlyphs,
            maxWidthDp = 296f
        )
        assertEquals(296f * (100f / 270f), clamped, 0.01f)
    }

    @Test
    fun clampedHeightDp_whenFits_returnsScaledHeight() {
        val clamped = FigurativeDigitSizes.clampedHeightDp(
            scaledHeightDp = 72f,
            glyphs = countdownGlyphs,
            maxWidthDp = 400f
        )
        assertEquals(72f, clamped, 0.001f)
    }

    @Test
    fun clampedHeightDp_emptyGlyphsOrNonPositiveWidth_returnsScaledUnchanged() {
        assertEquals(
            118f,
            FigurativeDigitSizes.clampedHeightDp(118f, emptyList(), 320f),
            0.001f
        )
        assertEquals(
            118f,
            FigurativeDigitSizes.clampedHeightDp(118f, hourMinuteGlyphs, 0f),
            0.001f
        )
        assertEquals(
            118f,
            FigurativeDigitSizes.clampedHeightDp(118f, hourMinuteGlyphs, -10f),
            0.001f
        )
    }

    @Test
    fun clampedHeightDp_fontScaleIsAppliedByUiBeforeClamp() {
        // Contract lock: UI converts scaled sp → dp via toDigitHeightDp (includes fontScale),
        // then clamps in dp. Domain clamp never sees raw sp.
        val heightAfterFontScale = 72f * 1.15f * 1.3f
        val clamped = FigurativeDigitSizes.clampedHeightDp(
            scaledHeightDp = heightAfterFontScale,
            glyphs = countdownGlyphs,
            maxWidthDp = 320f
        )
        assertEquals(320f * (100f / 420f), clamped, 0.01f)
    }
}

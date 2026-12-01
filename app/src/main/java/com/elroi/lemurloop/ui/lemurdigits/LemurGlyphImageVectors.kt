package com.elroi.lemurloop.ui.lemurdigits

import androidx.compose.ui.graphics.vector.ImageVector
import com.elroi.lemurloop.domain.lemurdigits.LemurGlyphKind

fun LemurGlyphKind.toImageVector(): ImageVector = when (this) {
    LemurGlyphKind.Digit0 -> LemurDigit0
    LemurGlyphKind.Digit1 -> LemurDigit1
    LemurGlyphKind.Digit2 -> LemurDigit2
    LemurGlyphKind.Digit3 -> LemurDigit3
    LemurGlyphKind.Digit4 -> LemurDigit4
    LemurGlyphKind.Digit5 -> LemurDigit5
    LemurGlyphKind.Digit6 -> LemurDigit6
    LemurGlyphKind.Digit7 -> LemurDigit7
    LemurGlyphKind.Digit8 -> LemurDigit8
    LemurGlyphKind.Digit9 -> LemurDigit9
    LemurGlyphKind.Colon -> LemurColon
    LemurGlyphKind.PeriodAm -> LemurPeriodAm
    LemurGlyphKind.PeriodPm -> LemurPeriodPm
}

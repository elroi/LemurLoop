package com.elroi.lemurloop.ui.lemurdigits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elroi.lemurloop.domain.lemurdigits.AlarmFigurativeClockFormatter
import com.elroi.lemurloop.domain.lemurdigits.AlarmFigurativePeriod
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Alarm Layout A: big figurative HH:mm, small figurative :ss, period mark / system text.
 * Caller gates with [rememberFigurativeLemurDigitsEnabled]; this always draws figurative tokens.
 *
 * Fork 1 size pass: HH:mm taller than the legacy 64.sp Text clock so cemented face detail
 * has more pixels before deciding on a silhouette redraw.
 */
private val AlarmFigurativeHourMinuteHeight = 118.sp
private val AlarmFigurativeSecondsHeight = 54.sp

@Composable
fun AlarmFigurativeClock(
    time: LocalTime,
    is24Hour: Boolean,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val appLocale = configuration.locales[0] ?: Locale.getDefault()
    val languageTag = appLocale.toLanguageTag()
    val systemPeriodText = if (!is24Hour) {
        time.format(DateTimeFormatter.ofPattern(" a", appLocale))
    } else {
        null
    }
    val tokens = AlarmFigurativeClockFormatter.layoutA(
        time = time,
        is24Hour = is24Hour,
        languageTag = languageTag,
        systemPeriodText = systemPeriodText
    )
    val tint = MaterialTheme.colorScheme.onBackground
    val spoken = if (is24Hour) {
        time.format(DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US))
    } else {
        time.format(DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.US))
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LemurTimeRow(
                glyphs = tokens.hourMinuteGlyphs,
                height = AlarmFigurativeHourMinuteHeight.toDigitHeightDp(),
                tint = tint,
                contentDescription = spoken
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                LemurTimeRow(
                    glyphs = tokens.secondsGlyphs,
                    height = AlarmFigurativeSecondsHeight.toDigitHeightDp(),
                    tint = tint
                )
                when (val period = tokens.period) {
                    is AlarmFigurativePeriod.Figurative -> {
                        LemurTimeRow(
                            glyphs = listOf(period.kind),
                            height = AlarmFigurativeSecondsHeight.toDigitHeightDp(),
                            tint = tint,
                            modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                        )
                    }
                    is AlarmFigurativePeriod.SystemText -> {
                        if (period.text.isNotBlank()) {
                            Text(
                                text = period.text,
                                fontSize = AlarmFigurativeSecondsHeight,
                                fontWeight = FontWeight.Bold,
                                color = tint,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                    AlarmFigurativePeriod.None -> Unit
                }
            }
        }
    }
}

/**
 * Classic single-row Text clock (flag OFF or non-figurative path).
 */
@Composable
fun AlarmSystemTextClock(
    time: LocalTime,
    is24Hour: Boolean,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        if (is24Hour) {
            Text(
                text = time.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = time.format(DateTimeFormatter.ofPattern("hh:mm:ss")),
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = time.format(DateTimeFormatter.ofPattern(" a")),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

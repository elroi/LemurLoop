package com.elroi.lemurloop.domain.stopwatch

import java.util.Locale
import kotlin.math.floor

/**
 * Floor elapsed millis to whole centiseconds, then format:
 * - under 1 hour: `MM:SS.cc`
 * - 1 hour and above: `H:MM:SS.cc` (hours unpadded when < 10, two+ digits otherwise)
 */
fun formatStopwatchElapsed(millis: Long): String {
    val safe = millis.coerceAtLeast(0L)
    val centisecondsTotal = floor(safe / 10.0).toLong()
    val centiseconds = (centisecondsTotal % 100L).toInt()
    val totalSeconds = centisecondsTotal / 100L
    val seconds = (totalSeconds % 60L).toInt()
    val totalMinutes = totalSeconds / 60L
    val minutes = (totalMinutes % 60L).toInt()
    val hours = (totalMinutes / 60L).toInt()

    return if (hours == 0) {
        String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centiseconds)
    } else {
        String.format(Locale.US, "%d:%02d:%02d.%02d", hours, minutes, seconds, centiseconds)
    }
}

/**
 * Split a [formatStopwatchElapsed] string for Option 2 hybrid display:
 * figurative [timeText] (`MM:SS` / `H:MM:SS`) + plain [centisecondText] (`.cc`).
 * Returns null when the string is not `….<cc>`.
 */
data class StopwatchFigurativeParts(
    val timeText: String,
    val centisecondText: String
)

fun splitStopwatchFigurativeDisplay(formatted: String): StopwatchFigurativeParts? {
    val dot = formatted.lastIndexOf('.')
    if (dot <= 0 || dot >= formatted.lastIndex) return null
    val timeText = formatted.substring(0, dot)
    val centisecondText = formatted.substring(dot)
    if (timeText.any { it != ':' && it !in '0'..'9' }) return null
    if (centisecondText.length < 2 || centisecondText[0] != '.') return null
    if (centisecondText.drop(1).any { it !in '0'..'9' }) return null
    return StopwatchFigurativeParts(timeText = timeText, centisecondText = centisecondText)
}


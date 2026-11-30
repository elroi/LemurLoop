package com.elroi.lemurloop.domain.timer

import java.util.Locale
import kotlin.math.ceil

fun deletesWhenSwipingTowardEnd(isRtl: Boolean, deltaX: Float): Boolean {
    if (deltaX == 0f) return false
    return if (isRtl) deltaX < 0f else deltaX > 0f
}

/** Keep screen on only when the setting is on and a timer is Running (do not ignore the setting). */
fun keepTimerScreenOn(timers: List<CountdownTimer>, keepScreenOnSetting: Boolean): Boolean {
    return keepScreenOnSetting && timers.any { it.phase == TimerPhase.Running }
}

fun formatCountdown(millis: Long): String {
    // Round up to whole seconds so the displayed count matches the spoken countdown, which says
    // ceil(remaining): "10" is spoken while 9.001–10.000 s remain. Flooring showed "9" for that
    // window (an off-by-one against speech) and dropped a running timer one second low the instant
    // it started. Ceil shows the full duration for the first second and "1" (never "0") in the last.
    val totalSeconds = ceil(millis.coerceAtLeast(0L) / 1_000.0).toLong()
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return "%02d:%02d:%02d".format(Locale.US, hours, minutes, seconds)
}

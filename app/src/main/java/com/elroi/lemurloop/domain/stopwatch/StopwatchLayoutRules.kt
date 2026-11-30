package com.elroi.lemurloop.domain.stopwatch

/** Keep screen on only when the setting is on and the session is Running (do not ignore the setting). */
fun keepStopwatchScreenOn(phase: StopwatchPhase, keepScreenOnSetting: Boolean): Boolean {
    return keepScreenOnSetting && phase == StopwatchPhase.Running
}

package com.elroi.lemurloop.domain.stopwatch

/** Keep screen on when the setting is on and any stopwatch is Running. */
fun keepStopwatchScreenOn(sessions: List<StopwatchSession>, keepScreenOnSetting: Boolean): Boolean {
    return keepScreenOnSetting && sessions.any { it.phase == StopwatchPhase.Running }
}

/** Bridge for single-session callers until list UI lands. */
fun keepStopwatchScreenOn(phase: StopwatchPhase, keepScreenOnSetting: Boolean): Boolean {
    return keepScreenOnSetting && phase == StopwatchPhase.Running
}

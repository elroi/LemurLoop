package com.elroi.lemurloop.domain.stopwatch

enum class StopwatchPhase {
    Idle,
    Running,
    Paused
}

data class StopwatchLap(
    val number: Int,
    val splitMillis: Long,
    val totalMillis: Long
)

data class StopwatchSession(
    val phase: StopwatchPhase,
    val accumulatedMillis: Long,
    val runStartedElapsedRealtime: Long?,
    val laps: List<StopwatchLap>
) {
    companion object {
        fun idle(): StopwatchSession = StopwatchSession(
            phase = StopwatchPhase.Idle,
            accumulatedMillis = 0L,
            runStartedElapsedRealtime = null,
            laps = emptyList()
        )
    }
}

object StopwatchLimits {
    const val MAX_LAPS = 200
}

sealed class StopwatchEdit {
    data class Applied(val session: StopwatchSession) : StopwatchEdit()
    data object Refused : StopwatchEdit()
}

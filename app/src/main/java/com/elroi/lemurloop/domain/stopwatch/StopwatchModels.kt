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
    val id: Long = 0L,
    val label: String? = null,
    val phase: StopwatchPhase,
    val accumulatedMillis: Long,
    val runStartedElapsedRealtime: Long?,
    val laps: List<StopwatchLap>
) {
    companion object {
        fun idle(id: Long = 0L, label: String? = null): StopwatchSession = StopwatchSession(
            id = id,
            label = label,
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

/** Blank / whitespace labels become unnamed (`null`). */
fun normalizeStopwatchLabel(label: String?): String? {
    val trimmed = label?.trim().orEmpty()
    return trimmed.ifEmpty { null }
}

sealed class StopwatchEdit {
    data class Applied(val session: StopwatchSession) : StopwatchEdit()
    data object Refused : StopwatchEdit()
}

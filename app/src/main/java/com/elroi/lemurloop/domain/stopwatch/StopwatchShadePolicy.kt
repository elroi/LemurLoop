package com.elroi.lemurloop.domain.stopwatch

enum class StopwatchShadeKind {
    Cancelled,
    Foreground,
    Ongoing
}

data class StopwatchShadeDecision(
    val kind: StopwatchShadeKind,
    val actionTargetId: Long?,
    val showChronometer: Boolean,
    val showActions: Boolean,
    /** B1 multi / single title body when not using chronometer-only running copy. */
    val statusSummary: String?
)

object StopwatchShadePolicy {

    fun evaluate(sessions: List<StopwatchSession>): StopwatchShadeDecision {
        val nonIdle = sessions.filter { it.phase != StopwatchPhase.Idle }
        if (nonIdle.isEmpty()) {
            return StopwatchShadeDecision(
                kind = StopwatchShadeKind.Cancelled,
                actionTargetId = null,
                showChronometer = false,
                showActions = false,
                statusSummary = null
            )
        }

        val anyRunning = nonIdle.any { it.phase == StopwatchPhase.Running }
        val kind = if (anyRunning) StopwatchShadeKind.Foreground else StopwatchShadeKind.Ongoing

        if (nonIdle.size == 1) {
            val target = nonIdle.single()
            return StopwatchShadeDecision(
                kind = kind,
                actionTargetId = target.id,
                showChronometer = target.phase == StopwatchPhase.Running,
                showActions = true,
                statusSummary = null
            )
        }

        return StopwatchShadeDecision(
            kind = kind,
            actionTargetId = null,
            showChronometer = false,
            showActions = false,
            statusSummary = multiStatusSummary(nonIdle)
        )
    }

    /** Gate B1: counts + labels only (no elapsed). */
    fun multiStatusSummary(nonIdle: List<StopwatchSession>): String {
        val running = nonIdle.count { it.phase == StopwatchPhase.Running }
        val paused = nonIdle.count { it.phase == StopwatchPhase.Paused }
        val counts = buildList {
            if (running > 0) add("$running running")
            if (paused > 0) add("$paused paused")
        }.joinToString(", ")
        val labels = nonIdle.map { session ->
            session.label?.takeIf { it.isNotBlank() } ?: "Unnamed"
        }.joinToString(", ")
        return if (labels.isEmpty()) counts else "$counts · $labels"
    }
}

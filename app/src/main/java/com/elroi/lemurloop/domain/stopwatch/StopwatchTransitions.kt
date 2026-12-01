package com.elroi.lemurloop.domain.stopwatch

object StopwatchTransitions {

    fun elapsedAt(session: StopwatchSession, nowElapsedRealtime: Long): Long {
        return when (session.phase) {
            StopwatchPhase.Idle -> 0L
            StopwatchPhase.Paused -> session.accumulatedMillis.coerceAtLeast(0L)
            StopwatchPhase.Running -> {
                val started = session.runStartedElapsedRealtime
                    ?: return session.accumulatedMillis.coerceAtLeast(0L)
                // Monotonic clock restarted (e.g. after reboot): treat as Idle elapsed.
                if (started > nowElapsedRealtime) return 0L
                (session.accumulatedMillis + (nowElapsedRealtime - started)).coerceAtLeast(0L)
            }
        }
    }

    fun reconcile(session: StopwatchSession, nowElapsedRealtime: Long): StopwatchSession {
        if (session.phase != StopwatchPhase.Running) return session
        val started = session.runStartedElapsedRealtime ?: return forceClear(session)
        if (started > nowElapsedRealtime) return forceClear(session)
        return session
    }

    fun play(session: StopwatchSession, nowElapsedRealtime: Long): StopwatchEdit {
        return when (session.phase) {
            StopwatchPhase.Idle -> StopwatchEdit.Applied(
                session.copy(
                    phase = StopwatchPhase.Running,
                    accumulatedMillis = 0L,
                    runStartedElapsedRealtime = nowElapsedRealtime,
                    laps = emptyList()
                )
            )
            StopwatchPhase.Paused -> StopwatchEdit.Applied(
                session.copy(
                    phase = StopwatchPhase.Running,
                    runStartedElapsedRealtime = nowElapsedRealtime
                )
            )
            StopwatchPhase.Running -> StopwatchEdit.Refused
        }
    }

    fun pause(session: StopwatchSession, nowElapsedRealtime: Long): StopwatchEdit {
        if (session.phase != StopwatchPhase.Running) return StopwatchEdit.Refused
        val elapsed = elapsedAt(session, nowElapsedRealtime)
        return StopwatchEdit.Applied(
            session.copy(
                phase = StopwatchPhase.Paused,
                accumulatedMillis = elapsed,
                runStartedElapsedRealtime = null
            )
        )
    }

    fun lap(session: StopwatchSession, nowElapsedRealtime: Long): StopwatchEdit {
        if (session.phase != StopwatchPhase.Running) return StopwatchEdit.Refused
        if (session.laps.size >= StopwatchLimits.MAX_LAPS) return StopwatchEdit.Refused
        val total = elapsedAt(session, nowElapsedRealtime)
        val priorTotal = session.laps.firstOrNull()?.totalMillis ?: 0L
        val split = (total - priorTotal).coerceAtLeast(0L)
        val lap = StopwatchLap(
            number = session.laps.size + 1,
            splitMillis = split,
            totalMillis = total
        )
        return StopwatchEdit.Applied(
            session.copy(
                accumulatedMillis = total,
                runStartedElapsedRealtime = nowElapsedRealtime,
                laps = listOf(lap) + session.laps
            )
        )
    }

    fun reset(session: StopwatchSession): StopwatchEdit {
        if (session.phase != StopwatchPhase.Paused) return StopwatchEdit.Refused
        return StopwatchEdit.Applied(StopwatchSession.idle(id = session.id, label = session.label))
    }

    fun forceClear(session: StopwatchSession): StopwatchSession {
        return StopwatchSession.idle(id = session.id, label = session.label)
    }
}

package com.elroi.lemurloop.domain.stopwatch

/**
 * Hybrid shade: FGS while any Running, plain ongoing while only Paused, cancelled while all Idle.
 * Multi non-idle uses Gate B1 status-only copy (no chronometer / actions).
 */
interface StopwatchSessionShade {
    suspend fun sync(sessions: List<StopwatchSession>)
    suspend fun stopAndCancel()
}

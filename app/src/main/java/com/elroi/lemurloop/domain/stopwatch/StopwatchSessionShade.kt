package com.elroi.lemurloop.domain.stopwatch

/**
 * Hybrid shade: FGS while Running, plain ongoing while Paused, cancelled while Idle.
 */
interface StopwatchSessionShade {
    suspend fun sync(session: StopwatchSession)
    suspend fun stopAndCancel()
}

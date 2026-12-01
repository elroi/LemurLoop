package com.elroi.lemurloop.data.stopwatch

import android.content.Context
import android.os.SystemClock
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.StopwatchSessionShade
import com.elroi.lemurloop.domain.stopwatch.StopwatchShadeKind
import com.elroi.lemurloop.domain.stopwatch.StopwatchShadePolicy
import com.elroi.lemurloop.service.StopwatchSessionService

/**
 * List-aware hybrid shade (G1 + multi): FGS while any Running; plain ongoing while only Paused /
 * multi status-only; cancel when all Idle. Never uses `dataSync`. Soft: no background self-revive.
 */
class AndroidStopwatchSessionShade(
    private val context: Context
) : StopwatchSessionShade {

    override suspend fun sync(sessions: List<StopwatchSession>) {
        val decision = StopwatchShadePolicy.evaluate(sessions)
        when (decision.kind) {
            StopwatchShadeKind.Cancelled -> stopAndCancel()
            StopwatchShadeKind.Foreground -> {
                // Service owns startForeground + notification id 223 (list-aware).
                StopwatchSessionService.start(context.applicationContext)
            }
            StopwatchShadeKind.Ongoing -> {
                StopwatchSessionService.stop(context.applicationContext)
                StopwatchNotificationHelper.post(
                    context.applicationContext,
                    sessions,
                    SystemClock.elapsedRealtime()
                )
            }
        }
    }

    override suspend fun stopAndCancel() {
        StopwatchSessionService.stop(context.applicationContext)
        StopwatchNotificationHelper.cancel(context.applicationContext)
    }
}

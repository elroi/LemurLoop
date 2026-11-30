package com.elroi.lemurloop.data.stopwatch

import android.content.Context
import android.os.SystemClock
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.StopwatchSessionShade
import com.elroi.lemurloop.service.StopwatchSessionService

/**
 * Hybrid shade (G1): FGS while Running; plain ongoing NotificationManager post while Paused;
 * cancel + stop service while Idle. Never uses `dataSync`.
 */
class AndroidStopwatchSessionShade(
    private val context: Context
) : StopwatchSessionShade {

    override suspend fun sync(session: StopwatchSession) {
        when (session.phase) {
            StopwatchPhase.Running -> {
                // Service owns startForeground + notification id 223.
                StopwatchSessionService.start(context.applicationContext)
            }
            StopwatchPhase.Paused -> {
                StopwatchSessionService.stop(context.applicationContext)
                StopwatchNotificationHelper.postPaused(
                    context.applicationContext,
                    session,
                    SystemClock.elapsedRealtime()
                )
            }
            StopwatchPhase.Idle -> {
                stopAndCancel()
            }
        }
    }

    override suspend fun stopAndCancel() {
        StopwatchSessionService.stop(context.applicationContext)
        StopwatchNotificationHelper.cancel(context.applicationContext)
    }
}

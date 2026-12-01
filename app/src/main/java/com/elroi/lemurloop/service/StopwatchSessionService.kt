package com.elroi.lemurloop.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.ServiceCompat
import com.elroi.lemurloop.data.stopwatch.StopwatchNotificationHelper
import com.elroi.lemurloop.domain.repository.StopwatchRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchNotification
import com.elroi.lemurloop.domain.stopwatch.StopwatchShadeKind
import com.elroi.lemurloop.domain.stopwatch.StopwatchShadePolicy
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.runBlocking

/**
 * Foreground service while **any** stopwatch is Running (list-aware).
 *
 * FGS type is [ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE] (never `dataSync`).
 * Soft restore: [START_NOT_STICKY] — no background self-revive after process death.
 */
@AndroidEntryPoint
class StopwatchSessionService : Service() {

    @Inject lateinit var repository: StopwatchRepository

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val sessions = runBlocking { repository.getAll() }
        val decision = StopwatchShadePolicy.evaluate(sessions)
        if (decision.kind != StopwatchShadeKind.Foreground) {
            stopSelf()
            return START_NOT_STICKY
        }
        val notification = StopwatchNotificationHelper.build(
            this,
            sessions,
            SystemClock.elapsedRealtime()
        )
        // startForeground before any further work (G1 / Android FGS contract).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                StopwatchNotification.ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                StopwatchNotification.ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(StopwatchNotification.ID, notification)
        }
        return START_NOT_STICKY
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, StopwatchSessionService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, StopwatchSessionService::class.java))
        }
    }
}

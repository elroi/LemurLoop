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
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.runBlocking

/**
 * Foreground service **only while Running**.
 *
 * FGS type is [ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE] (never `dataSync`).
 * Play Console must declare the special-use subtype matching the manifest property.
 */
@AndroidEntryPoint
class StopwatchSessionService : Service() {

    @Inject lateinit var repository: StopwatchRepository

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val session = runBlocking { repository.get() }
        if (session.phase != StopwatchPhase.Running) {
            stopSelf()
            return START_NOT_STICKY
        }
        val notification = StopwatchNotificationHelper.build(
            this,
            session,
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
        return START_STICKY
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

package com.elroi.lemurloop.data.stopwatch

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.elroi.lemurloop.MainActivity
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.stopwatch.StopwatchActionIntents
import com.elroi.lemurloop.domain.stopwatch.StopwatchIntentSpec
import com.elroi.lemurloop.domain.stopwatch.StopwatchIntents
import com.elroi.lemurloop.domain.stopwatch.StopwatchLimits
import com.elroi.lemurloop.domain.stopwatch.StopwatchNotification
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.StopwatchShadeDecision
import com.elroi.lemurloop.domain.stopwatch.StopwatchShadeKind
import com.elroi.lemurloop.domain.stopwatch.StopwatchShadePolicy
import com.elroi.lemurloop.domain.stopwatch.StopwatchTransitions
import com.elroi.lemurloop.domain.stopwatch.formatStopwatchElapsed
import com.elroi.lemurloop.receiver.StopwatchActionReceiver

object StopwatchNotificationHelper {

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            StopwatchNotification.CHANNEL_ID,
            context.getString(R.string.stopwatch_notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    fun build(
        context: Context,
        sessions: List<StopwatchSession>,
        nowElapsedRealtime: Long
    ): Notification {
        ensureChannel(context)
        val decision = StopwatchShadePolicy.evaluate(sessions)
        val contentIntent = contentPendingIntent(context)
        val builder = NotificationCompat.Builder(context, StopwatchNotification.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle(context.getString(R.string.stopwatch_notification_title))
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        when {
            decision.kind == StopwatchShadeKind.Cancelled -> {
                builder
                    .setContentText(formatStopwatchElapsed(0L))
                    .setUsesChronometer(false)
            }
            decision.showActions && decision.actionTargetId != null -> {
                val target = sessions.first { it.id == decision.actionTargetId }
                applySingleTarget(context, builder, target, nowElapsedRealtime, decision)
            }
            else -> {
                builder
                    .setContentText(decision.statusSummary.orEmpty())
                    .setUsesChronometer(false)
                    .setShowWhen(false)
            }
        }
        return builder.build()
    }

    fun post(context: Context, sessions: List<StopwatchSession>, nowElapsedRealtime: Long) {
        if (!canPost(context)) return
        val notification = build(context, sessions, nowElapsedRealtime)
        try {
            NotificationManagerCompat.from(context).notify(StopwatchNotification.ID, notification)
        } catch (_: SecurityException) {
            // G4 degraded: in-app works without shade.
        }
    }

    fun cancel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.cancel(StopwatchNotification.ID)
    }

    fun canPost(context: Context): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun applySingleTarget(
        context: Context,
        builder: NotificationCompat.Builder,
        session: StopwatchSession,
        nowElapsedRealtime: Long,
        decision: StopwatchShadeDecision
    ) {
        val elapsed = StopwatchTransitions.elapsedAt(session, nowElapsedRealtime)
        when (session.phase) {
            StopwatchPhase.Running -> {
                val wallWhen = System.currentTimeMillis() - elapsed
                builder
                    .setContentText(context.getString(R.string.stopwatch_notification_running))
                    .setUsesChronometer(decision.showChronometer)
                    .setWhen(wallWhen)
                    .setShowWhen(decision.showChronometer)
                    .addAction(
                        0,
                        context.getString(R.string.stopwatch_action_pause),
                        actionPendingIntent(context, StopwatchActionIntents.pause(session.id))
                    )
                if (session.laps.size < StopwatchLimits.MAX_LAPS) {
                    builder.addAction(
                        0,
                        context.getString(R.string.stopwatch_action_lap),
                        actionPendingIntent(context, StopwatchActionIntents.lap(session.id))
                    )
                }
            }
            StopwatchPhase.Paused -> {
                builder
                    .setContentText(
                        context.getString(
                            R.string.stopwatch_notification_paused,
                            formatStopwatchElapsed(elapsed)
                        )
                    )
                    .setUsesChronometer(false)
                    .setShowWhen(false)
                    .addAction(
                        0,
                        context.getString(R.string.stopwatch_action_resume),
                        actionPendingIntent(context, StopwatchActionIntents.resume(session.id))
                    )
                    .addAction(
                        0,
                        context.getString(R.string.stopwatch_action_reset),
                        actionPendingIntent(context, StopwatchActionIntents.reset(session.id))
                    )
            }
            StopwatchPhase.Idle -> {
                builder
                    .setContentText(formatStopwatchElapsed(0L))
                    .setUsesChronometer(false)
            }
        }
    }

    private fun contentPendingIntent(context: Context): PendingIntent {
        val spec = StopwatchIntents.show()
        val intent = Intent(context, MainActivity::class.java).apply {
            action = spec.action
            data = android.net.Uri.parse(spec.dataUri)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(StopwatchIntents.EXTRA_OPEN_STOPWATCH_TAB, true)
        }
        return PendingIntent.getActivity(
            context,
            spec.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun actionPendingIntent(context: Context, spec: StopwatchIntentSpec): PendingIntent {
        val intent = Intent(context, StopwatchActionReceiver::class.java).apply {
            action = spec.action
            data = android.net.Uri.parse(spec.dataUri)
            putExtra(StopwatchActionIntents.EXTRA_STOPWATCH_ID, spec.stopwatchId ?: 0L)
        }
        return PendingIntent.getBroadcast(
            context,
            spec.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

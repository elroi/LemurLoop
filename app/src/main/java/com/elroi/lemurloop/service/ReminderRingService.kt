package com.elroi.lemurloop.service

import android.app.ActivityManager
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.elroi.lemurloop.R
import com.elroi.lemurloop.data.reminder.ReminderAlertNotifications
import com.elroi.lemurloop.domain.reminder.ReminderAlertPlan
import com.elroi.lemurloop.domain.reminder.ReminderAlertPlanner
import com.elroi.lemurloop.domain.reminder.ReminderIntents
import com.elroi.lemurloop.domain.reminder.ReminderLaunch
import com.elroi.lemurloop.domain.reminder.ReminderNotification
import com.elroi.lemurloop.domain.reminder.ReminderPlayback
import com.elroi.lemurloop.domain.reminder.ReminderRingController
import com.elroi.lemurloop.domain.reminder.ReminderSurface
import com.elroi.lemurloop.domain.repository.ReminderRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Short one-shot sound and vibration for Medium/High reminders.
 * Does not loop and does not use [AlarmService].
 */
@AndroidEntryPoint
class ReminderRingService : Service() {

    @Inject lateinit var repository: ReminderRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var timeout: Runnable? = null
    private var ended = false
    private var foregroundStarted = false
    private var activePlan: ReminderAlertPlan? = null
    private var activeTitle: String = ""

    private val controller = ReminderRingController(
        play = { activePlan?.let { beginCue(it) } },
        stopPlayback = { releaseCue() }
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val reminderId = intent?.getLongExtra(ReminderIntents.EXTRA_REMINDER_ID, -1L) ?: -1L
        if (intent?.action == ACTION_STOP || reminderId < 0L) {
            val active = controller.activeReminderId
            if (active == null || reminderId < 0L || active == reminderId) {
                stopEverything(reminderId)
            } else {
                ReminderAlertNotifications.cancel(this, reminderId)
            }
            return START_NOT_STICKY
        }
        val plan = planFrom(intent!!)
        activePlan = plan
        activeTitle = getString(R.string.reminder_notification_default_title)
        startInForeground(reminderId, activeTitle, plan)
        if (ReminderAlertPlanner.openBannerWhileUiInFront(plan, uiInForeground())) {
            openBanner(reminderId, plan)
        }
        controller.start(reminderId, plan)
        scope.launch {
            val loaded = repository.getById(reminderId)?.title?.takeIf { it.isNotBlank() } ?: return@launch
            mainHandler.post {
                if (controller.activeReminderId != reminderId) return@post
                activeTitle = loaded
                val current = activePlan ?: return@post
                if (!ended) {
                    startInForeground(reminderId, loaded, current)
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        releaseCue()
        scope.cancel()
        super.onDestroy()
    }

    private fun startInForeground(reminderId: Long, title: String, plan: ReminderAlertPlan) {
        val notification = ReminderAlertNotifications.build(this, reminderId, title, plan)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                ReminderNotification.RING_ID,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(ReminderNotification.RING_ID, notification)
        }
        foregroundStarted = true
    }

    private fun beginCue(plan: ReminderAlertPlan) {
        ended = false
        releaseCue()
        if (plan.vibrate) {
            vibrateOnce()
        }
        if (plan.playSound) {
            val custom = plan.soundUri?.takeIf { it.isNotBlank() }?.let(Uri::parse)
            val opened = if (custom != null) openPlayer(custom) else false
            if (!opened) {
                val fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                if (fallback != null) openPlayer(fallback)
            }
        }
        val wait = plan.maxPlaybackMillis.coerceAtMost(ReminderPlayback.MAX_ONE_SHOT_MILLIS)
        val task = Runnable { onNaturalEnd() }
        timeout = task
        mainHandler.postDelayed(task, wait)
    }

    private fun openPlayer(uri: Uri): Boolean {
        val created = MediaPlayer()
        return try {
            created.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            created.setDataSource(this, uri)
            created.isLooping = false
            created.setOnCompletionListener { onNaturalEnd() }
            created.prepare()
            created.start()
            player = created
            true
        } catch (_: Exception) {
            created.release()
            false
        }
    }

    private fun vibrateOnce() {
        val effect = VibrationEffect.createOneShot(VIBRATE_MILLIS, VibrationEffect.DEFAULT_AMPLITUDE)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(VibratorManager::class.java)
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Vibrator::class.java)
        }
        vibrator = resolved
        resolved.vibrate(effect)
    }

    private fun onNaturalEnd() {
        if (ended) return
        ended = true
        val id = controller.activeReminderId
        val plan = activePlan
        val title = activeTitle
        controller.onPlaybackComplete()
        if (foregroundStarted) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            foregroundStarted = false
        }
        if (id != null && plan != null) {
            ReminderAlertNotifications.post(
                this,
                id,
                title,
                ReminderAlertPlanner.lingerAfterCue(plan)
            )
        }
        stopSelf()
    }

    private fun stopEverything(reminderId: Long) {
        ended = true
        if (controller.activeReminderId != null) {
            controller.onDismiss()
        } else {
            releaseCue()
        }
        if (reminderId >= 0L) {
            ReminderAlertNotifications.cancel(this, reminderId)
        }
        if (foregroundStarted) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            foregroundStarted = false
        }
        stopSelf()
    }

    private fun releaseCue() {
        timeout?.let { mainHandler.removeCallbacks(it) }
        timeout = null
        player?.run {
            setOnCompletionListener(null)
            runCatching { stop() }
            release()
        }
        player = null
        vibrator?.cancel()
        vibrator = null
    }

    private fun uiInForeground(): Boolean {
        val state = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(state)
        return state.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
    }

    private fun openBanner(reminderId: Long, plan: ReminderAlertPlan) {
        val className = plan.activityClassName ?: return
        val intent = Intent(ReminderIntents.SHOW_ACTION).apply {
            setClassName(this@ReminderRingService, className)
            data = Uri.parse(ReminderIntents.dataUri(reminderId))
            putExtra(ReminderIntents.EXTRA_REMINDER_ID, reminderId)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun planFrom(intent: Intent): ReminderAlertPlan {
        val surface = runCatching {
            ReminderSurface.valueOf(intent.getStringExtra(EXTRA_SURFACE) ?: ReminderSurface.MEDIUM_BANNER.name)
        }.getOrDefault(ReminderSurface.MEDIUM_BANNER)
        val launch = runCatching {
            ReminderLaunch.valueOf(intent.getStringExtra(EXTRA_LAUNCH) ?: ReminderLaunch.HEADS_UP_TAP.name)
        }.getOrDefault(ReminderLaunch.HEADS_UP_TAP)
        return ReminderAlertPlan(
            surface = surface,
            launch = launch,
            activityClassName = intent.getStringExtra(EXTRA_ACTIVITY),
            startRingService = true,
            playSound = intent.getBooleanExtra(EXTRA_PLAY_SOUND, false),
            soundUri = intent.getStringExtra(EXTRA_SOUND_URI),
            vibrate = intent.getBooleanExtra(EXTRA_VIBRATE, false),
            looping = false,
            maxPlaybackMillis = intent.getLongExtra(EXTRA_MAX_MILLIS, ReminderPlayback.MAX_ONE_SHOT_MILLIS)
        )
    }

    companion object {
        const val ACTION_START = "com.elroi.lemurloop.action.REMINDER_RING_START"
        const val ACTION_STOP = "com.elroi.lemurloop.action.REMINDER_RING_STOP"
        const val EXTRA_LAUNCH = "com.elroi.lemurloop.extra.REMINDER_LAUNCH"
        const val EXTRA_SURFACE = "com.elroi.lemurloop.extra.REMINDER_SURFACE"
        const val EXTRA_PLAY_SOUND = "com.elroi.lemurloop.extra.REMINDER_PLAY_SOUND"
        const val EXTRA_SOUND_URI = "com.elroi.lemurloop.extra.REMINDER_SOUND_URI"
        const val EXTRA_VIBRATE = "com.elroi.lemurloop.extra.REMINDER_VIBRATE"
        const val EXTRA_ACTIVITY = "com.elroi.lemurloop.extra.REMINDER_ACTIVITY"
        const val EXTRA_MAX_MILLIS = "com.elroi.lemurloop.extra.REMINDER_MAX_MILLIS"
        private const val VIBRATE_MILLIS = 400L
    }
}

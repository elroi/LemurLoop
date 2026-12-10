package com.elroi.lemurloop.ui.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.reminder.ReminderIntents
import com.elroi.lemurloop.domain.reminder.ReminderShowingSession
import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.service.ReminderRingService
import com.elroi.lemurloop.ui.theme.LemurLoopTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Medium reminder: bottom banner over a translucent window.
 * Locked-screen show is via full-screen intent; this activity does not draw over other apps.
 */
@AndroidEntryPoint
class ReminderAlertActivity : ComponentActivity() {

    @Inject lateinit var repository: ReminderRepository
    @Inject lateinit var showingSession: ReminderShowingSession

    private var stopped = false
    private var showingHandle: ReminderShowingSession.Handle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialId = reminderId(intent)
        showingHandle = showingSession.register(initialId) { finish() }
        showOnLockScreen()
        setContent {
            LemurLoopTheme {
                var title by remember { mutableStateOf("") }
                LaunchedEffect(initialId) {
                    title = loadTitle(initialId)
                }
                ReminderBanner(
                    title = title.ifBlank { stringResource(R.string.reminder_notification_default_title) },
                    onDismiss = { dismiss() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        recreate()
    }

    override fun onDestroy() {
        showingHandle?.let { showingSession.unregister(it) }
        showingHandle = null
        if (isFinishing) {
            stopRing()
        }
        super.onDestroy()
    }

    private suspend fun loadTitle(id: Long): String {
        if (id < 0L) return getString(R.string.reminder_notification_default_title)
        val row = withContext(Dispatchers.IO) { repository.getById(id) }
        return row?.title?.ifBlank { null } ?: getString(R.string.reminder_notification_default_title)
    }

    private fun dismiss() {
        stopRing()
        finish()
    }

    private fun stopRing() {
        if (stopped) return
        stopped = true
        val id = reminderId(intent)
        startService(
            Intent(this, ReminderRingService::class.java).apply {
                action = ReminderRingService.ACTION_STOP
                putExtra(ReminderIntents.EXTRA_REMINDER_ID, id)
            }
        )
    }

    private fun showOnLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
    }

    private fun reminderId(source: Intent?): Long {
        if (source == null) return -1L
        return ReminderIntents.reminderIdOf(
            source.getLongExtra(ReminderIntents.EXTRA_REMINDER_ID, -1L),
            source.dataString
        ) ?: -1L
    }
}

@Composable
private fun ReminderBanner(title: String, onDismiss: () -> Unit) {
    val dismissLabel = stringResource(R.string.reminder_notification_dismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(dismissLabel)
                }
            }
        }
    }
}

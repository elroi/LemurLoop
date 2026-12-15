package com.elroi.lemurloop.ui.screen.stopwatch

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.stopwatch.StopwatchLap
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.StopwatchTransitions
import com.elroi.lemurloop.domain.stopwatch.formatStopwatchElapsed
import com.elroi.lemurloop.ui.navigation.Screen
import com.elroi.lemurloop.ui.screen.timer.KeepTimerScreenOn
import com.elroi.lemurloop.ui.theme.LemurLoopTheme
import com.elroi.lemurloop.ui.viewmodel.StopwatchViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopwatchDetailScreen(
    stopwatchId: Long,
    navController: NavHostController,
    onBack: () -> Unit
) {
    val parent = remember(navController) { navController.getBackStackEntry(Screen.Stopwatch.route) }
    val viewModel: StopwatchViewModel = hiltViewModel(parent)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val session = state.sessions.firstOrNull { it.id == stopwatchId }

    LaunchedEffect(state.ready, session) {
        if (state.ready && session == null) onBack()
    }
    BackHandler(onBack = onBack)

    var renameOpen by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        session?.label?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.stopwatch_unnamed)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { renameOpen = true }) {
                        Text(stringResource(R.string.stopwatch_rename))
                    }
                }
            )
        }
    ) { padding ->
        if (session != null) {
            StopwatchDetailBody(
                session = session,
                keepScreenOn = state.keepScreenOn,
                canLap = state.canLap(session),
                modifier = Modifier.padding(padding),
                onPlay = { viewModel.play(session.id) },
                onPause = { viewModel.pause(session.id) },
                onLap = { viewModel.lap(session.id) },
                onReset = { viewModel.reset(session.id) },
                onDelete = { showDeleteConfirm = true }
            )
        }
    }

    if (showDeleteConfirm && session != null) {
        val sessionId = session.id
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.stopwatch_delete_title)) },
            text = { Text(stringResource(R.string.stopwatch_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteFromEditor(sessionId)
                    onBack()
                }) {
                    Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }

    if (renameOpen && session != null) {
        RenameStopwatchDialog(
            initial = session.label.orEmpty(),
            onDismiss = { renameOpen = false },
            onSave = { label ->
                viewModel.setLabel(session.id, label)
                renameOpen = false
            }
        )
    }
}

@Composable
private fun StopwatchDetailBody(
    session: StopwatchSession,
    keepScreenOn: Boolean,
    canLap: Boolean,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit
) {
    var nowElapsed by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(session.phase) {
        if (session.phase != StopwatchPhase.Running) {
            nowElapsed = SystemClock.elapsedRealtime()
            return@LaunchedEffect
        }
        while (isActive) {
            withFrameNanos { }
            nowElapsed = SystemClock.elapsedRealtime()
            delay(16L)
        }
    }
    val elapsed = StopwatchTransitions.elapsedAt(session, nowElapsed)

    KeepTimerScreenOn(keepScreenOn)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StopwatchDigits(
            text = formatStopwatchElapsed(elapsed),
            figurativeHybrid = true
        )
        StopwatchControls(
            phase = session.phase,
            canLap = canLap,
            onPlay = onPlay,
            onPause = onPause,
            onLap = onLap,
            onReset = onReset
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (session.laps.isNotEmpty()) {
            Text(
                text = stringResource(R.string.stopwatch_laps_count, session.laps.size),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            LapList(laps = session.laps)
        }
        OutlinedButton(onClick = onDelete) {
            Text(stringResource(R.string.stopwatch_delete))
        }
    }
}

@Composable
private fun RenameStopwatchDialog(
    initial: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var label by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.stopwatch_rename)) },
        text = {
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                singleLine = true,
                label = { Text(stringResource(R.string.stopwatch_label_hint)) }
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(label) }) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun StopwatchDetailPreview() {
    LemurLoopTheme {
        StopwatchDetailBody(
            session = StopwatchSession(
                id = 1L,
                label = "Cooking",
                phase = StopwatchPhase.Paused,
                accumulatedMillis = 65_432L,
                runStartedElapsedRealtime = null,
                laps = listOf(
                    StopwatchLap(1, 30_000L, 30_000L),
                    StopwatchLap(2, 35_432L, 65_432L)
                )
            ),
            keepScreenOn = false,
            canLap = false,
            onPlay = {},
            onPause = {},
            onLap = {},
            onReset = {},
            onDelete = {}
        )
    }
}

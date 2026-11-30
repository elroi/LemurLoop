package com.elroi.lemurloop.ui.screen.stopwatch

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.stopwatch.StopwatchLap
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchTransitions
import com.elroi.lemurloop.domain.stopwatch.formatStopwatchElapsed
import com.elroi.lemurloop.ui.screen.timer.KeepTimerScreenOn
import com.elroi.lemurloop.ui.viewmodel.StopwatchViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopwatchScreen(
    onOpenSettings: () -> Unit,
    viewModel: StopwatchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var nowElapsed by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }

    // Frame / ≤16–20 ms tick only while this tab is composed and Running.
    LaunchedEffect(state.session.phase) {
        if (state.session.phase != StopwatchPhase.Running) {
            nowElapsed = SystemClock.elapsedRealtime()
            return@LaunchedEffect
        }
        while (isActive) {
            withFrameNanos { }
            nowElapsed = SystemClock.elapsedRealtime()
            delay(16L)
        }
    }

    val elapsed = StopwatchTransitions.elapsedAt(state.session, nowElapsed)
    val digits = formatStopwatchElapsed(elapsed)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_tab_stopwatch)) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = stringResource(R.string.content_desc_stopwatch_settings)
                        )
                    }
                }
            )
        }
    ) { padding ->
        KeepTimerScreenOn(state.keepScreenOn)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            StopwatchDigits(text = digits)
            Spacer(modifier = Modifier.height(32.dp))
            StopwatchControls(
                phase = state.session.phase,
                canLap = state.canLap,
                onPlay = viewModel::play,
                onPause = viewModel::pause,
                onLap = viewModel::lap,
                onReset = viewModel::reset
            )
            Spacer(modifier = Modifier.height(24.dp))
            LapList(laps = state.session.laps)
        }
    }
}

@Composable
private fun StopwatchDigits(text: String) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun StopwatchControls(
    phase: StopwatchPhase,
    canLap: Boolean,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (phase) {
            StopwatchPhase.Idle -> {
                Button(onClick = onPlay) { Text(stringResource(R.string.stopwatch_play)) }
            }
            StopwatchPhase.Running -> {
                Button(onClick = onPause) { Text(stringResource(R.string.stopwatch_pause)) }
                OutlinedButton(onClick = onLap, enabled = canLap) {
                    Text(stringResource(R.string.stopwatch_lap))
                }
            }
            StopwatchPhase.Paused -> {
                Button(onClick = onPlay) { Text(stringResource(R.string.stopwatch_resume)) }
                OutlinedButton(onClick = onReset) { Text(stringResource(R.string.stopwatch_reset)) }
            }
        }
    }
}

@Composable
private fun LapList(laps: List<StopwatchLap>) {
    if (laps.isEmpty()) return
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(laps, key = { it.number }) { lap ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.stopwatch_lap_number, lap.number))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formatStopwatchElapsed(lap.splitMillis),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formatStopwatchElapsed(lap.totalMillis),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }
        }
    }
}

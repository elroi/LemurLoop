package com.elroi.lemurloop.ui.screen.timer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitRole
import com.elroi.lemurloop.ui.navigation.Screen
import com.elroi.lemurloop.ui.viewmodel.TimerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerFocusScreen(
    timerId: Long,
    navController: NavHostController,
    onBack: () -> Unit
) {
    val parent = remember(navController) { navController.getBackStackEntry(Screen.Timer.route) }
    val viewModel: TimerViewModel = hiltViewModel(parent)
    val state by viewModel.state.collectAsStateWithLifecycle()
    val timer = state.timers.firstOrNull { it.id == timerId }
    LaunchedEffect(state.ready, timer) {
        if (state.ready && timer == null) onBack()
    }
    BackHandler(onBack = onBack)
    val keepOn = state.keepScreenOn
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(timer?.label?.ifBlank { stringResource(R.string.timer_title) } ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.btn_cancel))
                    }
                }
            )
        }
    ) { padding ->
        if (timer != null) {
            // Keep-screen-on must not sit inside the spaced Column: when Running it
            // composes a 0.dp child that still receives spacedBy(16.dp) and pushes digits down.
            KeepTimerScreenOn(keepOn)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TimerDigits(
                    text = countdownText(timer, state.nowEpochMillis),
                    style = MaterialTheme.typography.displayLarge,
                    role = FigurativeDigitRole.TimerFocus,
                    modifier = Modifier.fillMaxWidth()
                )
                TimerActions(
                    timer = timer,
                    onPause = { viewModel.pause(timer.id) },
                    onPlay = { viewModel.play(timer.id) },
                    onAddMinute = { viewModel.addOneMinute(timer.id) },
                    onRefresh = { viewModel.refresh(timer.id) },
                    onDismiss = viewModel::dismissRinging
                )
                VoiceCueOverridesSection(
                    startOverride = timer.voiceCueStartOverride,
                    midOverride = timer.voiceCueMidRemainingOverride,
                    lastTenOverride = timer.voiceCueLastTenOverride,
                    onStartChange = { viewModel.setVoiceCueStartOverride(timer.id, it) },
                    onMidChange = { viewModel.setVoiceCueMidRemainingOverride(timer.id, it) },
                    onLastTenChange = { viewModel.setVoiceCueLastTenOverride(timer.id, it) }
                )
            }
        }
    }
}

@Composable
private fun VoiceCueOverridesSection(
    startOverride: Boolean?,
    midOverride: Boolean?,
    lastTenOverride: Boolean?,
    onStartChange: (Boolean?) -> Unit,
    onMidChange: (Boolean?) -> Unit,
    onLastTenChange: (Boolean?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val title = stringResource(R.string.timer_voice_cue_overrides)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = { expanded = !expanded })
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(title, style = MaterialTheme.typography.titleMedium)
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                VoiceCueOverrideRow(
                    label = stringResource(R.string.timer_voice_cue_start),
                    value = startOverride,
                    onChange = onStartChange
                )
                VoiceCueOverrideRow(
                    label = stringResource(R.string.timer_voice_cue_mid_remaining),
                    value = midOverride,
                    onChange = onMidChange
                )
                VoiceCueOverrideRow(
                    label = stringResource(R.string.timer_voice_cue_last_ten),
                    value = lastTenOverride,
                    onChange = onLastTenChange
                )
            }
        }
    }
}

@Composable
private fun VoiceCueOverrideRow(
    label: String,
    value: Boolean?,
    onChange: (Boolean?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = value == null,
                onClick = { onChange(null) },
                label = { Text(stringResource(R.string.timer_voice_cue_inherit)) }
            )
            FilterChip(
                selected = value == true,
                onClick = { onChange(true) },
                label = { Text(stringResource(R.string.timer_voice_cue_on)) }
            )
            FilterChip(
                selected = value == false,
                onClick = { onChange(false) },
                label = { Text(stringResource(R.string.timer_voice_cue_off)) }
            )
        }
    }
}

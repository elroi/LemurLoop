package com.elroi.lemurloop.ui.screen.alarm

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.alarm.QuickAlarmDuration
import com.elroi.lemurloop.ui.viewmodel.QuickAlarmSettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAlarmSettingsScreen(
    onBack: () -> Unit,
    viewModel: QuickAlarmSettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    var labelDraft by remember { mutableStateOf(settings.defaultLabel) }
    var durationEditor by remember { mutableStateOf<DurationEditorTarget?>(null) }

    LaunchedEffect(settings.defaultLabel) {
        labelDraft = settings.defaultLabel
    }

    fun commitLabel() {
        val trimmed = labelDraft.trim()
        labelDraft = trimmed
        if (trimmed != settings.defaultLabel) {
            viewModel.setDefaultLabel(trimmed)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quick_alarm_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.btn_cancel),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.quick_alarm_settings_sheet_section),
                style = MaterialTheme.typography.titleMedium,
            )

            OutlinedTextField(
                value = labelDraft,
                onValueChange = { labelDraft = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (!state.isFocused) commitLabel()
                    },
                label = { Text(stringResource(R.string.quick_alarm_settings_default_label)) },
                placeholder = { Text(stringResource(R.string.quick_alarm_default_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        commitLabel()
                        focusManager.clearFocus()
                    },
                ),
            )

            SettingsDurationRow(
                title = stringResource(R.string.quick_alarm_settings_default_duration),
                totalMinutes = settings.defaultDurationMinutes,
                emptyLabel = stringResource(R.string.quick_alarm_settings_duration_empty),
                onClick = { durationEditor = DurationEditorTarget.Default },
            )

            settings.presetMinutes.forEachIndexed { index, minutes ->
                SettingsDurationRow(
                    title = stringResource(R.string.quick_alarm_settings_preset_n, index + 1),
                    totalMinutes = minutes,
                    emptyLabel = stringResource(R.string.quick_alarm_settings_duration_empty),
                    onClick = { durationEditor = DurationEditorTarget.Preset(index) },
                )
            }

            // Ring profile UI lands in PR2 — intentionally omitted here.
        }
    }

    val editor = durationEditor
    if (editor != null) {
        val initialMinutes = when (editor) {
            DurationEditorTarget.Default -> settings.defaultDurationMinutes
            is DurationEditorTarget.Preset -> settings.presetMinutes[editor.index]
        }
        QuickAlarmDurationDialog(
            initialTotalMinutes = initialMinutes,
            allowZero = true,
            onDismiss = { durationEditor = null },
            onConfirm = { minutes ->
                when (editor) {
                    DurationEditorTarget.Default -> viewModel.setDefaultDurationMinutes(minutes)
                    is DurationEditorTarget.Preset -> viewModel.setPresetMinutes(editor.index, minutes)
                }
                durationEditor = null
            },
        )
    }
}

private sealed class DurationEditorTarget {
    data object Default : DurationEditorTarget()
    data class Preset(val index: Int) : DurationEditorTarget()
}

@Composable
private fun SettingsDurationRow(
    title: String,
    totalMinutes: Int,
    emptyLabel: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (totalMinutes <= 0) emptyLabel else quickAlarmPresetLabel(totalMinutes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = if (totalMinutes <= 0) {
                emptyLabel
            } else {
                stringResource(
                    R.string.quick_alarm_duration_hhmm,
                    totalMinutes / 60,
                    totalMinutes % 60,
                )
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun QuickAlarmDurationDialog(
    initialTotalMinutes: Int,
    allowZero: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var duration by remember {
        mutableStateOf(
            if (initialTotalMinutes > 0) {
                QuickAlarmDuration.Empty.withSeededTotalMinutes(initialTotalMinutes)
            } else {
                QuickAlarmDuration.Empty
            }
        )
    }
    val canSave = allowZero || duration.canConfirm

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quick_alarm_settings_edit_duration)) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(
                        R.string.quick_alarm_duration_hhmm,
                        duration.hours,
                        duration.minutes,
                    ),
                    style = MaterialTheme.typography.displaySmall,
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Reuse sheet digit pad by inlining a minimal pad here via callbacks on sheet helpers.
                QuickAlarmSettingsDigitPad(
                    onDigit = { duration = duration.appendDigit(it) },
                    onBackspace = { duration = duration.backspace() },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(duration.totalMinutes) },
                enabled = canSave,
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}

@Composable
private fun QuickAlarmSettingsDigitPad(
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
) {
    val rows = listOf(
        listOf(1, 2, 3),
        listOf(4, 5, 6),
        listOf(7, 8, 9),
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                row.forEach { digit ->
                    TextButton(onClick = { onDigit(digit) }, modifier = Modifier.weight(1f)) {
                        Text(digit.toString(), style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { onDigit(0) }, modifier = Modifier.weight(1f)) {
                Text("0", style = MaterialTheme.typography.headlineSmall)
            }
            TextButton(onClick = onBackspace, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.content_desc_quick_alarm_backspace))
            }
        }
    }
}

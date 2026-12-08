package com.elroi.lemurloop.ui.screen.alarm

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.alarm.QuickAlarmDuration
import com.elroi.lemurloop.domain.alarm.QuickAlarmSettings
import com.elroi.lemurloop.ui.components.SettingHelpIcon
import com.elroi.lemurloop.ui.components.VibrationPatternGallery
import com.elroi.lemurloop.ui.viewmodel.QuickAlarmSettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAlarmSettingsScreen(
    onBack: () -> Unit,
    viewModel: QuickAlarmSettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    var labelDraft by remember { mutableStateOf(settings.defaultLabel) }
    var durationEditor by remember { mutableStateOf<DurationEditorTarget?>(null) }
    var soundName by remember { mutableStateOf(context.getString(R.string.settings_sound_default)) }

    LaunchedEffect(settings.defaultLabel) {
        labelDraft = settings.defaultLabel
    }

    LaunchedEffect(settings.defaultSoundUri) {
        val uri = settings.defaultSoundUri
        soundName = if (uri != null) {
            try {
                val ringtone = RingtoneManager.getRingtone(context, Uri.parse(uri))
                ringtone?.getTitle(context) ?: context.getString(R.string.settings_sound_unknown)
            } catch (_: Exception) {
                context.getString(R.string.settings_sound_custom)
            }
        } else {
            context.getString(R.string.settings_sound_default)
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode != android.app.Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri: Uri? = if (android.os.Build.VERSION.SDK_INT >= 33) {
            result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
        // Silent returns null and would map to the loud default alarm — ignore it.
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.setDefaultSoundUri(uri.toString())
    }

    val cameraPermission = Manifest.permission.CAMERA
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, cameraPermission) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        viewModel.setSmileToDismiss(granted)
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

            Text(
                stringResource(R.string.quick_alarm_settings_ring_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                stringResource(R.string.quick_alarm_settings_ring_section_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            QuickAlarmRingProfileSection(
                settings = settings,
                soundName = soundName,
                hasCameraPermission = hasCameraPermission,
                onPickRingtone = {
                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        // Guard: Silent → null URI → loud default in AlarmService.
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                        val existingUri = settings.defaultSoundUri?.let { Uri.parse(it) }
                            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                    }
                    ringtonePickerLauncher.launch(intent)
                },
                onSmileCheckedChange = { checked ->
                    if (checked) {
                        if (hasCameraPermission) {
                            viewModel.setSmileToDismiss(true)
                        } else {
                            cameraPermissionLauncher.launch(cameraPermission)
                        }
                    } else {
                        viewModel.setSmileToDismiss(false)
                    }
                },
                viewModel = viewModel,
            )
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

@Composable
private fun QuickAlarmRingProfileSection(
    settings: QuickAlarmSettings,
    soundName: String,
    hasCameraPermission: Boolean,
    onPickRingtone: () -> Unit,
    onSmileCheckedChange: (Boolean) -> Unit,
    viewModel: QuickAlarmSettingsViewModel,
) {
    val mathEnabled = settings.mathDifficulty > 0 &&
        !(settings.smileToDismiss && settings.smileFallbackMethod == "NONE")

    // ── Wake-up (sound / vibrate / gentle / snooze) ──
    SwitchRow(
        title = stringResource(R.string.settings_alarm_sound),
        subtitle = if (settings.isSoundEnabled) {
            stringResource(R.string.quick_alarm_settings_sound_on)
        } else {
            stringResource(R.string.quick_alarm_settings_sound_off)
        },
        checked = settings.isSoundEnabled,
        onCheckedChange = viewModel::setIsSoundEnabled,
    )
    SwitchRow(
        title = stringResource(R.string.settings_vibrate),
        subtitle = if (settings.isVibrate) {
            stringResource(R.string.quick_alarm_settings_vibrate_on)
        } else {
            stringResource(R.string.quick_alarm_settings_vibrate_off)
        },
        checked = settings.isVibrate,
        onCheckedChange = viewModel::setIsVibrate,
    )

    AnimatedVisibility(visible = settings.isSoundEnabled) {
        Column {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPickRingtone)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        stringResource(R.string.alarm_detail_select_sound),
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        soundName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    AnimatedVisibility(visible = settings.isSoundEnabled || settings.isVibrate) {
        Column {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SwitchRow(
                title = stringResource(R.string.settings_gentle_wake),
                subtitle = stringResource(R.string.alarm_detail_gentle_wake_desc),
                checked = settings.isGentleWake,
                onCheckedChange = viewModel::setIsGentleWake,
            )
            AnimatedVisibility(
                visible = settings.isGentleWake,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)) {
                    LabeledValueRow(
                        label = stringResource(R.string.alarm_detail_crescendo_duration),
                        value = if (settings.crescendoDurationMinutes == 0) {
                            stringResource(R.string.quick_alarm_settings_crescendo_instant)
                        } else {
                            stringResource(
                                R.string.settings_crescendo_unit_min,
                                settings.crescendoDurationMinutes,
                            )
                        },
                    )
                    Slider(
                        value = settings.crescendoDurationMinutes.toFloat(),
                        onValueChange = { viewModel.setCrescendoDurationMinutes(it.toInt()) },
                        valueRange = 0f..20f,
                        steps = 19,
                    )

                    AnimatedVisibility(visible = settings.isVibrate) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                stringResource(R.string.vibration_advanced_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            VibrationPatternGallery(
                                selectedPattern = settings.vibrationPattern,
                                onPatternSelected = viewModel::setVibrationPattern,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    stringResource(R.string.vibration_initial_gap_label),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        stringResource(
                                            R.string.vibration_initial_gap_unit,
                                            settings.vibrationCrescendoStartGapSeconds,
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                            Slider(
                                value = settings.vibrationCrescendoStartGapSeconds
                                    .coerceIn(1, 60)
                                    .toFloat(),
                                onValueChange = {
                                    viewModel.setVibrationCrescendoStartGapSeconds(it.toInt())
                                },
                                valueRange = 1f..60f,
                                steps = 59,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SwitchRow(
                title = stringResource(R.string.wizard_2_smooth_fade),
                subtitle = stringResource(R.string.alarm_detail_smooth_fade_desc),
                checked = settings.isSmoothFadeOut,
                onCheckedChange = viewModel::setIsSmoothFadeOut,
            )
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    SwitchRow(
        title = stringResource(R.string.alarm_detail_snooze_label),
        subtitle = if (settings.isSnoozeEnabled) {
            stringResource(R.string.quick_alarm_settings_snooze_on)
        } else {
            stringResource(R.string.quick_alarm_settings_snooze_off)
        },
        checked = settings.isSnoozeEnabled,
        onCheckedChange = viewModel::setIsSnoozeEnabled,
    )
    AnimatedVisibility(
        visible = settings.isSnoozeEnabled,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        Column {
            LabeledValueRow(
                label = stringResource(R.string.alarm_detail_snooze_duration),
                value = stringResource(
                    R.string.alarm_detail_snooze_min_value,
                    settings.snoozeDurationMinutes.coerceAtLeast(1),
                ),
            )
            Slider(
                value = settings.snoozeDurationMinutes.coerceIn(1, 60).toFloat(),
                onValueChange = { viewModel.setSnoozeDurationMinutes(it.toInt()) },
                valueRange = 1f..60f,
                steps = 58,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.settings_evasive_snooze),
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        SettingHelpIcon(
                            title = stringResource(R.string.alarm_detail_evasive_help_title),
                            content = stringResource(R.string.alarm_detail_evasive_help_content),
                        )
                    }
                    Text(
                        stringResource(R.string.alarm_detail_evasive_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.isEvasiveSnooze,
                    onCheckedChange = viewModel::setIsEvasiveSnooze,
                )
            }
            AnimatedVisibility(
                visible = settings.isEvasiveSnooze,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)) {
                    LabeledValueRow(
                        label = stringResource(R.string.alarm_detail_starts_moving_after),
                        value = if (settings.evasiveSnoozesBeforeMoving == 0) {
                            stringResource(R.string.alarm_detail_evasive_1st_snooze)
                        } else {
                            stringResource(
                                R.string.alarm_detail_evasive_snoozes,
                                settings.evasiveSnoozesBeforeMoving + 1,
                            )
                        },
                    )
                    Slider(
                        value = settings.evasiveSnoozesBeforeMoving.toFloat(),
                        onValueChange = { viewModel.setEvasiveSnoozesBeforeMoving(it.toInt()) },
                        valueRange = 0f..5f,
                        steps = 4,
                    )
                }
            }
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    Text(
        stringResource(R.string.alarm_detail_section_dismissal),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )

    SwitchRow(
        title = stringResource(R.string.wizard_3_math_title),
        subtitle = stringResource(R.string.wizard_3_math_desc),
        checked = mathEnabled,
        onCheckedChange = { enabled ->
            if (!enabled) {
                viewModel.setMathDifficulty(0)
            } else if (settings.mathDifficulty == 0) {
                viewModel.setMathDifficulty(1)
            }
        },
        helpTitle = stringResource(R.string.wizard_3_math_title),
        helpContent = stringResource(R.string.alarm_detail_math_help_content),
    )
    AnimatedVisibility(
        visible = mathEnabled && !settings.smileToDismiss,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        Column {
            MathDifficultyChips(
                difficulty = settings.mathDifficulty,
                onSelected = viewModel::setMathDifficulty,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                stringResource(
                    R.string.alarm_detail_math_problems_count,
                    settings.mathProblemCount,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = settings.mathProblemCount.toFloat(),
                onValueChange = { viewModel.setMathProblemCount(it.toInt()) },
                valueRange = 1f..10f,
                steps = 8,
            )
            SwitchRow(
                title = stringResource(R.string.settings_gradual_difficulty),
                subtitle = stringResource(R.string.alarm_detail_gradual_difficulty_desc),
                checked = settings.mathGraduallyIncreaseDifficulty,
                onCheckedChange = viewModel::setMathGraduallyIncreaseDifficulty,
            )
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    SwitchRow(
        title = stringResource(R.string.wizard_3_face_title),
        subtitle = stringResource(R.string.wizard_3_face_desc),
        checked = settings.smileToDismiss,
        onCheckedChange = onSmileCheckedChange,
        helpTitle = stringResource(R.string.wizard_3_face_title),
        helpContent = stringResource(R.string.wizard_3_face_help),
    )
    if (settings.smileToDismiss && !hasCameraPermission) {
        Text(
            stringResource(R.string.wizard_camera_permission_required),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
    AnimatedVisibility(
        visible = settings.smileToDismiss,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        Column(modifier = Modifier.padding(top = 8.dp)) {
            Text(
                stringResource(R.string.alarm_detail_fallback_method_label),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                stringResource(R.string.alarm_detail_fallback_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val fallbackOptions = listOf("NONE", "MATH")
                fallbackOptions.forEachIndexed { index, option ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = fallbackOptions.size,
                        ),
                        onClick = { viewModel.setSmileFallbackMethod(option) },
                        selected = settings.smileFallbackMethod == option,
                        label = {
                            Text(
                                if (option == "NONE") {
                                    stringResource(R.string.wizard_3_face_fallback_none)
                                } else {
                                    stringResource(R.string.wizard_fallback_math_short)
                                },
                            )
                        },
                    )
                }
            }
            AnimatedVisibility(
                visible = settings.smileFallbackMethod == "MATH",
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        stringResource(R.string.alarm_detail_fallback_math_difficulty),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    MathDifficultyChips(
                        difficulty = settings.mathDifficulty,
                        onSelected = viewModel::setMathDifficulty,
                    )
                }
            }
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    SwitchRow(
        title = stringResource(R.string.wizard_3_smart_check),
        subtitle = stringResource(R.string.alarm_detail_smart_check_desc),
        checked = settings.isSmartWakeupEnabled,
        onCheckedChange = viewModel::setIsSmartWakeupEnabled,
    )
    AnimatedVisibility(
        visible = settings.isSmartWakeupEnabled,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        Column(modifier = Modifier.padding(top = 8.dp)) {
            LabeledValueRow(
                label = stringResource(R.string.alarm_detail_delay_before_check),
                value = stringResource(
                    R.string.settings_crescendo_unit_min,
                    settings.wakeupCheckDelayMinutes,
                ),
            )
            Slider(
                value = settings.wakeupCheckDelayMinutes.toFloat(),
                onValueChange = { viewModel.setWakeupCheckDelayMinutes(it.toInt()) },
                valueRange = 1f..10f,
                steps = 8,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LabeledValueRow(
                label = stringResource(R.string.alarm_detail_response_timeout),
                value = stringResource(
                    R.string.settings_seconds_value,
                    settings.wakeupCheckTimeoutSeconds,
                ),
            )
            Slider(
                value = settings.wakeupCheckTimeoutSeconds.toFloat(),
                onValueChange = { viewModel.setWakeupCheckTimeoutSeconds(it.toInt()) },
                valueRange = 10f..120f,
                steps = 10,
            )
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    Text(
        stringResource(R.string.alarm_detail_section_intelligence),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
    SwitchRow(
        title = stringResource(R.string.alarm_detail_briefing_title),
        subtitle = stringResource(R.string.alarm_detail_briefing_desc),
        checked = settings.isBriefingEnabled,
        onCheckedChange = viewModel::setIsBriefingEnabled,
    )
    AnimatedVisibility(
        visible = settings.isBriefingEnabled,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        Column {
            SwitchRow(
                title = stringResource(R.string.settings_read_aloud_tts),
                subtitle = stringResource(R.string.alarm_detail_tts_desc),
                checked = settings.isTtsEnabled,
                onCheckedChange = viewModel::setIsTtsEnabled,
            )
            LabeledValueRow(
                label = stringResource(R.string.settings_briefing_timeout),
                value = stringResource(
                    R.string.settings_seconds_value,
                    settings.briefingTimeoutSeconds,
                ),
            )
            Slider(
                value = settings.briefingTimeoutSeconds.toFloat(),
                onValueChange = { viewModel.setBriefingTimeoutSeconds(it.toInt()) },
                valueRange = 10f..120f,
                steps = 11,
            )
            Text(
                stringResource(R.string.quick_alarm_settings_persona_fixed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    helpTitle: String? = null,
    helpContent: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = FontWeight.Medium)
                if (helpTitle != null && helpContent != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    SettingHelpIcon(title = helpTitle, content = helpContent)
                }
            }
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun LabeledValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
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
            },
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
            IconButton(onClick = onBackspace, modifier = Modifier.weight(1f)) {
                Icon(
                    Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = stringResource(R.string.content_desc_quick_alarm_backspace),
                )
            }
        }
    }
}

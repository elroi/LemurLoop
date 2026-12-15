package com.elroi.lemurloop.ui.screen.reminder

import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderActiveWindow
import com.elroi.lemurloop.domain.reminder.ReminderIcon
import com.elroi.lemurloop.domain.reminder.ReminderPriority
import com.elroi.lemurloop.domain.reminder.ReminderRepeatMode
import com.elroi.lemurloop.ui.viewmodel.ReminderEditorViewModel
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private enum class EditorPicker { None, Time, DailyTime, ActiveFrom, ActiveTill }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderEditorScreen(
    onBack: () -> Unit,
    onAboutPriority: () -> Unit,
    viewModel: ReminderEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val zone = remember { ZoneId.systemDefault() }
    var picker by remember { mutableStateOf(EditorPicker.None) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showRepeat by remember { mutableStateOf(false) }
    var timeState by remember { mutableStateOf<TimePickerState?>(null) }
    RefreshNotificationsOnResume(viewModel::refreshNotifications)

    LaunchedEffect(state.savedId) {
        if (state.savedId != null) onBack()
    }
    LaunchedEffect(state.deleted) {
        if (state.deleted) onBack()
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.reminder_delete)) },
            text = { Text(stringResource(R.string.reminder_delete_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.delete()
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

    val ringtonePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode != android.app.Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri: Uri? = if (android.os.Build.VERSION.SDK_INT >= 33) {
            result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
        if (uri == null) {
            viewModel.onSoundEnabled(false)
        } else {
            viewModel.onSoundUri(uri.toString())
            viewModel.onSoundEnabled(true)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.editingExisting) {
                                R.string.reminder_editor_edit_title
                            } else {
                                R.string.reminder_editor_new_title
                            },
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                        )
                    }
                },
                actions = {
                    if (state.editingExisting && !state.loading && !state.missing) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.reminder_delete),
                            )
                        }
                    }
                    if (!state.loading && !state.missing) {
                        TextButton(onClick = viewModel::save, enabled = !state.saving) {
                            Text(stringResource(R.string.reminder_save))
                        }
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.missing -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.reminder_missing))
                }
            }
            else -> {
                val draft = state.draft
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (state.notificationsDenied) {
                        Text(
                            stringResource(R.string.reminder_wont_alert),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (windowBackwards(draft)) {
                        Text(
                            stringResource(R.string.reminder_window_invalid),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Text(stringResource(R.string.reminder_icon_heading), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReminderIcon.entries.forEach { icon ->
                            val label = stringResource(reminderIconLabelRes(icon))
                            FilterChip(
                                selected = draft.iconId == icon,
                                onClick = { viewModel.onIcon(icon) },
                                label = { Text(label) },
                                leadingIcon = {
                                    Icon(reminderIconVector(icon), contentDescription = null)
                                },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = viewModel::onTitle,
                        label = { Text(stringResource(R.string.reminder_title_label)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    ToggleRow(
                        label = stringResource(R.string.reminder_enabled),
                        checked = draft.isEnabled,
                        onCheckedChange = viewModel::onEnabled,
                    )
                    TextButton(onClick = { showRepeat = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            stringResource(R.string.reminder_repeat) + ": " + repeatLabel(draft.repeatMode),
                        )
                    }
                    RepeatFields(
                        draft = draft,
                        locale = locale,
                        onTime = {
                            timeState = TimePickerState(
                                initialHour = draft.timeOfDay?.hour ?: 9,
                                initialMinute = draft.timeOfDay?.minute ?: 0,
                                is24Hour = DateFormat.is24HourFormat(context),
                            )
                            picker = EditorPicker.Time
                        },
                        onToggleDay = viewModel::onToggleDay,
                        onDayOfMonth = viewModel::onDayOfMonth,
                        onMonthOfYear = viewModel::onMonthOfYear,
                        onIntervalHours = viewModel::onIntervalHours,
                        onAddTime = {
                            timeState = TimePickerState(
                                initialHour = 9,
                                initialMinute = 0,
                                is24Hour = DateFormat.is24HourFormat(context),
                            )
                            picker = EditorPicker.DailyTime
                        },
                        onRemoveTime = viewModel::onRemoveDailyTime,
                    )
                    ActiveDateRow(
                        label = stringResource(R.string.reminder_active_from),
                        epochMillis = draft.activeFromEpochMillis,
                        zone = zone,
                        locale = locale,
                        onPick = { picker = EditorPicker.ActiveFrom },
                        onClear = { viewModel.onActiveFrom(null) },
                    )
                    ActiveDateRow(
                        label = stringResource(R.string.reminder_active_till),
                        epochMillis = draft.activeTillEpochMillis,
                        zone = zone,
                        locale = locale,
                        onPick = { picker = EditorPicker.ActiveTill },
                        onClear = { viewModel.onActiveTill(null) },
                    )
                    Text(stringResource(R.string.reminder_priority), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReminderPriority.entries.forEach { priority ->
                            FilterChip(
                                selected = draft.priority == priority,
                                onClick = { viewModel.onPriority(priority) },
                                label = { Text(priorityLabel(priority)) },
                            )
                        }
                    }
                    TextButton(onClick = onAboutPriority) {
                        Text(stringResource(R.string.reminder_about_priority))
                    }
                    if (draft.priority != ReminderPriority.LOW) {
                        val soundLabel = soundTitle(draft.soundUri, context)
                        TextButton(
                            onClick = {
                                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                    val existing = draft.soundUri?.let(Uri::parse)
                                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing)
                                }
                                ringtonePicker.launch(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.reminder_sound) + ": " + soundLabel)
                        }
                    }
                    ToggleRow(
                        label = stringResource(
                            if (draft.isSoundEnabled) R.string.reminder_sound_on else R.string.reminder_sound_off,
                        ),
                        checked = draft.isSoundEnabled,
                        onCheckedChange = viewModel::onSoundEnabled,
                    )
                    ToggleRow(
                        label = stringResource(R.string.reminder_vibrate),
                        checked = draft.isVibrate,
                        onCheckedChange = viewModel::onVibrate,
                    )
                }
            }
        }
    }

    if (showRepeat) {
        AlertDialog(
            onDismissRequest = { showRepeat = false },
            title = { Text(stringResource(R.string.reminder_repeat)) },
            text = {
                Column {
                    ReminderRepeatMode.entries.forEach { mode ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = state.draft.repeatMode == mode,
                                    role = Role.RadioButton,
                                    onValueChange = {
                                        viewModel.onRepeatMode(mode)
                                        showRepeat = false
                                    },
                                ),
                        ) {
                            RadioButton(selected = state.draft.repeatMode == mode, onClick = null)
                            Text(repeatLabel(mode), modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRepeat = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }

    val openTime = timeState
    if ((picker == EditorPicker.Time || picker == EditorPicker.DailyTime) && openTime != null) {
        AlertDialog(
            onDismissRequest = { picker = EditorPicker.None },
            title = { Text(stringResource(R.string.reminder_time)) },
            text = { TimePicker(state = openTime) },
            confirmButton = {
                TextButton(onClick = {
                    val time = LocalTime.of(openTime.hour, openTime.minute)
                    if (picker == EditorPicker.DailyTime) viewModel.onAddDailyTime(time) else viewModel.onTime(time)
                    picker = EditorPicker.None
                }) { Text(stringResource(R.string.btn_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { picker = EditorPicker.None }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }

    if (picker == EditorPicker.ActiveFrom || picker == EditorPicker.ActiveTill) {
        val initial = when (picker) {
            EditorPicker.ActiveFrom -> state.draft.activeFromEpochMillis
            else -> state.draft.activeTillEpochMillis
        }?.let { epoch ->
            ReminderActiveWindow.localDateOf(epoch, zone)
                .atStartOfDay(java.time.ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }
        val dateState = rememberDatePickerState(initialSelectedDateMillis = initial)
        AlertDialog(
            onDismissRequest = { picker = EditorPicker.None },
            title = {
                Text(
                    stringResource(
                        if (picker == EditorPicker.ActiveFrom) {
                            R.string.reminder_active_from
                        } else {
                            R.string.reminder_active_till
                        },
                    ),
                )
            },
            text = {
                Column(
                    Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    DatePicker(state = dateState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val selected = dateState.selectedDateMillis
                    if (selected != null) {
                        val date = ReminderActiveWindow.datePickerUtcMillisToLocalDate(selected)
                        if (picker == EditorPicker.ActiveFrom) {
                            viewModel.onActiveFrom(ReminderActiveWindow.startOfDay(date, zone))
                        } else {
                            viewModel.onActiveTill(ReminderActiveWindow.endOfDay(date, zone))
                        }
                    }
                    picker = EditorPicker.None
                }) { Text(stringResource(R.string.btn_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { picker = EditorPicker.None }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepeatFields(
    draft: Reminder,
    locale: Locale,
    onTime: () -> Unit,
    onToggleDay: (Int) -> Unit,
    onDayOfMonth: (Int) -> Unit,
    onMonthOfYear: (Int) -> Unit,
    onIntervalHours: (Int) -> Unit,
    onAddTime: () -> Unit,
    onRemoveTime: (LocalTime) -> Unit,
) {
    val usesClock = draft.repeatMode != ReminderRepeatMode.SEVERAL_TIMES_A_DAY
    if (usesClock) {
        val timeLabel = draft.timeOfDay?.let { formatTime(it, locale) }
            ?: stringResource(R.string.reminder_time)
        TextButton(onClick = onTime) {
            Text(stringResource(R.string.reminder_time) + ": " + timeLabel)
        }
    }
    when (draft.repeatMode) {
        ReminderRepeatMode.WEEKLY -> {
            Text(stringResource(R.string.reminder_days), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 1, 2, 3, 4, 5, 6).forEach { day ->
                    val label = dayLabel(day)
                    FilterChip(
                        selected = day in draft.daysOfWeek,
                        onClick = { onToggleDay(day) },
                        label = { Text(label) },
                    )
                }
            }
        }
        ReminderRepeatMode.MONTHLY -> DayOfMonthSlider(draft.dayOfMonth ?: 1, onDayOfMonth)
        ReminderRepeatMode.ANNUAL -> {
            MonthSlider(draft.monthOfYear ?: 1, locale, onMonthOfYear)
            DayOfMonthSlider(draft.dayOfMonth ?: 1, onDayOfMonth)
        }
        ReminderRepeatMode.EVERY_N_HOURS -> {
            val hours = (draft.intervalHours ?: 1).coerceIn(1, 24)
            Text(stringResource(R.string.reminder_interval_hours, hours))
            Slider(
                value = hours.toFloat(),
                onValueChange = { onIntervalHours(it.roundToInt()) },
                valueRange = 1f..24f,
                steps = 22,
            )
        }
        ReminderRepeatMode.SEVERAL_TIMES_A_DAY -> {
            draft.dailyTimes.forEach { time ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(formatTime(time, locale), modifier = Modifier.weight(1f))
                    IconButton(onClick = { onRemoveTime(time) }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.reminder_remove_time),
                        )
                    }
                }
            }
            TextButton(onClick = onAddTime) {
                Text(stringResource(R.string.reminder_add_time))
            }
        }
        ReminderRepeatMode.NONE -> Unit
    }
}

@Composable
private fun DayOfMonthSlider(day: Int, onDay: (Int) -> Unit) {
    Text(stringResource(R.string.reminder_day_of_month) + ": " + day)
    Slider(
        value = day.coerceIn(1, 31).toFloat(),
        onValueChange = { onDay(it.roundToInt()) },
        valueRange = 1f..31f,
        steps = 29,
    )
}

@Composable
private fun MonthSlider(month: Int, locale: Locale, onMonth: (Int) -> Unit) {
    val name = java.time.Month.of(month.coerceIn(1, 12)).getDisplayName(TextStyle.FULL, locale)
    Text(stringResource(R.string.reminder_month) + ": " + name)
    Slider(
        value = month.coerceIn(1, 12).toFloat(),
        onValueChange = { onMonth(it.roundToInt()) },
        valueRange = 1f..12f,
        steps = 10,
    )
}

@Composable
private fun ActiveDateRow(
    label: String,
    epochMillis: Long?,
    zone: ZoneId,
    locale: Locale,
    onPick: () -> Unit,
    onClear: () -> Unit,
) {
    val value = if (epochMillis == null) {
        stringResource(R.string.reminder_unlimited)
    } else {
        ReminderActiveWindow.localDateOf(epochMillis, zone).format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale),
        )
    }
    Text(label, style = MaterialTheme.typography.titleSmall)
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onPick) { Text(value) }
        if (epochMillis != null) {
            TextButton(onClick = onClear) { Text(stringResource(R.string.reminder_clear_date)) }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = label
            }
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun repeatLabel(mode: ReminderRepeatMode): String = when (mode) {
    ReminderRepeatMode.NONE -> stringResource(R.string.reminder_repeat_none)
    ReminderRepeatMode.ANNUAL -> stringResource(R.string.reminder_repeat_annual)
    ReminderRepeatMode.MONTHLY -> stringResource(R.string.reminder_repeat_monthly)
    ReminderRepeatMode.WEEKLY -> stringResource(R.string.reminder_repeat_weekly)
    ReminderRepeatMode.EVERY_N_HOURS -> stringResource(R.string.reminder_repeat_every_n_hours)
    ReminderRepeatMode.SEVERAL_TIMES_A_DAY -> stringResource(R.string.reminder_repeat_several)
}

@Composable
private fun priorityLabel(priority: ReminderPriority): String = when (priority) {
    ReminderPriority.LOW -> stringResource(R.string.reminder_priority_low)
    ReminderPriority.MEDIUM -> stringResource(R.string.reminder_priority_medium)
    ReminderPriority.HIGH -> stringResource(R.string.reminder_priority_high)
}

@Composable
private fun dayLabel(isoDay: Int): String = when (isoDay) {
    1 -> stringResource(R.string.day_mon)
    2 -> stringResource(R.string.day_tue)
    3 -> stringResource(R.string.day_wed)
    4 -> stringResource(R.string.day_thu)
    5 -> stringResource(R.string.day_fri)
    6 -> stringResource(R.string.day_sat)
    else -> stringResource(R.string.day_sun)
}

private fun formatTime(time: LocalTime, locale: Locale): String {
    return time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))
}

private fun windowBackwards(draft: Reminder): Boolean {
    val from = draft.activeFromEpochMillis ?: return false
    val till = draft.activeTillEpochMillis ?: return false
    return from > till
}

private fun soundTitle(uri: String?, context: android.content.Context): String {
    if (uri.isNullOrBlank()) return context.getString(R.string.reminder_sound_default)
    return try {
        RingtoneManager.getRingtone(context, Uri.parse(uri))?.getTitle(context)
            ?: context.getString(R.string.settings_sound_unknown)
    } catch (_: Exception) {
        context.getString(R.string.settings_sound_unknown)
    }
}

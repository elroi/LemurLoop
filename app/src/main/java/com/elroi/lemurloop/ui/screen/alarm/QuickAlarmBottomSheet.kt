package com.elroi.lemurloop.ui.screen.alarm

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.alarm.QuickAlarmDuration
import com.elroi.lemurloop.domain.alarm.QuickAlarmSettings
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAlarmBottomSheet(
    settings: QuickAlarmSettings,
    onDismiss: () -> Unit,
    onConfirm: (totalMinutes: Int) -> Unit,
    onNavigateToQuickAlarmSettings: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Seed once from the already-loaded settings parameter — never from a StateFlow initial.
    var duration by remember(settings) {
        mutableStateOf(
            if (settings.defaultDurationMinutes > 0) {
                QuickAlarmDuration.Empty.withSeededTotalMinutes(settings.defaultDurationMinutes)
            } else {
                QuickAlarmDuration.Empty
            }
        )
    }
    var confirmConsumed by remember { mutableStateOf(false) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val presets = settings.presetMinutes

    LaunchedEffect(Unit) {
        while (true) {
            val millisIntoMinute = (now.second * 1000L) + (now.nano / 1_000_000L)
            val wait = (60_000L - millisIntoMinute).coerceAtLeast(1L)
            delay(wait)
            now = LocalDateTime.now()
        }
    }

    val preview = remember(duration.totalMinutes, now, is24Hour) {
        if (!duration.canConfirm) {
            null
        } else {
            QuickAlarmDuration.resolve(now, duration.totalMinutes)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.quick_alarm_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        onDismiss()
                        onNavigateToQuickAlarmSettings()
                    },
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = stringResource(R.string.content_desc_quick_alarm_settings),
                    )
                }
            }
            Text(
                text = stringResource(
                    R.string.quick_alarm_duration_hhmm,
                    duration.hours,
                    duration.minutes,
                ),
                style = MaterialTheme.typography.displaySmall,
            )
            if (preview != null) {
                val dayLabel = if (preview.toLocalDate() == LocalDate.now()) {
                    stringResource(R.string.quick_alarm_today)
                } else {
                    stringResource(R.string.quick_alarm_tomorrow)
                }
                val pattern = if (is24Hour) "HH:mm" else "h:mm a"
                val timeLabel = preview.format(DateTimeFormatter.ofPattern(pattern))
                Text(
                    text = "$dayLabel · $timeLabel",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { minutes ->
                    TextButton(onClick = { duration = duration.withPresetTotalMinutes(minutes) }) {
                        Text(quickAlarmPresetLabel(minutes))
                    }
                }
            }

            QuickAlarmDigitPad(
                onDigit = { duration = duration.appendDigit(it) },
                onBackspace = { duration = duration.backspace() },
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (confirmConsumed || !duration.canConfirm) return@Button
                    confirmConsumed = true
                    onConfirm(duration.totalMinutes)
                },
                enabled = duration.canConfirm && !confirmConsumed,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.quick_alarm_set))
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun quickAlarmPresetLabel(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours == 0 -> stringResource(R.string.quick_alarm_preset_fmt_minutes, minutes)
        minutes == 0 -> stringResource(R.string.quick_alarm_preset_fmt_hours, hours)
        else -> stringResource(R.string.quick_alarm_preset_fmt_hours_minutes, hours, minutes)
    }
}

@Composable
private fun QuickAlarmDigitPad(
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
                        Text(
                            text = digit.toString(),
                            style = MaterialTheme.typography.headlineSmall,
                        )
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
                Text(text = "0", style = MaterialTheme.typography.headlineSmall)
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

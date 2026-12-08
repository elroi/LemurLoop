package com.elroi.lemurloop.ui.screen.alarm

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.elroi.lemurloop.R

@Composable
fun AlarmsAddSpeedDial(
    onReminder: () -> Unit,
    onQuickAlarm: () -> Unit,
    onAlarm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(bottom = 8.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SpeedDialAction(
            label = stringResource(R.string.alarms_fab_reminder),
            onClick = onReminder,
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
        )
        SpeedDialAction(
            label = stringResource(R.string.alarms_fab_quick_alarm),
            onClick = onQuickAlarm,
            icon = { Icon(Icons.Default.Timer, contentDescription = null) },
        )
        SpeedDialAction(
            label = stringResource(R.string.alarms_fab_alarm),
            onClick = onAlarm,
            icon = { Icon(Icons.Default.Alarm, contentDescription = null) },
        )
    }
}

@Composable
private fun SpeedDialAction(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        SmallFloatingActionButton(onClick = onClick) {
            icon()
        }
    }
}

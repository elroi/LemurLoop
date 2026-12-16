package com.elroi.lemurloop.ui.screen.alarm

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import com.elroi.lemurloop.ui.components.ListRowMetrics
import com.elroi.lemurloop.ui.components.ListSwipeToDelete
import com.elroi.lemurloop.ui.components.showDeleteUndo
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.elroi.lemurloop.R
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elroi.lemurloop.domain.alarm.QuickAlarmSettings
import com.elroi.lemurloop.domain.model.Alarm
import com.elroi.lemurloop.ui.viewmodel.AlarmViewModel
import java.time.format.DateTimeFormatter
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import java.time.LocalDateTime

private enum class AlarmsAddSurface {
    Closed,
    Dial,
    QuickSheet,
    AlarmSheet,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AlarmListScreen(
    onNavigateToDetail: (String?) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToQuickAlarmSettings: () -> Unit,
    viewModel: AlarmViewModel = hiltViewModel()
) {
    val alarms by viewModel.alarms.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Split and sort alarms
    val activeAlarms = remember(alarms) {
        alarms.filter { it.isEnabled }.sortedWith(compareBy({ it.time.hour }, { it.time.minute }))
    }
    val inactiveAlarms = remember(alarms) {
        alarms.filter { !it.isEnabled }.sortedWith(compareBy({ it.time.hour }, { it.time.minute }))
    }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var addSurface by remember { mutableStateOf(AlarmsAddSurface.Closed) }
    var quickSheetSettings by remember { mutableStateOf<QuickAlarmSettings?>(null) }

    BackHandler(enabled = addSurface != AlarmsAddSurface.Closed) {
        addSurface = AlarmsAddSurface.Closed
        quickSheetSettings = null
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            // CenterAlignedTopAppBar keeps the app name centered in both LTR and RTL,
            // avoiding the awkward "title on far right" look when the app is in Hebrew.
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.home_tab_alarms)) },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.content_desc_settings))
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                AnimatedVisibility(
                    visible = addSurface == AlarmsAddSurface.Dial,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                ) {
                    AlarmsAddSpeedDial(
                        onQuickAlarm = {
                            coroutineScope.launch {
                                quickSheetSettings = viewModel.getQuickAlarmSettings()
                                addSurface = AlarmsAddSurface.QuickSheet
                            }
                        },
                        onAlarm = {
                            viewModel.resetAlarmCreationSession()
                            addSurface = AlarmsAddSurface.AlarmSheet
                        },
                    )
                }
                FloatingActionButton(onClick = {
                    addSurface = when (addSurface) {
                        AlarmsAddSurface.Closed -> AlarmsAddSurface.Dial
                        AlarmsAddSurface.Dial -> AlarmsAddSurface.Closed
                        AlarmsAddSurface.QuickSheet,
                        AlarmsAddSurface.AlarmSheet -> AlarmsAddSurface.Closed
                    }
                }) {
                    if (addSurface == AlarmsAddSurface.Dial) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.content_desc_close_add_menu),
                        )
                    } else {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = stringResource(R.string.content_desc_add_alarm),
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = ListRowMetrics.horizontalInsetDp.dp,
                top = ListRowMetrics.listTopPaddingDp.dp,
                end = ListRowMetrics.horizontalInsetDp.dp,
                bottom = ListRowMetrics.listBottomPaddingDp.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(ListRowMetrics.cardGapDp.dp)
        ) {
            // -- Active Alarms --
            if (activeAlarms.isNotEmpty()) {
                item(key = "header_active") {
                    Text(
                        text = stringResource(R.string.alarm_list_active),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp).animateItem()
                    )
                }
                
                items(
                    items = activeAlarms,
                    key = { it.id }
                ) { alarm ->
                    SwipeAlarmRow(
                        alarm = alarm,
                        isDimmed = false,
                        modifier = Modifier.animateItem(),
                        onToggle = { enabled -> viewModel.toggleAlarm(alarm, enabled) },
                        onClick = { onNavigateToDetail(alarm.id) },
                        onDelete = {
                            viewModel.deleteFromList(alarm)
                            coroutineScope.launch {
                                snackbarHostState.showDeleteUndo(
                                    message = deletedAlarmMessage(context, alarm),
                                    actionLabel = context.getString(R.string.alarm_list_undo),
                                    onUndo = { viewModel.undoDelete() },
                                    onDismissed = { viewModel.clearListUndo(alarm.id) },
                                )
                            }
                        },
                    )
                }
            }

            // -- Inactive Alarms --
            if (inactiveAlarms.isNotEmpty()) {
                item(key = "header_inactive") {
                    Text(
                        text = stringResource(R.string.alarm_list_inactive),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(top = if (activeAlarms.isNotEmpty()) 24.dp else 8.dp, bottom = 4.dp)
                            .animateItem()
                    )
                }
                
                items(
                    items = inactiveAlarms,
                    key = { it.id }
                ) { alarm ->
                    SwipeAlarmRow(
                        alarm = alarm,
                        isDimmed = true,
                        modifier = Modifier.animateItem(),
                        onToggle = { enabled -> viewModel.toggleAlarm(alarm, enabled) },
                        onClick = { onNavigateToDetail(alarm.id) },
                        onDelete = {
                            viewModel.deleteFromList(alarm)
                            coroutineScope.launch {
                                snackbarHostState.showDeleteUndo(
                                    message = deletedAlarmMessage(context, alarm),
                                    actionLabel = context.getString(R.string.alarm_list_undo),
                                    onUndo = { viewModel.undoDelete() },
                                    onDismissed = { viewModel.clearListUndo(alarm.id) },
                                )
                            }
                        },
                    )
                }
            }
            
            // Helpful text if completely empty
            if (activeAlarms.isEmpty() && inactiveAlarms.isEmpty()) {
                item(key = "empty_state") {
                    Column(
                        modifier = Modifier.fillParentMaxSize().animateItem(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            stringResource(R.string.alarm_list_empty),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (addSurface == AlarmsAddSurface.Dial) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { addSurface = AlarmsAddSurface.Closed },
                    ),
            )
        }
        } // Box wrapping list + scrim
    }

    if (addSurface == AlarmsAddSurface.AlarmSheet) {
        NewAlarmBottomSheet(
            onDismiss = { addSurface = AlarmsAddSurface.Closed },
            onChat = {
                addSurface = AlarmsAddSurface.Closed
                onNavigateToChat()
            },
            onWizard = {
                addSurface = AlarmsAddSurface.Closed
                onNavigateToDetail("WIZARD")
            },
            onDetailed = {
                addSurface = AlarmsAddSurface.Closed
                onNavigateToDetail(null)
            }
        )
    }

    val loadedQuickSettings = quickSheetSettings
    if (addSurface == AlarmsAddSurface.QuickSheet && loadedQuickSettings != null) {
        val fallbackLabel = stringResource(R.string.quick_alarm_default_label)
        QuickAlarmBottomSheet(
            settings = loadedQuickSettings,
            onDismiss = {
                addSurface = AlarmsAddSurface.Closed
                quickSheetSettings = null
            },
            onConfirm = { totalMinutes ->
                val label = loadedQuickSettings.defaultLabel.trim().ifBlank { fallbackLabel }
                viewModel.createQuickAlarm(totalMinutes, label)
                addSurface = AlarmsAddSurface.Closed
                quickSheetSettings = null
            },
            onNavigateToQuickAlarmSettings = onNavigateToQuickAlarmSettings,
        )
    }
}

@Composable
private fun SwipeAlarmRow(
    alarm: Alarm,
    isDimmed: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListSwipeToDelete(onDelete = onDelete, modifier = modifier) {
        AlarmItem(
            alarm = alarm,
            onToggle = onToggle,
            onClick = onClick,
            isDimmed = isDimmed,
        )
    }
}

private fun deletedAlarmMessage(context: android.content.Context, alarm: Alarm): String {
    val is24Hour = android.text.format.DateFormat.is24HourFormat(context)
    val pattern = if (is24Hour) "HH:mm" else "h:mm a"
    val alarmTimeStr = alarm.time.format(DateTimeFormatter.ofPattern(pattern))
    val titleSuffix = if (!alarm.label.isNullOrBlank()) " (${alarm.label})" else ""
    return context.getString(R.string.alarm_list_deleted, alarmTimeStr, titleSuffix)
}

@Composable
fun AlarmItem(
    modifier: Modifier = Modifier,
    alarm: Alarm,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    isDimmed: Boolean = false
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = if (isDimmed) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) 
                 else CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(ListRowMetrics.cardPaddingDp.dp).fillMaxWidth()) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val is24Hour = android.text.format.DateFormat.is24HourFormat(context)
            val pattern = if (is24Hour) "HH:mm" else "h:mm a"
            val titleColor = if (isDimmed) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.onSurface
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AlarmListTitle.text(
                        label = alarm.label,
                        defaultTitle = stringResource(R.string.alarm_default_label),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    color = titleColor,
                )
                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = onToggle
                )
            }
            Text(
                text = alarm.time.format(DateTimeFormatter.ofPattern(pattern)),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = if (isDimmed) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.onSurface
            )

            if (alarm.isEnabled) {
                var currentTime by remember { mutableStateOf(LocalDateTime.now()) }
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(60000) // Refresh every minute
                        currentTime = LocalDateTime.now()
                    }
                }
                val subtitle = remember(alarm, currentTime) {
                    AlarmListSubtitle.text(alarm, currentTime, context.resources)
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

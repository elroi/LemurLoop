package com.elroi.lemurloop.ui.screen.reminder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderRepeatMode
import com.elroi.lemurloop.ui.components.ListRowMetrics
import com.elroi.lemurloop.ui.components.ListSwipeToDelete
import com.elroi.lemurloop.ui.components.showDeleteUndo
import com.elroi.lemurloop.ui.viewmodel.ReminderListViewModel
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderListScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    showBack: Boolean = true,
    viewModel: ReminderListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var revealId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(state.reminders, revealId) {
        val index = reminderIndexToReveal(state.reminders, revealId) ?: return@LaunchedEffect
        listState.animateScrollToItem(index)
        revealId = null
    }
    RefreshNotificationsOnResume(viewModel::refreshNotifications)

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.reminder_list_title)) },
                navigationIcon = {
                    if (showBack) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.btn_back),
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.reminder_list_add),
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = ListRowMetrics.horizontalInsetDp.dp),
        ) {
            if (state.notificationsDenied) {
                Text(
                    stringResource(R.string.reminder_wont_alert),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            if (state.reminders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.reminder_list_empty))
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        top = ListRowMetrics.listTopPaddingDp.dp,
                        bottom = ListRowMetrics.listBottomPaddingDp.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ListRowMetrics.cardGapDp.dp),
                ) {
                    items(
                        items = state.reminders,
                        key = { it.id },
                    ) { reminder ->
                        ListSwipeToDelete(onDelete = {
                            viewModel.delete(reminder.id)
                            coroutineScope.launch {
                                snackbarHostState.showDeleteUndo(
                                    message = context.getString(R.string.reminder_deleted),
                                    actionLabel = context.getString(R.string.reminder_undo),
                                    onUndo = {
                                        revealId = reminder.id
                                        viewModel.undo()
                                    },
                                    onDismissed = { viewModel.clearUndo(reminder.id) },
                                )
                            }
                        }) {
                            ReminderRow(
                                reminder = reminder,
                                showWontAlert = state.notificationsDenied,
                                onOpen = { onOpen(reminder.id) },
                                onEnabled = { enabled -> viewModel.setEnabled(reminder.id, enabled) },
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun reminderIndexToReveal(reminders: List<Reminder>, id: Long?): Int? {
    if (id == null) return null
    val index = reminders.indexOfFirst { it.id == id }
    return index.takeIf { it >= 0 }
}

@Composable
private fun ReminderRow(
    reminder: Reminder,
    showWontAlert: Boolean,
    onOpen: () -> Unit,
    onEnabled: (Boolean) -> Unit,
) {
    val title = reminder.title.ifBlank { stringResource(R.string.reminder_untitled) }
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(ListRowMetrics.cardPaddingDp.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                reminderIconVector(reminder.iconId),
                contentDescription = stringResource(reminderIconLabelRes(reminder.iconId)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    scheduleSummary(reminder),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (showWontAlert) {
                    Text(
                        stringResource(R.string.reminder_wont_alert_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Switch(
                checked = reminder.isEnabled,
                onCheckedChange = onEnabled,
            )
        }
    }
}

@Composable
private fun scheduleSummary(reminder: Reminder): String {
    val locale = LocalConfiguration.current.locales[0]
    val time = reminder.timeOfDay?.let { formatTime(it, locale) }.orEmpty()
    return when (reminder.repeatMode) {
        ReminderRepeatMode.NONE -> stringResource(R.string.reminder_summary_none, time)
        ReminderRepeatMode.WEEKLY -> stringResource(R.string.reminder_summary_weekly, time)
        ReminderRepeatMode.MONTHLY -> stringResource(
            R.string.reminder_summary_monthly,
            reminder.dayOfMonth ?: 0,
            time,
        )
        ReminderRepeatMode.ANNUAL -> stringResource(
            R.string.reminder_summary_annual,
            reminder.dayOfMonth ?: 0,
            reminder.monthOfYear ?: 0,
            time,
        )
        ReminderRepeatMode.EVERY_N_HOURS -> stringResource(
            R.string.reminder_summary_every_n,
            reminder.intervalHours ?: 0,
        )
        ReminderRepeatMode.SEVERAL_TIMES_A_DAY -> stringResource(
            R.string.reminder_summary_several,
            reminder.dailyTimes.size,
        )
    }
}

private fun formatTime(time: LocalTime, locale: java.util.Locale): String {
    return time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))
}

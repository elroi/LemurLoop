package com.elroi.lemurloop.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderArming
import com.elroi.lemurloop.domain.reminder.ReminderNotificationStatus
import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReminderListUiState(
    val reminders: List<Reminder> = emptyList(),
    val notificationsDenied: Boolean = false,
)

@HiltViewModel
class ReminderListViewModel @Inject constructor(
    private val repository: ReminderRepository,
    private val arming: ReminderArming,
    private val scheduler: ReminderScheduler,
    private val notifications: ReminderNotificationStatus,
) : ViewModel() {

    private val notificationsDenied = MutableStateFlow(!notifications.notificationsEnabled())

    val uiState: StateFlow<ReminderListUiState> = combine(
        repository.observeAll(),
        notificationsDenied,
    ) { reminders, denied ->
        ReminderListUiState(reminders = reminders, notificationsDenied = denied)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ReminderListUiState(notificationsDenied = notificationsDenied.value),
    )

    fun refreshNotifications() {
        notificationsDenied.value = !notifications.notificationsEnabled()
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch {
            val row = repository.getById(id) ?: return@launch
            arming.saveAndArm(
                row.copy(isEnabled = enabled),
                System.currentTimeMillis(),
            )
        }
    }

    private var pendingUndo: Reminder? = null

    fun delete(id: Long) {
        viewModelScope.launch {
            val row = repository.getById(id) ?: return@launch
            scheduler.cancel(id)
            repository.delete(id)
            pendingUndo = row
        }
    }

    fun undo() {
        viewModelScope.launch {
            val row = pendingUndo ?: return@launch
            pendingUndo = null
            arming.saveAndArm(row, System.currentTimeMillis())
        }
    }

    fun clearUndo(id: Long) {
        if (pendingUndo?.id == id) pendingUndo = null
    }
}

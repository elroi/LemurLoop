package com.elroi.lemurloop.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderArming
import com.elroi.lemurloop.domain.reminder.ReminderEditorSave
import com.elroi.lemurloop.domain.reminder.ReminderIcon
import com.elroi.lemurloop.domain.reminder.ReminderNotificationStatus
import com.elroi.lemurloop.domain.reminder.ReminderPriority
import com.elroi.lemurloop.domain.reminder.ReminderRepeatMode
import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReminderEditorUiState(
    val draft: Reminder = Reminder(),
    val editingExisting: Boolean = false,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val notificationsDenied: Boolean = false,
    val savedId: Long? = null,
    val missing: Boolean = false,
    val deleted: Boolean = false,
)

@HiltViewModel
class ReminderEditorViewModel @Inject constructor(
    private val repository: ReminderRepository,
    private val arming: ReminderArming,
    private val scheduler: ReminderScheduler,
    private val notifications: ReminderNotificationStatus,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val reminderId: Long? = savedStateHandle.get<Long>(ID_KEY)?.takeIf { it > 0L }
    private val _uiState = MutableStateFlow(ReminderEditorUiState())
    val uiState: StateFlow<ReminderEditorUiState> = _uiState.asStateFlow()

    init {
        val denied = !notifications.notificationsEnabled()
        if (reminderId == null) {
            _uiState.value = ReminderEditorUiState(
                draft = newDraft(),
                loading = false,
                notificationsDenied = denied,
            )
        } else {
            _uiState.value = ReminderEditorUiState(
                editingExisting = true,
                loading = true,
                notificationsDenied = denied,
            )
            viewModelScope.launch {
                val row = repository.getById(reminderId)
                _uiState.value = if (row == null) {
                    ReminderEditorUiState(
                        editingExisting = true,
                        loading = false,
                        missing = true,
                        notificationsDenied = denied,
                    )
                } else {
                    ReminderEditorUiState(
                        draft = row,
                        editingExisting = true,
                        loading = false,
                        notificationsDenied = denied,
                    )
                }
            }
        }
    }

    fun refreshNotifications() {
        _uiState.update { it.copy(notificationsDenied = !notifications.notificationsEnabled()) }
    }

    fun onTitle(title: String) = updateDraft { it.copy(title = title) }

    fun onIcon(icon: ReminderIcon) = updateDraft { it.copy(iconId = icon) }

    fun onRepeatMode(mode: ReminderRepeatMode) = updateDraft { draft ->
        var next = draft.copy(repeatMode = mode)
        if (mode != ReminderRepeatMode.SEVERAL_TIMES_A_DAY && next.timeOfDay == null) {
            next = next.copy(timeOfDay = LocalTime.of(9, 0))
        }
        if (mode == ReminderRepeatMode.EVERY_N_HOURS && next.intervalHours !in 1..24) {
            next = next.copy(intervalHours = 1)
        }
        if ((mode == ReminderRepeatMode.MONTHLY || mode == ReminderRepeatMode.ANNUAL) &&
            next.dayOfMonth !in 1..31
        ) {
            next = next.copy(dayOfMonth = 1)
        }
        if (mode == ReminderRepeatMode.ANNUAL && next.monthOfYear !in 1..12) {
            next = next.copy(monthOfYear = 1)
        }
        next
    }

    fun onTime(time: LocalTime) = updateDraft { it.copy(timeOfDay = time) }

    fun onToggleDay(day: Int) = updateDraft { draft ->
        val days = draft.daysOfWeek.toMutableList()
        if (day in days) days.removeAll { it == day } else days += day
        draft.copy(daysOfWeek = days.distinct().sorted())
    }

    fun onDayOfMonth(day: Int) = updateDraft { it.copy(dayOfMonth = day.coerceIn(1, 31)) }

    fun onMonthOfYear(month: Int) = updateDraft { it.copy(monthOfYear = month.coerceIn(1, 12)) }

    fun onIntervalHours(hours: Int) = updateDraft { it.copy(intervalHours = hours.coerceIn(1, 24)) }

    fun onAddDailyTime(time: LocalTime) = updateDraft { draft ->
        draft.copy(dailyTimes = (draft.dailyTimes + time).distinct().sorted())
    }

    fun onRemoveDailyTime(time: LocalTime) = updateDraft { draft ->
        draft.copy(dailyTimes = draft.dailyTimes.filterNot { it == time })
    }

    fun onActiveFrom(epochMillis: Long?) = updateDraft { it.copy(activeFromEpochMillis = epochMillis) }

    fun onActiveTill(epochMillis: Long?) = updateDraft { it.copy(activeTillEpochMillis = epochMillis) }

    fun onPriority(priority: ReminderPriority) = updateDraft { it.copy(priority = priority) }

    fun onSoundUri(uri: String?) = updateDraft { it.copy(soundUri = uri) }

    fun onSoundEnabled(enabled: Boolean) = updateDraft { it.copy(isSoundEnabled = enabled) }

    fun onVibrate(enabled: Boolean) = updateDraft { it.copy(isVibrate = enabled) }

    fun onEnabled(enabled: Boolean) = updateDraft { it.copy(isEnabled = enabled) }

    fun delete() {
        val id = reminderId ?: return
        val snapshot = _uiState.value
        if (snapshot.loading || snapshot.missing || snapshot.deleted) return
        viewModelScope.launch {
            scheduler.cancel(id)
            repository.delete(id)
            _uiState.update { it.copy(deleted = true) }
        }
    }

    fun save() {
        val snapshot = _uiState.value
        if (snapshot.loading || snapshot.missing || snapshot.savedId != null || snapshot.saving) return
        _uiState.update { it.copy(saving = true) }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val prepared = ReminderEditorSave.prepare(
                snapshot.draft,
                now,
                ZoneId.systemDefault(),
            )
            val stamped = prepared.copy(
                createdAtEpochMillis = if (prepared.createdAtEpochMillis == 0L) now else prepared.createdAtEpochMillis,
                updatedAtEpochMillis = now,
            )
            val id = arming.saveAndArm(stamped, now)
            _uiState.update {
                it.copy(saving = false, savedId = id, draft = stamped.copy(id = id))
            }
        }
    }

    private fun updateDraft(transform: (Reminder) -> Reminder) {
        _uiState.update { state ->
            if (state.loading || state.missing || state.savedId != null) {
                state
            } else {
                state.copy(draft = transform(state.draft))
            }
        }
    }

    private fun newDraft(): Reminder = Reminder(
        iconId = ReminderIcon.BELL,
        isEnabled = true,
        priority = ReminderPriority.LOW,
        isSoundEnabled = true,
        isVibrate = true,
        repeatMode = ReminderRepeatMode.NONE,
        timeOfDay = LocalTime.of(9, 0),
    )

    private companion object {
        const val ID_KEY = "id"
    }
}

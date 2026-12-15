package com.elroi.lemurloop.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderArming
import com.elroi.lemurloop.domain.reminder.ReminderNotificationStatus
import com.elroi.lemurloop.domain.reminder.ReminderRepeatMode
import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReminderEditorViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val events = mutableListOf<String>()
    private lateinit var repository: FakeReminderRepository
    private lateinit var scheduler: RecordingReminderScheduler

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        events.clear()
        scheduler = RecordingReminderScheduler(events)
        repository = FakeReminderRepository(events)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun save_weeklyWithStaleDayOfMonth_persistsClearedFieldsAndSchedules() = runTest {
        repository.upsert(
            Reminder(
                id = 4L,
                title = "Pills",
                repeatMode = ReminderRepeatMode.WEEKLY,
                timeOfDay = LocalTime.of(8, 0),
                daysOfWeek = listOf(1),
                dayOfMonth = 15,
                dailyTimes = listOf(LocalTime.NOON),
                isEnabled = true,
            ),
        )
        val viewModel = viewModel(id = 4L, notificationsEnabled = true)

        viewModel.save()
        dispatcher.scheduler.advanceUntilIdle()

        val stored = repository.getById(4L)!!
        assertNull(stored.dayOfMonth)
        assertTrue(stored.dailyTimes.isEmpty())
        assertEquals(listOf(1), stored.daysOfWeek)
        assertEquals(LocalTime.of(8, 0), stored.timeOfDay)
        assertEquals(listOf(4L), scheduler.scheduled.map { it.first })
        assertEquals(4L, viewModel.uiState.value.savedId)
    }

    @Test
    fun save_newReminderWithStaleDayOfMonth_persistsClearedRowAndSchedules() = runTest {
        val viewModel = viewModel(id = null, notificationsEnabled = true)
        viewModel.onTitle("  Water  ")
        viewModel.onTime(LocalTime.of(15, 0))
        viewModel.onDayOfMonth(12)
        viewModel.save()
        dispatcher.scheduler.advanceUntilIdle()

        val stored = repository.getById(1L)!!
        assertEquals("Water", stored.title)
        assertEquals(ReminderRepeatMode.NONE, stored.repeatMode)
        assertEquals(LocalTime.of(15, 0), stored.timeOfDay)
        assertNull(stored.dayOfMonth)
        assertEquals(listOf(1L), scheduler.scheduled.map { it.first })
        assertEquals(1L, viewModel.uiState.value.savedId)
    }

    @Test
    fun uiState_notificationsDisabled_setsDenied() = runTest {
        val viewModel = viewModel(id = null, notificationsEnabled = false)
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.notificationsDenied)
    }

    @Test
    fun delete_cancelsThenRemovesThenSignalsPop() = runTest {
        repository.upsert(Reminder(id = 4L, title = "Pills", timeOfDay = LocalTime.of(8, 0)))
        val viewModel = viewModel(id = 4L, notificationsEnabled = true)

        viewModel.delete()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf("cancel:4", "delete:4"), scheduler.events)
        assertNull(repository.getById(4L))
        assertTrue(viewModel.uiState.value.deleted)
    }

    @Test
    fun delete_newReminder_doesNothing() = runTest {
        val viewModel = viewModel(id = null, notificationsEnabled = true)

        viewModel.delete()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(scheduler.events.isEmpty())
        assertFalse(viewModel.uiState.value.deleted)
    }

    private fun viewModel(id: Long?, notificationsEnabled: Boolean): ReminderEditorViewModel {
        val handle = if (id == null) {
            SavedStateHandle()
        } else {
            SavedStateHandle(mapOf("id" to id))
        }
        return ReminderEditorViewModel(
            repository = repository,
            arming = ReminderArming(repository, scheduler),
            scheduler = scheduler,
            notifications = ReminderNotificationStatus { notificationsEnabled },
            savedStateHandle = handle,
        )
    }
}

private class RecordingReminderScheduler(
    val events: MutableList<String> = mutableListOf(),
) : ReminderScheduler {
    val scheduled = mutableListOf<Pair<Long, Long>>()
    override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) {
        scheduled += reminderId to triggerAtEpochMillis
        events += "schedule:$reminderId"
    }

    override fun cancel(reminderId: Long) {
        events += "cancel:$reminderId"
    }
}

private class FakeReminderRepository(
    private val events: MutableList<String> = mutableListOf(),
) : ReminderRepository {
    private val rows = linkedMapOf<Long, Reminder>()
    private val flow = MutableStateFlow<List<Reminder>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<Reminder>> = flow

    override suspend fun getAll(): List<Reminder> = rows.values.toList()

    override suspend fun getById(id: Long): Reminder? = rows[id]

    override suspend fun upsert(reminder: Reminder): Long {
        val id = if (reminder.id == 0L) nextId++ else reminder.id
        rows[id] = reminder.copy(id = id)
        publish()
        return id
    }

    override suspend fun delete(id: Long) {
        events += "delete:$id"
        rows.remove(id)
        publish()
    }

    override suspend fun deleteAll() {
        rows.clear()
        publish()
    }

    override suspend fun count(): Int = rows.size

    private fun publish() {
        flow.value = rows.values.toList()
    }
}

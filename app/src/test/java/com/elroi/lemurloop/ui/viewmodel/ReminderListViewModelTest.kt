package com.elroi.lemurloop.ui.viewmodel

import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderArming
import com.elroi.lemurloop.domain.reminder.ReminderNotificationStatus
import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReminderListViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_notificationsDisabled_setsDenied() = runTest {
        val viewModel = ReminderListViewModel(
            repository = ListFakeReminderRepository(),
            arming = ReminderArming(ListFakeReminderRepository(), ListRecordingScheduler()),
            scheduler = ListRecordingScheduler(),
            notifications = ReminderNotificationStatus { false },
        )
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.notificationsDenied)
    }

    @Test
    fun delete_cancelsScheduleThenRemovesRow() = runTest {
        val events = mutableListOf<String>()
        val repository = ListFakeReminderRepository(events)
        repository.upsert(Reminder(id = 8L, title = "Pills"))
        val scheduler = ListRecordingScheduler(events)
        val viewModel = ReminderListViewModel(
            repository = repository,
            arming = ReminderArming(repository, scheduler),
            scheduler = scheduler,
            notifications = ReminderNotificationStatus { true },
        )
        backgroundScope.launch { viewModel.uiState.collect {} }
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(listOf("Pills"), viewModel.uiState.value.reminders.map { it.title })

        viewModel.delete(8L)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf("cancel:8", "delete:8"), events)
        assertEquals(emptyList<Reminder>(), viewModel.uiState.value.reminders)
    }
}

private class ListRecordingScheduler(
    private val events: MutableList<String> = mutableListOf(),
) : ReminderScheduler {
    override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) {
        events += "schedule:$reminderId"
    }

    override fun cancel(reminderId: Long) {
        events += "cancel:$reminderId"
    }
}

private class ListFakeReminderRepository(
    private val events: MutableList<String> = mutableListOf(),
) : ReminderRepository {
    private val rows = linkedMapOf<Long, Reminder>()
    private val flow = MutableStateFlow<List<Reminder>>(emptyList())

    override fun observeAll(): Flow<List<Reminder>> = flow

    override suspend fun getAll(): List<Reminder> = rows.values.toList()

    override suspend fun getById(id: Long): Reminder? = rows[id]

    override suspend fun upsert(reminder: Reminder): Long {
        rows[reminder.id] = reminder
        flow.value = rows.values.toList()
        return reminder.id
    }

    override suspend fun delete(id: Long) {
        events += "delete:$id"
        rows.remove(id)
        flow.value = rows.values.toList()
    }

    override suspend fun deleteAll() {
        rows.clear()
        flow.value = emptyList()
    }

    override suspend fun count(): Int = rows.size
}

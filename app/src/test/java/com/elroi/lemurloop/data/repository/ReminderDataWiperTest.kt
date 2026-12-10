package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.reminder.ReminderAlertPlan
import com.elroi.lemurloop.domain.reminder.ReminderPresenter
import com.elroi.lemurloop.domain.reminder.ReminderRing
import com.elroi.lemurloop.domain.repository.ReminderRepository
import com.elroi.lemurloop.domain.scheduler.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderDataWiperTest {

    @Test
    fun wipe_cancelsEachThenDeletesAll() = runBlocking {
        val events = mutableListOf<String>()
        val wiper = ReminderDataWiper(
            reminderRepository = RecordingReminders(events),
            reminderScheduler = RecordingScheduler(events),
            reminderPresenter = RecordingPresenter(events),
            ring = RecordingRing(events)
        )

        wiper.wipe()

        assertEquals(
            listOf(
                "getAll",
                "cancel:4", "cancelShade:4", "cancelMissed:4", "cancelAlert:4", "stopRing:4",
                "cancel:9", "cancelShade:9", "cancelMissed:9", "cancelAlert:9", "stopRing:9",
                "deleteAll"
            ),
            events
        )
    }

    private class RecordingReminders(
        private val events: MutableList<String>
    ) : ReminderRepository {
        override fun observeAll(): Flow<List<Reminder>> = flowOf(emptyList())
        override suspend fun getAll(): List<Reminder> {
            events += "getAll"
            return listOf(
                Reminder(id = 4L, title = "a"),
                Reminder(id = 9L, title = "b")
            )
        }
        override suspend fun getById(id: Long): Reminder? = null
        override suspend fun upsert(reminder: Reminder): Long = reminder.id
        override suspend fun delete(id: Long) = Unit
        override suspend fun deleteAll() {
            events += "deleteAll"
        }
        override suspend fun count(): Int = 2
    }

    private class RecordingScheduler(
        private val events: MutableList<String>
    ) : ReminderScheduler {
        override fun schedule(reminderId: Long, triggerAtEpochMillis: Long) = Unit
        override fun cancel(reminderId: Long) {
            events += "cancel:$reminderId"
        }
    }

    private class RecordingPresenter(
        private val events: MutableList<String>
    ) : ReminderPresenter {
        override fun presentLow(reminder: Reminder) = Unit
        override fun presentQuietMissed(reminder: Reminder) = Unit
        override fun presentAlert(reminder: Reminder, plan: com.elroi.lemurloop.domain.reminder.ReminderAlertPlan) = Unit
        override fun cancelShade(reminderId: Long) {
            events += "cancelShade:$reminderId"
        }
        override fun cancelMissed(reminderId: Long) {
            events += "cancelMissed:$reminderId"
        }
        override fun cancelAlert(reminderId: Long) {
            events += "cancelAlert:$reminderId"
        }
    }

    private class RecordingRing(
        private val events: MutableList<String>
    ) : ReminderRing {
        override fun start(reminderId: Long, plan: ReminderAlertPlan) = Unit
        override fun stop(reminderId: Long) {
            events += "stopRing:$reminderId"
        }
    }
}

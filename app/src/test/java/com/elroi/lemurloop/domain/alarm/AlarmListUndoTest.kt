package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.model.Alarm
import com.elroi.lemurloop.domain.repository.AlarmRepository
import com.elroi.lemurloop.domain.scheduler.AlarmScheduler
import java.io.File
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlarmListUndoTest {

    @Test
    fun undo_restoresTheSameIdAndReschedulesOnlyWhenEnabled() = runBlocking {
        val rig = Rig()
        val enabled = alarm("on", enabled = true)
        val disabled = alarm("off", enabled = false)
        rig.repository.rows[enabled.id] = enabled
        rig.undo.delete(enabled)
        rig.undo.undo()

        assertEquals(enabled, rig.repository.rows[enabled.id])
        assertEquals(listOf(enabled.id), rig.scheduler.scheduled)
        assertEquals(0, rig.savedCalls)

        rig.scheduler.scheduled.clear()
        rig.repository.rows[disabled.id] = disabled
        rig.undo.delete(disabled)
        rig.undo.undo()

        assertEquals(disabled, rig.repository.rows[disabled.id])
        assertTrue(rig.scheduler.scheduled.isEmpty())
        assertEquals(0, rig.savedCalls)
    }

    @Test
    fun delete_secondSwipe_undoRestoresOnlyTheNewest() = runBlocking {
        val rig = Rig()
        val first = alarm("first")
        val second = alarm("second")
        rig.repository.rows[first.id] = first
        rig.repository.rows[second.id] = second
        rig.undo.delete(first)
        rig.undo.delete(second)
        rig.undo.clear(first.id)

        rig.undo.undo()

        assertNull(rig.repository.rows[first.id])
        assertEquals(second, rig.repository.rows[second.id])
        assertEquals(0, rig.savedCalls)
    }

    @Test
    fun undoDelete_doesNotCallOnAlarmSaved() {
        val source = File("src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt").readText()
        val start = source.indexOf("fun undoDelete")
        assertTrue("AlarmViewModel needs undoDelete", start >= 0)
        val next = source.indexOf("\n    fun ", start + 1)
        val body = source.substring(start, if (next < 0) source.length else next)
        assertFalse(body.contains("onAlarmSaved"))
        assertFalse(body.contains("addAlarm"))
    }

    private fun alarm(id: String, enabled: Boolean = true) = Alarm(
        id = id,
        time = LocalTime.of(6, 45),
        label = id,
        isEnabled = enabled,
        notifyBuddyOnSet = true,
        buddyPhoneNumber = "+15550001",
    )

    private class Rig {
        val repository = MemoryAlarms()
        val scheduler = MemoryScheduler()
        var savedCalls = 0
        val undo = AlarmListUndo(
            repository = repository,
            scheduler = scheduler,
            onAlarmSaved = { _, _ -> savedCalls += 1 },
        )
    }

    private class MemoryAlarms : AlarmRepository {
        val rows = linkedMapOf<String, Alarm>()
        override fun getAllAlarms(): Flow<List<Alarm>> = flowOf(rows.values.toList())
        override suspend fun getAlarmById(id: String): Alarm? = rows[id]
        override suspend fun insertAlarm(alarm: Alarm) {
            rows[alarm.id] = alarm
        }
        override suspend fun deleteAlarm(alarm: Alarm) {
            rows.remove(alarm.id)
        }
        override suspend fun updateAlarmToggle(id: String, isEnabled: Boolean) = Unit
    }

    private class MemoryScheduler : AlarmScheduler {
        val scheduled = mutableListOf<String>()
        val cancelled = mutableListOf<String>()
        override fun schedule(alarm: Alarm) {
            scheduled += alarm.id
        }
        override fun cancel(alarm: Alarm) {
            cancelled += alarm.id
        }
    }
}

package com.elroi.lemurloop.domain.alarm

import com.elroi.lemurloop.domain.model.Alarm
import com.elroi.lemurloop.domain.repository.AlarmRepository
import com.elroi.lemurloop.domain.scheduler.AlarmScheduler

/**
 * One list-delete snapshot. A second swipe replaces it, so only the newest
 * delete can be undone. Restore inserts the same id and reschedules when the
 * alarm was enabled. It does not call [onAlarmSaved]: that path sends a set
 * SMS when the row is already gone.
 */
class AlarmListUndo(
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler,
    private val onAlarmSaved: suspend (previous: Alarm?, saved: Alarm) -> Unit,
) {
    private var pending: Alarm? = null

    suspend fun delete(alarm: Alarm) {
        scheduler.cancel(alarm)
        repository.deleteAlarm(alarm)
        pending = alarm
    }

    fun clear(id: String) {
        if (pending?.id == id) pending = null
    }

    suspend fun undo() {
        val alarm = pending ?: return
        pending = null
        repository.insertAlarm(alarm)
        if (alarm.isEnabled) {
            scheduler.schedule(alarm)
        }
    }

    @Suppress("UNUSED_PARAMETER")
    private fun keepNotifierInTheSignature() {
        // The callback is part of the contract so a restore cannot grow a
        // buddy send without a test seeing the call. Undo never invokes it.
        onAlarmSaved
    }
}

package com.elroi.lemurloop.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.elroi.lemurloop.domain.stopwatch.StopwatchLapCodec
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.normalizeStopwatchLabel

@Entity(tableName = "stopwatch_session")
data class StopwatchSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String? = null,
    val phase: String,
    val accumulatedMillis: Long,
    val runStartedElapsedRealtime: Long?,
    val lapsText: String
) {
    fun toDomain(): StopwatchSession {
        val parsedPhase = runCatching { StopwatchPhase.valueOf(phase) }.getOrNull()
            ?: return StopwatchSession.idle(id = id, label = normalizeStopwatchLabel(label))
        return StopwatchSession(
            id = id,
            label = normalizeStopwatchLabel(label),
            phase = parsedPhase,
            accumulatedMillis = accumulatedMillis.coerceAtLeast(0L),
            runStartedElapsedRealtime = runStartedElapsedRealtime,
            // Corrupt TEXT → empty laps; keep phase/accumulated (safe read policy).
            laps = StopwatchLapCodec.decode(lapsText)
        )
    }

    companion object {
        fun fromDomain(session: StopwatchSession): StopwatchSessionEntity {
            return StopwatchSessionEntity(
                id = session.id,
                label = normalizeStopwatchLabel(session.label),
                phase = session.phase.name,
                accumulatedMillis = session.accumulatedMillis,
                runStartedElapsedRealtime = session.runStartedElapsedRealtime,
                lapsText = StopwatchLapCodec.encode(session.laps)
            )
        }
    }
}

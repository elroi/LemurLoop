package com.elroi.lemurloop.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.elroi.lemurloop.domain.stopwatch.StopwatchLapCodec
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession

@Entity(tableName = "stopwatch_session")
data class StopwatchSessionEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val phase: String,
    val accumulatedMillis: Long,
    val runStartedElapsedRealtime: Long?,
    val lapsText: String
) {
    fun toDomain(): StopwatchSession {
        val parsedPhase = runCatching { StopwatchPhase.valueOf(phase) }.getOrNull()
            ?: return StopwatchSession.idle()
        return StopwatchSession(
            phase = parsedPhase,
            accumulatedMillis = accumulatedMillis.coerceAtLeast(0L),
            runStartedElapsedRealtime = runStartedElapsedRealtime,
            // Corrupt TEXT → empty laps; keep phase/accumulated (safe read policy).
            laps = StopwatchLapCodec.decode(lapsText)
        )
    }

    companion object {
        const val SINGLETON_ID = 1

        fun fromDomain(session: StopwatchSession): StopwatchSessionEntity {
            return StopwatchSessionEntity(
                id = SINGLETON_ID,
                phase = session.phase.name,
                accumulatedMillis = session.accumulatedMillis,
                runStartedElapsedRealtime = session.runStartedElapsedRealtime,
                lapsText = StopwatchLapCodec.encode(session.laps)
            )
        }
    }
}

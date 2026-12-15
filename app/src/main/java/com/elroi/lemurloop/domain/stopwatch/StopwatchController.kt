package com.elroi.lemurloop.domain.stopwatch

import com.elroi.lemurloop.domain.repository.StopwatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class StopwatchCommandResult {
    Applied,
    Refused
}

/**
 * Sole mutation path for UI, shade actions, boot clear, and wipe.
 * Constructed once via AppModule as a process singleton; all callers share this Mutex.
 */
class StopwatchController(
    private val repository: StopwatchRepository,
    private val shade: StopwatchSessionShade,
    private val nowElapsedRealtime: () -> Long
) {
    private val mutex = Mutex()
    private var pendingUndo: PendingDelete? = null

    fun observeAll(): Flow<List<StopwatchSession>> = repository.observeAll()

    suspend fun play(id: Long): StopwatchCommandResult = mutate(id) { session, now ->
        StopwatchTransitions.play(session, now)
    }

    suspend fun pause(id: Long): StopwatchCommandResult = mutate(id) { session, now ->
        StopwatchTransitions.pause(session, now)
    }

    suspend fun lap(id: Long): StopwatchCommandResult = mutate(id) { session, now ->
        StopwatchTransitions.lap(session, now)
    }

    suspend fun reset(id: Long): StopwatchCommandResult = mutate(id) { session, _ ->
        StopwatchTransitions.reset(session)
    }

    suspend fun create(): Long = mutex.withLock {
        repository.ensureSeeded()
        val id = repository.insert(StopwatchSession.idle())
        shade.sync(repository.getAll())
        id
    }

    suspend fun delete(id: Long): StopwatchCommandResult = mutex.withLock {
        val current = repository.get(id) ?: return@withLock StopwatchCommandResult.Refused
        val wasLast = repository.getAll().size == 1
        repository.deleteAndReseedIfLast(id)
        val seedId = if (wasLast) repository.getAll().singleOrNull()?.id else null
        pendingUndo = PendingDelete(current, seedId)
        shade.sync(repository.getAll())
        StopwatchCommandResult.Applied
    }

    suspend fun deleteFromEditor(id: Long): StopwatchCommandResult = mutex.withLock {
        if (pendingUndo?.session?.id == id) pendingUndo = null
        if (repository.get(id) == null) return@withLock StopwatchCommandResult.Applied
        repository.deleteAndReseedIfLast(id)
        shade.sync(repository.getAll())
        StopwatchCommandResult.Applied
    }

    suspend fun undo(): StopwatchCommandResult = mutex.withLock {
        val pending = pendingUndo ?: return@withLock StopwatchCommandResult.Refused
        pendingUndo = null
        repository.upsert(pending.session)
        val seed = pending.seedId?.let { repository.get(it) }
        if (seed != null && isUntouchedIdleSeed(seed)) {
            repository.delete(seed.id)
        }
        shade.sync(repository.getAll())
        StopwatchCommandResult.Applied
    }

    fun clearUndo(id: Long) {
        if (pendingUndo?.session?.id == id) pendingUndo = null
    }

    suspend fun setLabel(id: Long, label: String?): StopwatchCommandResult = mutex.withLock {
        val current = repository.get(id) ?: return@withLock StopwatchCommandResult.Refused
        val normalized = normalizeStopwatchLabel(label)
        repository.upsert(current.copy(label = normalized))
        shade.sync(repository.getAll())
        StopwatchCommandResult.Applied
    }

    suspend fun softRestore() = mutex.withLock {
        repository.ensureSeeded()
        val now = nowElapsedRealtime()
        val reconciled = repository.getAll().map { session ->
            StopwatchTransitions.reconcile(session, now)
        }
        reconciled.forEach { repository.upsert(it) }
        shade.sync(repository.getAll())
    }

    suspend fun forceClear() = mutex.withLock {
        repository.replaceAllWithIdleSeed()
        shade.sync(repository.getAll())
    }

    suspend fun clearForWipe() = mutex.withLock {
        shade.stopAndCancel()
        repository.replaceAllWithIdleSeed()
        shade.sync(repository.getAll())
    }

    /** TIME_SET while any Running: refresh chronometer wall-clock anchor without mutating domain time. */
    suspend fun refreshRunningNotificationWhen() = mutex.withLock {
        val sessions = repository.getAll()
        if (sessions.any { it.phase == StopwatchPhase.Running }) {
            shade.sync(sessions)
        }
    }

    private data class PendingDelete(val session: StopwatchSession, val seedId: Long?)

    private fun isUntouchedIdleSeed(session: StopwatchSession): Boolean {
        return session.label == null &&
            session.phase == StopwatchPhase.Idle &&
            session.accumulatedMillis == 0L &&
            session.runStartedElapsedRealtime == null &&
            session.laps.isEmpty()
    }

    private suspend fun mutate(
        id: Long,
        edit: (StopwatchSession, Long) -> StopwatchEdit
    ): StopwatchCommandResult = mutex.withLock {
        repository.ensureSeeded()
        val now = nowElapsedRealtime()
        val current = repository.get(id) ?: return@withLock StopwatchCommandResult.Refused
        val reconciled = StopwatchTransitions.reconcile(current, now)
        when (val result = edit(reconciled, now)) {
            is StopwatchEdit.Applied -> {
                repository.upsert(result.session)
                shade.sync(repository.getAll())
                StopwatchCommandResult.Applied
            }
            StopwatchEdit.Refused -> StopwatchCommandResult.Refused
        }
    }
}

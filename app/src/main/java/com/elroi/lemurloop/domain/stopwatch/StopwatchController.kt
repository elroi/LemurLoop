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

    fun observe(): Flow<StopwatchSession> = repository.observe()

    suspend fun play(): StopwatchCommandResult = mutate { session, now ->
        StopwatchTransitions.play(session, now)
    }

    suspend fun pause(): StopwatchCommandResult = mutate { session, now ->
        StopwatchTransitions.pause(session, now)
    }

    suspend fun lap(): StopwatchCommandResult = mutate { session, now ->
        StopwatchTransitions.lap(session, now)
    }

    suspend fun reset(): StopwatchCommandResult = mutate { session, _ ->
        StopwatchTransitions.reset(session)
    }

    suspend fun softRestore() = mutex.withLock {
        val now = nowElapsedRealtime()
        val reconciled = StopwatchTransitions.reconcile(repository.get(), now)
        repository.upsert(reconciled)
        shade.sync(reconciled)
    }

    suspend fun forceClear() = mutex.withLock {
        val idle = StopwatchTransitions.forceClear(repository.get())
        repository.upsert(idle)
        shade.sync(idle)
    }

    suspend fun clearForWipe() = mutex.withLock {
        shade.stopAndCancel()
        repository.clear()
    }

    /** TIME_SET while Running: refresh chronometer wall-clock anchor without mutating domain time. */
    suspend fun refreshRunningNotificationWhen() = mutex.withLock {
        val session = repository.get()
        if (session.phase == StopwatchPhase.Running) {
            shade.sync(session)
        }
    }

    private suspend fun mutate(
        edit: (StopwatchSession, Long) -> StopwatchEdit
    ): StopwatchCommandResult = mutex.withLock {
        val now = nowElapsedRealtime()
        val current = StopwatchTransitions.reconcile(repository.get(), now)
        when (val result = edit(current, now)) {
            is StopwatchEdit.Applied -> {
                repository.upsert(result.session)
                shade.sync(result.session)
                StopwatchCommandResult.Applied
            }
            StopwatchEdit.Refused -> StopwatchCommandResult.Refused
        }
    }
}

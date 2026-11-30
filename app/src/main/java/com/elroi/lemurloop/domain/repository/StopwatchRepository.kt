package com.elroi.lemurloop.domain.repository

import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import kotlinx.coroutines.flow.Flow

interface StopwatchRepository {
    fun observe(): Flow<StopwatchSession>
    suspend fun get(): StopwatchSession
    suspend fun upsert(session: StopwatchSession)
    suspend fun clear()
}

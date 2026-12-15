package com.elroi.lemurloop.domain.repository

import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import kotlinx.coroutines.flow.Flow

interface StopwatchRepository {
    fun observeAll(): Flow<List<StopwatchSession>>
    suspend fun getAll(): List<StopwatchSession>
    suspend fun get(id: Long): StopwatchSession?
    suspend fun insert(session: StopwatchSession): Long
    suspend fun upsert(session: StopwatchSession)
    suspend fun ensureSeeded()
    suspend fun delete(id: Long)
    suspend fun deleteAndReseedIfLast(id: Long)
    suspend fun replaceAllWithIdleSeed()
}

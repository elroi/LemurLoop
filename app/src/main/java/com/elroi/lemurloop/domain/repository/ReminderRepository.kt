package com.elroi.lemurloop.domain.repository

import com.elroi.lemurloop.domain.reminder.Reminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun observeAll(): Flow<List<Reminder>>
    suspend fun getAll(): List<Reminder>
    suspend fun getById(id: Long): Reminder?
    suspend fun upsert(reminder: Reminder): Long
    suspend fun delete(id: Long)
    suspend fun deleteAll()
    suspend fun count(): Int
}

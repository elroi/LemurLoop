package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.data.local.dao.ReminderDao
import com.elroi.lemurloop.data.local.entity.ReminderEntity
import com.elroi.lemurloop.domain.reminder.Reminder
import com.elroi.lemurloop.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderRepositoryImpl(
    private val dao: ReminderDao
) : ReminderRepository {
    override fun observeAll(): Flow<List<Reminder>> {
        return dao.observeAll().map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun getAll(): List<Reminder> {
        return dao.getAll().map { it.toDomain() }
    }

    override suspend fun getById(id: Long): Reminder? {
        return dao.getById(id)?.toDomain()
    }

    override suspend fun upsert(reminder: Reminder): Long {
        return dao.upsert(ReminderEntity.fromDomain(reminder))
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun deleteAll() {
        dao.deleteAll()
    }

    override suspend fun count(): Int = dao.count()
}

package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.data.local.dao.StopwatchSessionDao
import com.elroi.lemurloop.data.local.entity.StopwatchSessionEntity
import com.elroi.lemurloop.domain.repository.StopwatchRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StopwatchRepositoryImpl(
    private val dao: StopwatchSessionDao
) : StopwatchRepository {

    override fun observeAll(): Flow<List<StopwatchSession>> {
        return dao.observeAll().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getAll(): List<StopwatchSession> {
        return dao.getAll().map { it.toDomain() }
    }

    override suspend fun get(id: Long): StopwatchSession? {
        return dao.get(id)?.toDomain()
    }

    override suspend fun insert(session: StopwatchSession): Long {
        return dao.insert(StopwatchSessionEntity.fromDomain(session.copy(id = 0L)))
    }

    override suspend fun upsert(session: StopwatchSession) {
        require(session.id > 0L) { "upsert requires a persisted id" }
        dao.upsert(StopwatchSessionEntity.fromDomain(session))
    }

    override suspend fun ensureSeeded() {
        dao.ensureSeeded()
    }

    override suspend fun delete(id: Long) {
        dao.delete(id)
    }

    override suspend fun deleteAndReseedIfLast(id: Long) {
        dao.deleteAndReseedIfLast(id)
    }

    override suspend fun replaceAllWithIdleSeed() {
        dao.replaceAllWithIdleSeed()
    }
}

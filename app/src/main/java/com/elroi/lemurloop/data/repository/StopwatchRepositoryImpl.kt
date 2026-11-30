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

    override fun observe(): Flow<StopwatchSession> {
        return dao.observe().map { entity -> entity?.toDomain() ?: StopwatchSession.idle() }
    }

    override suspend fun get(): StopwatchSession {
        return dao.get()?.toDomain() ?: StopwatchSession.idle()
    }

    override suspend fun upsert(session: StopwatchSession) {
        dao.upsert(StopwatchSessionEntity.fromDomain(session))
    }

    override suspend fun clear() {
        dao.clear()
    }
}

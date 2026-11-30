package com.elroi.lemurloop.domain.repository

import com.elroi.lemurloop.domain.stopwatch.StopwatchSettings
import kotlinx.coroutines.flow.Flow

interface StopwatchSettingsRepository {
    suspend fun get(): StopwatchSettings
    fun observe(): Flow<StopwatchSettings>
    suspend fun update(settings: StopwatchSettings)
    suspend fun clear()
}

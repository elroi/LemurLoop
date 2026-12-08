package com.elroi.lemurloop.domain.repository

import com.elroi.lemurloop.domain.alarm.QuickAlarmSettings
import kotlinx.coroutines.flow.Flow

interface QuickAlarmSettingsRepository {
    suspend fun get(): QuickAlarmSettings
    fun observe(): Flow<QuickAlarmSettings>
    /** Atomic read-modify-write inside one DataStore edit. */
    suspend fun update(transform: (QuickAlarmSettings) -> QuickAlarmSettings)
    suspend fun clear()
}

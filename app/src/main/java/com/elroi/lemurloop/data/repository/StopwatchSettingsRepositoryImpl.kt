package com.elroi.lemurloop.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class StopwatchSettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : StopwatchSettingsRepository {

    override suspend fun get(): StopwatchSettings = read(dataStore.data.first())

    override fun observe(): Flow<StopwatchSettings> = dataStore.data.map { read(it) }

    override suspend fun update(settings: StopwatchSettings) {
        dataStore.edit { prefs ->
            prefs[KEEP_SCREEN_ON] = settings.keepScreenOn
        }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private fun read(prefs: Preferences): StopwatchSettings {
        return StopwatchSettings(
            keepScreenOn = prefs[KEEP_SCREEN_ON] ?: true
        )
    }

    companion object {
        private val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    }
}

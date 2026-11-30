package com.elroi.lemurloop.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.elroi.lemurloop.domain.stopwatch.StopwatchBootClearStore
import kotlinx.coroutines.flow.first

class StopwatchBootClearStoreImpl(
    private val dataStore: DataStore<Preferences>
) : StopwatchBootClearStore {

    override suspend fun getLastHandledBootCount(): Int? {
        return dataStore.data.first()[LAST_HANDLED_BOOT_COUNT]
    }

    override suspend fun setLastHandledBootCount(bootCount: Int) {
        dataStore.edit { prefs ->
            prefs[LAST_HANDLED_BOOT_COUNT] = bootCount
        }
    }

    companion object {
        private val LAST_HANDLED_BOOT_COUNT = intPreferencesKey("last_handled_boot_count")
    }
}

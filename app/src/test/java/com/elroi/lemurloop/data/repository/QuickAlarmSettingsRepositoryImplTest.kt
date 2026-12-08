package com.elroi.lemurloop.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.elroi.lemurloop.domain.alarm.QuickAlarmSettings
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class QuickAlarmSettingsRepositoryImplTest {

    @Test
    fun get_emptyStore_usesFactoryFreshDefaults() = runBlocking {
        withRepository { repository ->
            assertEquals(QuickAlarmSettings(), repository.get())
            assertEquals(3, repository.get().mathProblemCount)
            assertEquals("", repository.get().defaultLabel)
            assertEquals(listOf(30, 120, 480), repository.get().presetMinutes)
        }
    }

    @Test
    fun update_transform_isAtomicAndClamps() = runBlocking {
        withRepository { repository ->
            repository.update { current ->
                current.copy(
                    defaultLabel = "Nap",
                    preset0Minutes = 15,
                    mathProblemCount = 99,
                    aiPersona = "COMEDIAN",
                )
            }
            val stored = repository.get()
            assertEquals("Nap", stored.defaultLabel)
            assertEquals(15, stored.preset0Minutes)
            assertEquals(10, stored.mathProblemCount)
            assertEquals("COACH", stored.aiPersona)
        }
    }

    @Test
    fun clear_restoresFactoryDefaults() = runBlocking {
        withRepository { repository ->
            repository.update { it.copy(defaultDurationMinutes = 45, preset1Minutes = 90) }
            repository.clear()
            assertEquals(QuickAlarmSettings(), repository.get())
        }
    }

    private suspend fun withRepository(
        block: suspend (QuickAlarmSettingsRepositoryImpl) -> Unit
    ) {
        val directory = kotlin.io.path.createTempDirectory("quick-alarm-settings").toFile()
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val store = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File(directory, "quick_alarm_settings.preferences_pb") }
        )
        try {
            block(QuickAlarmSettingsRepositoryImpl(store))
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }
}

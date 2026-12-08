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

    @Test
    fun update_ringProfileFields_roundTrip() = runBlocking {
        withRepository { repository ->
            repository.update {
                it.copy(
                    isSoundEnabled = false,
                    isVibrate = true,
                    defaultSoundUri = "content://media/alarm/7",
                    isGentleWake = true,
                    crescendoDurationMinutes = 4,
                    vibrationPattern = "PULSE",
                    vibrationCrescendoStartGapSeconds = 12,
                    isSmoothFadeOut = false,
                    isSnoozeEnabled = false,
                    snoozeDurationMinutes = 8,
                    isEvasiveSnooze = true,
                    evasiveSnoozesBeforeMoving = 2,
                    mathDifficulty = 2,
                    mathProblemCount = 5,
                    mathGraduallyIncreaseDifficulty = true,
                    smileToDismiss = true,
                    smileFallbackMethod = "NONE",
                    isSmartWakeupEnabled = true,
                    wakeupCheckDelayMinutes = 4,
                    wakeupCheckTimeoutSeconds = 45,
                    isBriefingEnabled = false,
                    isTtsEnabled = false,
                    briefingTimeoutSeconds = 40,
                )
            }
            val stored = repository.get()
            assertEquals(false, stored.isSoundEnabled)
            assertEquals(true, stored.isVibrate)
            assertEquals("content://media/alarm/7", stored.defaultSoundUri)
            assertEquals(true, stored.isGentleWake)
            assertEquals(4, stored.crescendoDurationMinutes)
            assertEquals("RAPID_PULSE", stored.vibrationPattern)
            assertEquals(12, stored.vibrationCrescendoStartGapSeconds)
            assertEquals(false, stored.isSmoothFadeOut)
            assertEquals(false, stored.isSnoozeEnabled)
            assertEquals(8, stored.snoozeDurationMinutes)
            assertEquals(true, stored.isEvasiveSnooze)
            assertEquals(2, stored.evasiveSnoozesBeforeMoving)
            assertEquals(2, stored.mathDifficulty)
            assertEquals(5, stored.mathProblemCount)
            assertEquals(true, stored.mathGraduallyIncreaseDifficulty)
            assertEquals(true, stored.smileToDismiss)
            assertEquals("NONE", stored.smileFallbackMethod)
            assertEquals(true, stored.isSmartWakeupEnabled)
            assertEquals(4, stored.wakeupCheckDelayMinutes)
            assertEquals(45, stored.wakeupCheckTimeoutSeconds)
            assertEquals(false, stored.isBriefingEnabled)
            assertEquals(false, stored.isTtsEnabled)
            assertEquals(40, stored.briefingTimeoutSeconds)
            assertEquals("COACH", stored.aiPersona)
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

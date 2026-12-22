package com.elroi.lemurloop.service

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FullBriefingPlaybackWiringTest {
    private val alarmService = File(
        "src/main/java/com/elroi/lemurloop/service/AlarmService.kt"
    ).readText()
    private val settingsViewModel = File(
        "src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt"
    ).readText()

    @Test
    fun alarmAndFullPreview_useCompletionAwarePlaybackRunner() {
        assertTrue(alarmService.contains("FullBriefingPlayback.play("))
        assertTrue(settingsViewModel.contains("FullBriefingPlayback.play("))
        assertTrue(alarmService.contains("prepared.personaId"))
        assertTrue(settingsViewModel.contains("ready.personaId"))
    }
}

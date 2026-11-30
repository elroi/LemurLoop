package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.domain.repository.StopwatchSettingsRepository
import com.elroi.lemurloop.domain.stopwatch.StopwatchController

class StopwatchDataWiper(
    private val controller: StopwatchController,
    private val settingsRepository: StopwatchSettingsRepository
) {
    suspend fun wipe() {
        controller.clearForWipe()
        settingsRepository.clear()
    }
}

package com.elroi.lemurloop.data.repository

import com.elroi.lemurloop.domain.repository.QuickAlarmSettingsRepository

class QuickAlarmDataWiper(
    private val settingsRepository: QuickAlarmSettingsRepository,
) {
    suspend fun wipe() {
        settingsRepository.clear()
    }
}

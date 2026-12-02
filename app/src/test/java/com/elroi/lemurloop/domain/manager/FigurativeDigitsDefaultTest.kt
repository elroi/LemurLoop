package com.elroi.lemurloop.domain.manager

import com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitsConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lock SettingsManager / ViewModel missing-key defaults to
 * [FigurativeDigitsConfig.DEFAULT_ENABLED] so they cannot diverge the way
 * AlarmDefaults mathDifficulty once did (data-class vs flow fallback).
 */
class FigurativeDigitsDefaultTest {

    private val settingsManagerSource = File(
        "src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt"
    ).readText()

    private val settingsViewModelSource = File(
        "src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt"
    ).readText()

    @Test
    fun settingsManager_figurativeFlows_useSharedDefaultEnabledConstant() {
        assertTrue(
            "isFigurativeLemurDigitsEnabledFlow must fall back to FigurativeDigitsConfig.DEFAULT_ENABLED",
            settingsManagerSource.contains(
                "preferences[IS_FIGURATIVE_LEMUR_DIGITS_ENABLED] ?: FigurativeDigitsConfig.DEFAULT_ENABLED"
            )
        )
        assertTrue(
            "figurativeDigitsConfigFlow.enabled must use FigurativeDigitsConfig.DEFAULT_ENABLED",
            settingsManagerSource.contains(
                "enabled = preferences[IS_FIGURATIVE_LEMUR_DIGITS_ENABLED] ?: FigurativeDigitsConfig.DEFAULT_ENABLED"
            )
        )
        assertFalse(
            "Do not hardcode ?: false for figurative digits after founder accept default ON",
            Regex("""IS_FIGURATIVE_LEMUR_DIGITS_ENABLED]\s*\?:\s*false""")
                .containsMatchIn(settingsManagerSource)
        )
    }

    @Test
    fun settingsViewModel_stateIn_usesSharedDefaultEnabledConstant() {
        assertTrue(
            "stateIn initial for figurative flag must use FigurativeDigitsConfig.DEFAULT_ENABLED",
            settingsViewModelSource.contains(
                "stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FigurativeDigitsConfig.DEFAULT_ENABLED)"
            )
        )
    }
}

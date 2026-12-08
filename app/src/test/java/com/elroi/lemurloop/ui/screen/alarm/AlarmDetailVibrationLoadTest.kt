package com.elroi.lemurloop.ui.screen.alarm

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * PR0: editing an alarm must load vibration fields from the Room row. Omitting them
 * leaves Compose state at general AlarmDefaults, so Save overwrites the stored pattern
 * / crescendo gap (Quick Alarm and any custom row).
 *
 * Compose load wiring cannot be proven in unit tests (no androidTest suite); this
 * source contract fails if the load block drops the assignments again.
 */
class AlarmDetailVibrationLoadTest {

    private val detailSource = File(
        "src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt"
    ).readText()

    @Test
    fun alarmDetailScreen_loadBlock_assignsVibrationPatternFromAlarmRow() {
        assertTrue(
            "Load path must set vibrationPattern = it.vibrationPattern before snapshot/save",
            detailSource.contains("vibrationPattern = it.vibrationPattern")
        )
    }

    @Test
    fun alarmDetailScreen_loadBlock_assignsVibrationCrescendoGapFromAlarmRow() {
        assertTrue(
            "Load path must set vibrationCrescendoStartGapSeconds from the alarm row",
            detailSource.contains(
                "vibrationCrescendoStartGapSeconds = it.vibrationCrescendoStartGapSeconds"
            )
        )
    }
}

package com.elroi.lemurloop.ui.screen.stopwatch

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * JVM lock for Option 2 surfaces: detail + list home cards use figurative hybrid;
 * laps stay plain. List reuses TimerList (40.sp); detail keeps StopwatchFocus.
 */
class StopwatchFigurativeHybridSurfacesTest {

    private fun read(relative: String): String {
        val roots = listOf(
            File("app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch"),
            File("src/main/java/com/elroi/lemurloop/ui/screen/stopwatch")
        )
        val file = roots.map { File(it, relative) }.firstOrNull { it.isFile }
            ?: error("Missing $relative under ${roots.joinToString()}")
        return file.readText()
    }

    @Test
    fun stopwatchDetail_enablesFigurativeHybrid() {
        val detail = read("StopwatchDetailScreen.kt")
        assertTrue(
            "Detail hero must request figurativeHybrid = true",
            detail.contains("figurativeHybrid = true") ||
                detail.contains("figurativeHybrid=true")
        )
    }

    @Test
    fun stopwatchListCard_enablesFigurativeHybridWithTimerListRole() {
        val list = read("StopwatchScreen.kt")
        // Card elapsed must opt into hybrid (not rely on a flipped default that would
        // also paint lap rows if they ever call StopwatchDigits).
        assertTrue(
            "List/home StopwatchCard must pass figurativeHybrid = true",
            list.contains("figurativeHybrid = true") ||
                list.contains("figurativeHybrid=true")
        )
        assertTrue(
            "List hybrid reuses TimerList (40.sp); no new StopwatchList role without OK",
            list.contains("FigurativeDigitRole.TimerList")
        )
        assertFalse(
            "Do not invent FigurativeDigitRole.StopwatchList without a new OK",
            list.contains("FigurativeDigitRole.StopwatchList")
        )
        assertTrue(
            "Detail-scale StopwatchFocus must remain available for figurativeHybrid callers",
            list.contains("FigurativeDigitRole.StopwatchFocus")
        )
    }

    @Test
    fun stopwatchLapRows_stayPlainTextFormatter() {
        val list = read("StopwatchScreen.kt")
        // Lap summary / LapList use formatStopwatchElapsed via Text, not StopwatchDigits.
        val lapListBlock = list.substringAfter("fun LapList", "")
        assertTrue("LapList composable should exist", lapListBlock.isNotEmpty())
        assertFalse(
            "LapList must not call StopwatchDigits (laps stay plain)",
            lapListBlock.contains("StopwatchDigits(")
        )
    }
}

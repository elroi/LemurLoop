package com.elroi.lemurloop.ui.screen.stopwatch

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * JVM lock for Option 2 surfaces: detail uses figurative hybrid; list/laps stay plain.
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
    fun stopwatchListCard_doesNotEnableFigurativeHybrid() {
        val list = read("StopwatchScreen.kt")
        // Card elapsed StopwatchDigits must stay default/plain (no figurativeHybrid true).
        assertFalse(
            "List/home StopwatchScreen must not pass figurativeHybrid = true",
            list.contains("figurativeHybrid = true") ||
                list.contains("figurativeHybrid=true")
        )
    }
}

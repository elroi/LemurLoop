package com.elroi.lemurloop.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ListRowFamilyTest {

    @Test
    fun metrics_matchTheSharedRowLock() {
        assertEquals(16, ListRowMetrics.horizontalInsetDp)
        assertEquals(16, ListRowMetrics.listTopPaddingDp)
        assertEquals(88, ListRowMetrics.listBottomPaddingDp)
        assertEquals(12, ListRowMetrics.cardGapDp)
        assertEquals(16, ListRowMetrics.cardPaddingDp)
    }

    @Test
    fun lists_useTheSharedPadding() {
        listOf(
            "alarm/AlarmListScreen.kt",
            "timer/TimerScreen.kt",
            "stopwatch/StopwatchScreen.kt",
            "reminder/ReminderListScreen.kt",
        ).forEach { relative ->
            val source = read(relative)
            assertTrue("$relative uses the shared inset", source.contains("ListRowMetrics.horizontalInsetDp"))
            assertTrue("$relative uses the shared top padding", source.contains("ListRowMetrics.listTopPaddingDp"))
            assertTrue("$relative uses the shared bottom padding", source.contains("ListRowMetrics.listBottomPaddingDp"))
            assertTrue("$relative uses the shared card gap", source.contains("ListRowMetrics.cardGapDp"))
            assertTrue("$relative uses the shared card padding", source.contains("ListRowMetrics.cardPaddingDp"))
        }
    }

    @Test
    fun alarmItem_putsTheNameAboveTheTime() {
        val item = read("alarm/AlarmListScreen.kt").substringAfter("fun AlarmItem(")
        val titleAt = item.indexOf("AlarmListTitle.text")
        val timeAt = item.indexOf("headlineLarge")
        assertTrue("Alarm card must resolve a title", titleAt >= 0)
        assertTrue("The name sits above the large time", timeAt > titleAt)
    }

    @Test
    fun timerRow_putsDigitsUnderTheName() {
        val row = read("timer/TimerScreen.kt")
            .substringAfter("private fun TimerRow(")
            .substringBefore("private fun TimerRowMenu")
        val menuAt = row.indexOf("TimerRowMenu(")
        val digitsAt = row.indexOf("TimerDigits(")
        assertTrue(menuAt >= 0)
        assertTrue("Digits follow the name row, under the overflow", digitsAt > menuAt)
        assertFalse(row.contains("padding(12.dp)"))
        assertFalse("The side-by-side label reservation is gone", row.contains("labelMin"))
    }

    @Test
    fun stopwatchCard_putsDigitsUnderTheName() {
        val card = read("stopwatch/StopwatchScreen.kt")
            .substringAfter("private fun StopwatchCard(")
            .substringBefore("internal fun StopwatchDigits")
        assertFalse(
            "The name no longer shares a row with the digits",
            card.contains("Modifier.weight(1f)")
        )
        assertTrue(card.contains("StopwatchDigits("))
        assertTrue(card.contains("figurativeHybrid = true"))
        assertTrue(card.contains("FigurativeDigitRole.TimerList"))
    }

    @Test
    fun reminderRow_usesEvenCardPadding() {
        val row = read("reminder/ReminderListScreen.kt").substringAfter("private fun ReminderRow(")
        assertFalse(row.contains("end = 4.dp"))
        assertTrue(row.contains("ListRowMetrics.cardPaddingDp"))
        assertTrue(row.contains("titleMedium"))
    }

    private fun read(relative: String): String {
        val roots = listOf(
            File("app/src/main/java/com/elroi/lemurloop/ui/screen"),
            File("src/main/java/com/elroi/lemurloop/ui/screen"),
        )
        val file = roots.map { File(it, relative) }.firstOrNull { it.isFile }
            ?: error("Missing $relative under ${roots.joinToString()}")
        return file.readText()
    }
}

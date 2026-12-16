package com.elroi.lemurloop.ui.screen.alarm

import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmListTitleTest {

    @Test
    fun text_nullLabel_usesDefaultTitle() {
        assertEquals("Alarm", AlarmListTitle.text(label = null, defaultTitle = "Alarm"))
    }

    @Test
    fun text_blankLabel_usesDefaultTitle() {
        assertEquals("Alarm", AlarmListTitle.text(label = "  ", defaultTitle = "Alarm"))
    }

    @Test
    fun text_namedLabel_keepsTheName() {
        assertEquals("Weekday", AlarmListTitle.text(label = "Weekday", defaultTitle = "Alarm"))
    }
}

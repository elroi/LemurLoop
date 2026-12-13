package com.elroi.lemurloop.ui.navigation

import androidx.navigation.NavType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderRoutesTest {

    @Test
    fun routes_matchSeparateListNewAndEdit() {
        assertEquals("reminders", Screen.Reminders.route)
        assertEquals("reminder_new", Screen.ReminderNew.route)
        assertEquals("reminder_edit/{id}", Screen.ReminderEdit.route)
        assertEquals("reminder_edit/9", Screen.ReminderEdit.createRoute(9L))
        assertEquals("reminder_about_priority", Screen.ReminderAboutPriority.route)
    }

    @Test
    fun editRoute_usesNonNullLongId() {
        val named = Screen.ReminderEdit.arguments.single()
        val argument = named.argument
        assertEquals("id", named.name)
        assertEquals(NavType.LongType, argument.type)
        assertFalse(argument.type.isNullableAllowed)
        assertFalse(argument.isNullable)
        assertFalse(argument.isDefaultValuePresent)
    }

    @Test
    fun showsHomeBar_listTrueEditorFalse() {
        assertTrue(showsHomeBar(Screen.Reminders.route))
        assertFalse(showsHomeBar(Screen.ReminderNew.route))
        assertFalse(showsHomeBar(Screen.ReminderEdit.createRoute(7L)))
        assertFalse(showsHomeBar(Screen.ReminderAboutPriority.route))
    }
}

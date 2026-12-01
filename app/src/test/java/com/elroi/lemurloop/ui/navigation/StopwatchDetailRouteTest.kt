package com.elroi.lemurloop.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchDetailRouteTest {

    @Test
    fun createRoute_embedsStopwatchId() {
        assertEquals("stopwatch/42", Screen.StopwatchDetail.createRoute(42L))
    }

    @Test
    fun detailRoute_differsFromListTabRoute() {
        assertEquals("stopwatch", Screen.Stopwatch.route)
        assertEquals("stopwatch/{stopwatchId}", Screen.StopwatchDetail.route)
        assertFalse(Screen.Stopwatch.route == Screen.StopwatchDetail.route)
    }

    @Test
    fun showsHomeBar_falseForDetailRoute() {
        assertTrue(showsHomeBar(Screen.Stopwatch.route))
        assertFalse(showsHomeBar(Screen.StopwatchDetail.createRoute(7L)))
    }
}

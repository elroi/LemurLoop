package com.elroi.lemurloop.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import com.elroi.lemurloop.R

enum class HomeDestination {
    AlarmList,
    Timer,
    Stopwatch,
    Reminders,
}

/** Which slot [HomeTabRoute] must render for a destination. */
enum class HomeTabBody {
    AlarmList,
    Timer,
    Stopwatch,
    Reminders,
}

fun homeTabBody(destination: HomeDestination): HomeTabBody = when (destination) {
    HomeDestination.AlarmList -> HomeTabBody.AlarmList
    HomeDestination.Timer -> HomeTabBody.Timer
    HomeDestination.Stopwatch -> HomeTabBody.Stopwatch
    HomeDestination.Reminders -> HomeTabBody.Reminders
}

data class HomeTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val destination: HomeDestination,
)

val homeTabs: List<HomeTab> = listOf(
    HomeTab(Screen.AlarmList.route, R.string.home_tab_alarms, Icons.Filled.Alarm, HomeDestination.AlarmList),
    HomeTab(Screen.Timer.route, R.string.home_tab_timer, Icons.Filled.Timer, HomeDestination.Timer),
    HomeTab(Screen.Stopwatch.route, R.string.home_tab_stopwatch, Icons.Filled.AvTimer, HomeDestination.Stopwatch),
    HomeTab(Screen.Reminders.route, R.string.home_tab_reminders, Icons.Filled.Notifications, HomeDestination.Reminders),
)

fun selectedHomeTab(route: String?): HomeTab? = homeTabs.firstOrNull { it.route == route }

fun showsHomeBar(route: String?): Boolean = selectedHomeTab(route) != null

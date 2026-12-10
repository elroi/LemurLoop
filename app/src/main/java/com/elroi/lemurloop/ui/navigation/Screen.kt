package com.elroi.lemurloop.ui.navigation

sealed class Screen(val route: String) {
    object AlarmList : Screen("alarm_list")
    object Timer : Screen("timer")
    object TimerNew : Screen("timer_new")
    object TimerFocus : Screen("timer_focus/{timerId}") {
        fun createRoute(timerId: Long) = "timer_focus/$timerId"
    }
    object TimerSettings : Screen("timer_settings")
    object Stopwatch : Screen("stopwatch")
    object StopwatchDetail : Screen("stopwatch/{stopwatchId}") {
        fun createRoute(stopwatchId: Long) = "stopwatch/$stopwatchId"
    }
    object StopwatchSettings : Screen("stopwatch_settings")
    object QuickAlarmSettings : Screen("quick_alarm_settings")
    object SleepTab : Screen("sleep")
    object AlarmDetail : Screen("alarm_detail?alarmId={alarmId}") {
        fun createRoute(alarmId: String) = "alarm_detail?alarmId=$alarmId"
        val arguments = listOf(
            androidx.navigation.navArgument("alarmId") {
                type = androidx.navigation.NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    }
    object SleepTracking : Screen("sleep_tracking")
    object Settings : Screen("settings")
    object Help : Screen("help")
    /** Route for initial app load (no args). Use this as startDestination. */
    object Onboarding : Screen("onboarding") {
        /** Route with isReplay for replay-from-settings. Use navigate(OnboardingReplay) for replay. */
        object OnboardingReplay : Screen("onboarding_replay")
        fun createRoute(isReplay: Boolean = false) =
            if (isReplay) OnboardingReplay.route else Onboarding.route
    }
    object AlarmWizard : Screen("alarm_wizard")
    object LemurChat : Screen("lemur_chat")
    object About : Screen("about")
    object DiagnosticLogs : Screen("diagnostic_logs")
    object Reminders : Screen("reminders")
    object ReminderNew : Screen("reminder_new")
    /** Non-null [androidx.navigation.NavType.LongType]. Never a nullable Long. */
    object ReminderEdit : Screen("reminder_edit/{id}") {
        fun createRoute(id: Long) = "reminder_edit/$id"
        val arguments = listOf(
            androidx.navigation.navArgument("id") {
                type = androidx.navigation.NavType.LongType
            }
        )
    }
    object ReminderAboutPriority : Screen("reminder_about_priority")
}

package com.elroi.lemurloop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.elroi.lemurloop.ui.screen.alarm.AlarmListScreen
import com.elroi.lemurloop.ui.screen.home.FeatureUnavailableScreen
import com.elroi.lemurloop.ui.screen.onboarding.OnboardingScreen

@Composable
fun LemurLoopNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.AlarmList.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(
                isReplay = false,
                onFinished = { createAlarm ->
                    if (createAlarm) {
                        navController.navigate(Screen.AlarmList.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                        navController.navigate(Screen.AlarmWizard.route)
                    } else {
                        navController.navigate(Screen.AlarmList.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(route = Screen.Onboarding.OnboardingReplay.route) {
            OnboardingScreen(
                isReplay = true,
                onFinished = { createAlarm ->
                    val popped = navController.popBackStack(Screen.AlarmList.route, inclusive = false)
                    if (!popped) {
                        navController.navigate(Screen.AlarmList.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                    if (createAlarm) {
                        navController.navigate(Screen.AlarmWizard.route)
                    }
                }
            )
        }

        composable(Screen.AlarmList.route) {
            HomeTabRoute(
                route = Screen.AlarmList.route,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                // Named: a trailing lambda would bind to `timer` and leave Alarms blank.
                alarmList = {
                    AlarmListScreen(
                        onNavigateToDetail = { alarmId ->
                            if (alarmId == "WIZARD") {
                                navController.navigate(Screen.AlarmWizard.route)
                            } else {
                                navController.navigate(Screen.AlarmDetail.createRoute(alarmId ?: ""))
                            }
                        },
                        onNavigateToSettings = {
                            navController.navigate(Screen.Settings.route)
                        },
                        onNavigateToChat = {
                            navController.navigate(Screen.LemurChat.route)
                        },
                        onNavigateToQuickAlarmSettings = {
                            navController.navigate(Screen.QuickAlarmSettings.route)
                        },
                        onNavigateToReminder = {
                            navController.navigate(Screen.Reminders.route)
                        },
                    )
                },
            )
        }

        composable(Screen.Reminders.route) {
            com.elroi.lemurloop.ui.screen.reminder.ReminderListScreen(
                onBack = { navController.navigateUp() },
                onAdd = { navController.navigate(Screen.ReminderNew.route) },
                onOpen = { id -> navController.navigate(Screen.ReminderEdit.createRoute(id)) },
            )
        }
        composable(Screen.ReminderNew.route) {
            com.elroi.lemurloop.ui.screen.reminder.ReminderEditorScreen(
                onBack = { navController.navigateUp() },
                onAboutPriority = { navController.navigate(Screen.ReminderAboutPriority.route) },
            )
        }
        composable(
            route = Screen.ReminderEdit.route,
            arguments = Screen.ReminderEdit.arguments,
        ) {
            com.elroi.lemurloop.ui.screen.reminder.ReminderEditorScreen(
                onBack = { navController.navigateUp() },
                onAboutPriority = { navController.navigate(Screen.ReminderAboutPriority.route) },
            )
        }
        composable(Screen.ReminderAboutPriority.route) {
            com.elroi.lemurloop.ui.screen.reminder.ReminderAboutPriorityScreen(
                onBack = { navController.navigateUp() },
            )
        }

        composable(Screen.Timer.route) {
            HomeTabRoute(
                route = Screen.Timer.route,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                timer = {
                    com.elroi.lemurloop.ui.screen.timer.TimerScreen(
                        onAdd = { navController.navigate(Screen.TimerNew.route) },
                        onOpen = { timerId -> navController.navigate(Screen.TimerFocus.createRoute(timerId)) },
                        onOpenSettings = { navController.navigate(Screen.TimerSettings.route) },
                    )
                },
            )
        }
        composable(Screen.TimerNew.route) {
            com.elroi.lemurloop.ui.screen.timer.TimerKeypadScreen(
                navController = navController,
                onBack = { navController.navigateUp() },
                onOpenSettings = { navController.navigate(Screen.TimerSettings.route) },
            )
        }
        composable(
            route = Screen.TimerFocus.route,
            arguments = listOf(
                androidx.navigation.navArgument("timerId") {
                    type = androidx.navigation.NavType.LongType
                }
            )
        ) { entry ->
            com.elroi.lemurloop.ui.screen.timer.TimerFocusScreen(
                timerId = entry.arguments?.getLong("timerId") ?: 0L,
                navController = navController,
                onBack = { navController.navigateUp() },
            )
        }
        composable(Screen.TimerSettings.route) {
            com.elroi.lemurloop.ui.screen.timer.TimerSettingsScreen(
                onBack = { navController.navigateUp() },
            )
        }

        composable(Screen.Stopwatch.route) {
            HomeTabRoute(
                route = Screen.Stopwatch.route,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                stopwatch = {
                    com.elroi.lemurloop.ui.screen.stopwatch.StopwatchScreen(
                        onOpenSettings = { navController.navigate(Screen.StopwatchSettings.route) },
                        onOpenDetail = { id ->
                            navController.navigate(Screen.StopwatchDetail.createRoute(id))
                        },
                    )
                },
            )
        }
        composable(
            route = Screen.StopwatchDetail.route,
            arguments = listOf(
                androidx.navigation.navArgument("stopwatchId") {
                    type = androidx.navigation.NavType.LongType
                }
            )
        ) { entry ->
            com.elroi.lemurloop.ui.screen.stopwatch.StopwatchDetailScreen(
                stopwatchId = entry.arguments?.getLong("stopwatchId") ?: 0L,
                navController = navController,
                onBack = { navController.navigateUp() },
            )
        }
        composable(Screen.StopwatchSettings.route) {
            com.elroi.lemurloop.ui.screen.stopwatch.StopwatchSettingsScreen(
                onBack = { navController.navigateUp() },
            )
        }
        composable(Screen.QuickAlarmSettings.route) {
            com.elroi.lemurloop.ui.screen.alarm.QuickAlarmSettingsScreen(
                onBack = { navController.navigateUp() },
            )
        }
        composable(Screen.SleepTab.route) {
            HomeTabRoute(
                route = Screen.SleepTab.route,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                alarmList = {},
            )
        }

        composable(Screen.LemurChat.route) {
            com.elroi.lemurloop.ui.screen.alarm.LemurChatScreen(
                onNavigateUp = { navController.navigateUp() },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToWizard = {
                    navController.navigate(Screen.AlarmWizard.route) {
                        popUpTo(Screen.LemurChat.route) { inclusive = true }
                    }
                },
                onNavigateToDetailed = { alarmId ->
                    navController.navigate(Screen.AlarmDetail.createRoute(alarmId ?: "")) {
                        popUpTo(Screen.LemurChat.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(
            route = Screen.AlarmDetail.route,
            arguments = Screen.AlarmDetail.arguments
        ) { backStackEntry ->
            val alarmId = backStackEntry.arguments?.getString("alarmId")
            com.elroi.lemurloop.ui.screen.alarm.AlarmDetailScreen(
                alarmId = alarmId,
                onNavigateUp = { navController.navigateUp() },
                onSwitchToWizard = {
                    navController.navigate(Screen.AlarmWizard.route) {
                        popUpTo(Screen.AlarmDetail.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AlarmWizard.route) {
            com.elroi.lemurloop.ui.screen.alarm.AlarmCreationWizard(
                onFinished = { 
                    navController.popBackStack(Screen.AlarmList.route, false)
                },
                onBack = { navController.popBackStack() },
                onSwitchToSimple = {
                    navController.navigate(Screen.AlarmDetail.createRoute("")) {
                        popUpTo(Screen.AlarmWizard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.SleepTracking.route) {
            com.elroi.lemurloop.ui.screen.sleep.SleepTrackingScreen()
        }

        composable(Screen.Settings.route) {
            com.elroi.lemurloop.ui.screen.settings.SettingsScreen(
                onNavigateUp = { navController.navigateUp() },
                onNavigateToHelp = { navController.navigate(Screen.Help.route) },
                onNavigateToOnboarding = { navController.navigate(Screen.Onboarding.OnboardingReplay.route) },
                onNavigateToAbout = { navController.navigate(Screen.About.route) },
                onNavigateToLogs = { navController.navigate(Screen.DiagnosticLogs.route) },
                onNavigateToTimerSettings = { navController.navigate(Screen.TimerSettings.route) },
                onNavigateToStopwatchSettings = { navController.navigate(Screen.StopwatchSettings.route) },
                onNavigateToQuickAlarmSettings = { navController.navigate(Screen.QuickAlarmSettings.route) },
            )
        }

        composable(Screen.Help.route) {
            com.elroi.lemurloop.ui.screen.settings.HelpScreen(navController = navController)
        }

        composable(Screen.About.route) {
            com.elroi.lemurloop.ui.screen.settings.AboutScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(Screen.DiagnosticLogs.route) {
            com.elroi.lemurloop.ui.screen.settings.DiagnosticLogsScreen(
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}

@Composable
private fun HomeTabRoute(
    route: String,
    onNavigateToSettings: () -> Unit,
    timer: @Composable () -> Unit = {},
    stopwatch: @Composable () -> Unit = {},
    // Last lambda param so a trailing lambda on the Alarms route cannot bind to earlier slots.
    alarmList: @Composable () -> Unit = {},
) {
    val tab = selectedHomeTab(route) ?: return
    when (homeTabBody(tab.destination)) {
        HomeTabBody.AlarmList -> alarmList()
        HomeTabBody.Timer -> timer()
        HomeTabBody.Stopwatch -> stopwatch()
        HomeTabBody.Unavailable -> FeatureUnavailableScreen(
            titleRes = tab.labelRes,
            onNavigateToSettings = onNavigateToSettings,
        )
    }
}


package com.example.opios.presentation.common

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.opios.presentation.marks.MarksScreen
import com.example.opios.presentation.reference.ReferenceScreen
import com.example.opios.presentation.schedule.ScheduleScreen
import com.example.opios.presentation.services.ServicesScreen
import com.example.opios.presentation.settings.SettingsScreen

sealed class Screen(val route: String, val label: String) {
    object Marks : Screen("marks", "Зачётка")
    object Schedule : Screen("schedule", "Расписание")
    object Reference : Screen("reference", "Справочник")
    object Services : Screen("services", "Сервисы")
    object Settings : Screen("settings", "Настройки")
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Marks,
        Screen.Schedule,
        Screen.Reference,
        Screen.Services
        // Screen.Settings — убрали из нижней навигации
    )

    Scaffold(
        bottomBar = {
            AppBottomBar(navController = navController, items = items)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Services.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) {
            navigation(
                route = Screen.Marks.route,
                startDestination = "marks_main"
            ) {
                composable("marks_main") { MarksScreen() }
            }

            navigation(
                route = Screen.Schedule.route,
                startDestination = "schedule_main"
            ) {
                composable("schedule_main") { ScheduleScreen() }
            }

            navigation(
                route = Screen.Reference.route,
                startDestination = "reference_main"
            ) {
                composable("reference_main") { ReferenceScreen() }
            }

            navigation(
                route = Screen.Services.route,
                startDestination = "services_main"
            ) {
                composable("services_main") {
                    ServicesScreen(navController = navController)
                }
            }

            // Настройки — отдельный экран, не в нижней навигации
            navigation(
                route = Screen.Settings.route,
                startDestination = "settings_main"
            ) {
                composable("settings_main") {
                    SettingsScreen(navController = navController)
                }
            }
        }
    }
}
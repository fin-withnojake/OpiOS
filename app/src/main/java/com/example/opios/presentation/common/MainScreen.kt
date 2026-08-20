package com.example.opios.presentation.common

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.opios.presentation.common.utils.*
import com.example.opios.presentation.marks.MarksScreen
import com.example.opios.presentation.reference.ReferenceScreen
import com.example.opios.presentation.schedule.ScheduleScreen
import com.example.opios.presentation.services.ServicesScreen
import com.example.opios.presentation.settings.SettingsScreen
import com.example.opios.presentation.settings.SettingsViewModel

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Marks : Screen("marks", "Зачётка", Icons.Filled.School)
    object Schedule : Screen("schedule", "Расписание", Icons.Filled.Event)
    object Reference : Screen("reference", "Справочник", Icons.Filled.Book)
    object Services : Screen("services", "Сервисы", Icons.Filled.Widgets)
    object Settings : Screen("settings", "Настройки", Icons.Filled.School) // временно
}

@Composable
fun MainScreen(
    settingsViewModel: SettingsViewModel,
    onOpenOnboarding: () -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Marks,
        Screen.Schedule,
        Screen.Reference,
        Screen.Services
    )

    Scaffold(
        bottomBar = {
            AppBottomBar(navController = navController, items = items)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Reference.route,
            modifier = Modifier.padding(innerPadding),
            // Применяем анимации
            enterTransition = { fadeEnterTransition() },
            exitTransition = { fadeExitTransition() },
            popEnterTransition = { fadeEnterTransition() },
            popExitTransition = { fadeExitTransition() }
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

            navigation(
                route = Screen.Settings.route,
                startDestination = "settings_main"
            ) {
                composable("settings_main") {
                    SettingsScreen(
                        navController = navController,
                        viewModel = settingsViewModel,
                        onOpenOnboarding = onOpenOnboarding
                    )
                }
            }
        }
    }
}
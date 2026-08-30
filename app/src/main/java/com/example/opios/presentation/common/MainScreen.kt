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
import com.example.opios.presentation.auth.AuthWebViewScreen
import com.example.opios.presentation.common.utils.*
import com.example.opios.presentation.marks.MarksScreen
import com.example.opios.presentation.marks.MarksViewModel
import com.example.opios.presentation.reference.ReferenceScreen
import com.example.opios.presentation.schedule.ScheduleScreen
import com.example.opios.presentation.services.ServicesScreen
import com.example.opios.presentation.settings.SettingsScreen
import com.example.opios.presentation.settings.SettingsViewModel
import com.example.opios.data.network.AuthManager

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Marks : Screen("marks", "Зачётка", Icons.Filled.School)
    object Schedule : Screen("schedule", "Расписание", Icons.Filled.Event)
    object Reference : Screen("reference", "Справочник", Icons.Filled.Book)
    object Services : Screen("services", "Сервисы", Icons.Filled.Widgets)
    object Settings : Screen("settings", "Настройки", Icons.Filled.School)
    object Auth : Screen("auth", "Вход в ПетрГУ", Icons.Filled.School)
    object MoodleAuth : Screen("moodle_auth", "Вход в Moodle", Icons.Filled.School)
}

@Composable
fun MainScreen(
    settingsViewModel: SettingsViewModel,
    authManager: AuthManager,
    marksViewModel: MarksViewModel,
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
            enterTransition = { fadeEnterTransition() },
            exitTransition = { fadeExitTransition() },
            popEnterTransition = { fadeEnterTransition() },
            popExitTransition = { fadeExitTransition() }
        ) {
            navigation(
                route = Screen.Marks.route,
                startDestination = "marks_main"
            ) {
                composable("marks_main") {
                    MarksScreen(viewModel = marksViewModel)  // <-- передаём
                }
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
                    ServicesScreen(navController = navController, settingsViewModel = settingsViewModel)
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
                        onOpenOnboarding = onOpenOnboarding,
                        onOpenAuth = { navController.navigate(Screen.Auth.route) },
                        onOpenMoodleAuth = { navController.navigate(Screen.MoodleAuth.route) }
                    )
                }
            }

            composable(Screen.Auth.route) {
                AuthWebViewScreen(
                    authManager = authManager,
                    loginUrl = "https://student.petrsu.ru/auth/login",
                    successUrlPattern = "profile/index",
                    host = "student.petrsu.ru",
                    onLoginSuccess = {
                        settingsViewModel.connectVuzAccount()
                        settingsViewModel.refreshGroupFromProfile()
                        settingsViewModel.refreshUserProfile()
                        settingsViewModel.loadSemesters()
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.MoodleAuth.route) {
                AuthWebViewScreen(
                    authManager = authManager,
                    loginUrl = "https://moodle2.petrsu.ru/login/index.php",
                    successUrlPattern = "moodle2.petrsu.ru",
                    host = "moodle2.petrsu.ru",
                    onLoginSuccess = {
                        settingsViewModel.connectMoodleAccount()
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
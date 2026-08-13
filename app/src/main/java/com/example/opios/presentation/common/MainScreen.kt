package com.example.opios.presentation.common

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.opios.presentation.common.AppBottomBar
import com.example.opios.presentation.marks.MarksScreen
import com.example.opios.presentation.reference.ReferenceScreen
import com.example.opios.presentation.schedule.ScheduleScreen
import com.example.opios.presentation.services.ServicesScreen

sealed class Screen(val route: String, val label: String) {
    object Marks : Screen("marks", "Зачётка")
    object Schedule : Screen("schedule", "Расписание")
    object Reference : Screen("reference", "Справочник")
    object Services : Screen("services", "Сервисы")
}

@Composable
fun MainScreen() {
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
            startDestination = Screen.Marks.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Marks.route) { MarksScreen() }
            composable(Screen.Schedule.route) { ScheduleScreen() }
            composable(Screen.Reference.route) { ReferenceScreen() }
            composable(Screen.Services.route) { ServicesScreen() }
        }
    }
}
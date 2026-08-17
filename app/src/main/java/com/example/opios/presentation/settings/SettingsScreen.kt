package com.example.opios.presentation.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.settings.sections.*
import com.example.opios.presentation.settings.widgets.WidgetsContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController
) {
    var isWidgetsScreen by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        if (isWidgetsScreen) {
            isWidgetsScreen = false
        } else {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isWidgetsScreen) "Виджеты" else "Настройки",
                onBack = {
                    if (isWidgetsScreen) {
                        isWidgetsScreen = false
                    } else {
                        navController.popBackStack()
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = AppDimens.paddingLarge)
                .verticalScroll(rememberScrollState())
        ) {
            if (!isWidgetsScreen) {
                MainSettingsContent(
                    onNavigateToWidgets = { isWidgetsScreen = true }
                )
            } else {
                WidgetsContent()
            }
        }
    }
}

@Composable
private fun MainSettingsContent(onNavigateToWidgets: () -> Unit) {
    AccountsSection()
    AppSettingsSection()
    WidgetsSection(onNavigateToWidgets = onNavigateToWidgets)
    SyncSection()
    AboutSection()
}
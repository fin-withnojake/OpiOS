package com.example.opios.presentation.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.settings.sections.*
import com.example.opios.presentation.settings.widgets.WidgetsContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel,
    onOpenOnboarding: () -> Unit,
    onOpenAuth: () -> Unit,
    onOpenMoodleAuth: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isWidgetsScreen = uiState.isWidgetsScreen

    BackHandler(enabled = true) {
        if (isWidgetsScreen) {
            viewModel.toggleWidgetsScreen(false)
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
                        viewModel.toggleWidgetsScreen(false)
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
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigateToWidgets = { viewModel.toggleWidgetsScreen(true) },
                    onOpenOnboarding = onOpenOnboarding,
                    onOpenAuth = onOpenAuth,
                    onOpenMoodleAuth = onOpenMoodleAuth
                )
            } else {
                WidgetsContent(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun MainSettingsContent(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    onNavigateToWidgets: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenAuth: () -> Unit,
    onOpenMoodleAuth: () -> Unit
) {
    AccountsSection(
        vuzConnected = uiState.vuzAccountConnected,
        driveConnected = uiState.driveAccountConnected,
        moodleConnected = uiState.moodleAccountConnected,
        onVuzClick = onOpenAuth,
        onDriveClick = { /* заглушка */ },    // позже можно добавить привязку Drive
        onMoodleClick = onOpenMoodleAuth,
        onUnlinkVuz = viewModel::unlinkVuzAccount,
        onUnlinkDrive = viewModel::unlinkDriveAccount,
        onUnlinkMoodle = viewModel::unlinkMoodleAccount
    )
    Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

    AppSettingsSection(
        uiState = uiState,
        onThemeChange = viewModel::setThemeMode,
        onNotificationsToggle = viewModel::setNotificationsEnabled,
        onRemindTimeChange = viewModel::setRemindTime
    )
    Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

    WidgetsSection(onNavigateToWidgets = onNavigateToWidgets)
    Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

    SyncSection(onOpenOnboarding = onOpenOnboarding)
    Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

    AboutSection()
    Spacer(modifier = Modifier.height(AppDimens.paddingLarge))
}
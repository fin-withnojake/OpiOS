package com.example.opios.presentation.services

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.opios.data.local.AppDatabase
import com.example.opios.data.local.PreferencesManager
import com.example.opios.data.repository.ServicesRepository
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.Screen
import com.example.opios.presentation.services.components.MainServicesView
import com.example.opios.presentation.services.components.TeachersWithTabs
import com.example.opios.presentation.services.sections.*
import com.example.opios.presentation.settings.SettingsViewModel

@Composable
fun ServicesScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel,
    viewModel: ServicesViewModel = viewModel(
        factory = ServicesViewModelFactory(
            repository = ServicesRepository(
                teacherDao = AppDatabase.getInstance(LocalContext.current).teacherDao(),
                groupMateDao = AppDatabase.getInstance(LocalContext.current).groupMateDao(),
                scheduleEntryDao = AppDatabase.getInstance(LocalContext.current).scheduleEntryDao()
            ),
            preferences = PreferencesManager(LocalContext.current)
        )
    )
) {
    val settingsUiState by settingsViewModel.uiState.collectAsState()
    val profile = settingsUiState.userProfile

    BackHandler(enabled = true) {
        viewModel.goBack()
    }
    val currentView by viewModel.currentView.collectAsState()
    val allTeachers by viewModel.allTeachers.collectAsState()
    val myTeachersWithSubjects by viewModel.myTeachersWithSubjects.collectAsState()
    val groupmates by viewModel.groupmates.collectAsState()
    val selectedTeacher by viewModel.selectedTeacher.collectAsState()
    val selectedGroupmate by viewModel.selectedGroupmate.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        when (currentView) {
            ServiceView.Main -> {
                AppTopBar(
                    title = "Сервисы",
                    actions = {
                        IconButton(onClick = {
                            navController.navigate(Screen.Settings.route)
                        }) {
                            Icon(Icons.Default.Settings, contentDescription = "Настройки")
                        }
                    }
                )
                MainServicesView(
                    onTeachersClick = { viewModel.showTeachersList() },
                    onGroupmatesClick = { viewModel.showGroupmatesList() },
                    onAboutMeClick = { viewModel.showProfileDetail() },
                    profile = profile
                )
            }
            ServiceView.TeachersList -> {
                AppTopBar(
                    title = "Преподаватели",
                    onBack = { viewModel.goBack() }
                )
                TeachersWithTabs(
                    allTeachers = allTeachers,
                    myTeachers = myTeachersWithSubjects,
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.refreshData() },
                    onTeacherClick = { teacher -> viewModel.onTeacherClick(teacher) },
                    modifier = Modifier.fillMaxSize()
                )
            }
            ServiceView.TeacherDetail -> {
                AppTopBar(
                    title = "Преподаватель",
                    onBack = { viewModel.goBack() }
                )
                selectedTeacher?.let {
                    TeacherDetailSection(teacher = it)
                }
            }
            ServiceView.GroupmatesList -> {
                AppTopBar(
                    title = "Одногруппники",
                    onBack = { viewModel.goBack() }
                )
                GroupmatesSection(
                    groupmates = groupmates,
                    onGroupmateClick = { mate -> viewModel.onGroupmateClick(mate) },
                    history = searchHistory,
                    onAddToHistory = { query -> viewModel.addSearchQuery(query) }
                )
            }
            ServiceView.GroupmateDetail -> {
                AppTopBar(
                    title = "Студент",
                    onBack = { viewModel.goBack() }
                )
                selectedGroupmate?.let {
                    GroupmateDetailSection(groupmate = it)
                }
            }
            ServiceView.ProfileDetail -> {
                AppTopBar(
                    title = "О себе",
                    onBack = { viewModel.goBack() }
                )
                AboutMeSection(
                    profile = profile,
                    isCompact = false,
                    onClick = null
                )
            }
        }
    }
}
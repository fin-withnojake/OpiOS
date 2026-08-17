package com.example.opios.presentation.services

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.Screen
import com.example.opios.presentation.services.components.MainServicesView
import com.example.opios.presentation.services.sections.GroupmateDetailSection
import com.example.opios.presentation.services.sections.GroupmatesSection
import com.example.opios.presentation.services.sections.TeacherDetailSection
import com.example.opios.presentation.services.sections.TeachersSection

@Composable
fun ServicesScreen(
    navController: NavController,
    viewModel: ServicesViewModel = viewModel()
) {
    val currentView by viewModel.currentView.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val groupmates by viewModel.groupmates.collectAsState()
    val selectedTeacher by viewModel.selectedTeacher.collectAsState()
    val selectedGroupmate by viewModel.selectedGroupmate.collectAsState()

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
            }
            ServiceView.TeachersList -> {
                AppTopBar(
                    title = "Преподаватели",
                    onBack = { viewModel.goBack() }
                )
            }
            ServiceView.TeacherDetail -> {
                AppTopBar(
                    title = "Преподаватель",
                    onBack = { viewModel.goBack() }
                )
            }
            ServiceView.GroupmatesList -> {
                AppTopBar(
                    title = "Одногруппники",
                    onBack = { viewModel.goBack() }
                )
            }
            ServiceView.GroupmateDetail -> {
                AppTopBar(
                    title = "Студент",
                    onBack = { viewModel.goBack() }
                )
            }
        }

        when (currentView) {
            ServiceView.Main -> {
                MainServicesView(
                    onTeachersClick = { viewModel.showTeachersList() },
                    onGroupmatesClick = { viewModel.showGroupmatesList() }
                )
            }
            ServiceView.TeachersList -> {
                TeachersSection(
                    teachers = teachers,
                    onTeacherClick = { teacher -> viewModel.onTeacherClick(teacher) }
                )
            }
            ServiceView.TeacherDetail -> {
                selectedTeacher?.let {
                    TeacherDetailSection(teacher = it)
                }
            }
            ServiceView.GroupmatesList -> {
                GroupmatesSection(
                    groupmates = groupmates,
                    onGroupmateClick = { mate -> viewModel.onGroupmateClick(mate) }
                )
            }
            ServiceView.GroupmateDetail -> {
                selectedGroupmate?.let {
                    GroupmateDetailSection(groupmate = it)
                }
            }
        }
    }
}
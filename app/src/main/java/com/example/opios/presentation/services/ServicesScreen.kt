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
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.Screen
import com.example.opios.presentation.services.components.MainServicesView
import com.example.opios.presentation.services.sections.GroupmateDetailSection
import com.example.opios.presentation.services.sections.GroupmatesSection
import com.example.opios.presentation.services.sections.TeacherDetailSection
import com.example.opios.presentation.services.sections.TeachersSection
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ServicesScreen(
    navController: NavController,
    viewModel: ServicesViewModel = viewModel()
) {
    BackHandler(enabled = true) {
        viewModel.goBack()
    }
    val currentView by viewModel.currentView.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val groupmates by viewModel.groupmates.collectAsState()
    val selectedTeacher by viewModel.selectedTeacher.collectAsState()
    val selectedGroupmate by viewModel.selectedGroupmate.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val coroutineScope = rememberCoroutineScope()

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
                    onGroupmatesClick = { viewModel.showGroupmatesList() }
                )
            }
            ServiceView.TeachersList -> {
                AppTopBar(
                    title = "Преподаватели",
                    onBack = { viewModel.goBack() }
                )
                // Pull-to-refresh через AndroidView
                AndroidView(
                    factory = { context ->
                        SwipeRefreshLayout(context).apply {
                            setOnRefreshListener {
                                coroutineScope.launch {
                                    viewModel.refreshData()
                                }
                            }
                            // Добавляем ComposeView с содержимым
                            val composeView = ComposeView(context).apply {
                                setContent {
                                    TeachersSection(
                                        teachers = teachers,
                                        onTeacherClick = { teacher -> viewModel.onTeacherClick(teacher) },
                                        history = searchHistory,
                                        onAddToHistory = { query -> viewModel.addSearchQuery(query) }
                                    )
                                }
                            }
                            addView(composeView)
                        }
                    },
                    update = { view ->
                        view.isRefreshing = isRefreshing
                    },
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
                AndroidView(
                    factory = { context ->
                        SwipeRefreshLayout(context).apply {
                            setOnRefreshListener {
                                coroutineScope.launch {
                                    viewModel.refreshData()
                                }
                            }
                            val composeView = ComposeView(context).apply {
                                setContent {
                                    GroupmatesSection(
                                        groupmates = groupmates,
                                        onGroupmateClick = { mate -> viewModel.onGroupmateClick(mate) },
                                        history = searchHistory,
                                        onAddToHistory = { query -> viewModel.addSearchQuery(query) }
                                    )
                                }
                            }
                            addView(composeView)
                        }
                    },
                    update = { view ->
                        view.isRefreshing = isRefreshing
                    },
                    modifier = Modifier.fillMaxSize()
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
        }
    }
}
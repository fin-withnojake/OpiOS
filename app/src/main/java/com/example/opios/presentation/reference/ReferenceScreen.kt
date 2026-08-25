package com.example.opios.presentation.reference

import android.app.Application
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.opios.data.local.AppDatabase
import com.example.opios.data.network.AuthManager
import com.example.opios.data.repository.ReferenceRepository
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.reference.common.FilterDialog
import com.example.opios.presentation.reference.common.FilterSubjectDialog
import com.example.opios.presentation.reference.common.MainSectionsList
import com.example.opios.presentation.reference.forms.CourseForm
import com.example.opios.presentation.reference.sections.CoursesSection
import com.example.opios.presentation.reference.forms.LinkForm
import com.example.opios.presentation.reference.sections.LinksSection
import com.example.opios.presentation.reference.forms.WorkForm
import com.example.opios.presentation.reference.sections.WorksSection
import com.example.opios.presentation.reference.sections.ArchiveSection
import com.example.opios.presentation.reference.common.SyncErrorSnackbar

@Composable
fun ReferenceScreen() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val db = AppDatabase.getInstance(application)
    val repository = ReferenceRepository(
        workDao = db.workDao(),
        linkDao = db.linkDao(),
        courseDao = db.courseDao()
    )
    val authManager = AuthManager(application)
    val viewModel = remember {
        ReferenceViewModel(application, repository, authManager)
    }
    val uiState by viewModel.uiState.collectAsState()

    BackHandler(enabled = true) {
        viewModel.handleBackPress()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.currentSection == null -> {
                AppTopBar(title = "Справочник", actions = {})
            }
            uiState.currentSection == "works" && (uiState.currentWorkId != null || uiState.isAddingWork) -> {
                val title = if (uiState.isAddingWork) "Добавление работы" else "Редактирование работы"
                AppTopBar(
                    title = title,
                    onBack = viewModel::cancelWorkForm
                )
            }
            uiState.currentSection == "works" -> {
                AppTopBar(
                    title = "Мои работы",
                    onBack = viewModel::navigateBack,
                    actions = {
                        Row {
                            IconButton(onClick = viewModel::openFilter) {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = "Фильтр",
                                    tint = if (uiState.filterWorkType != null || uiState.filterSubject != null) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                            IconButton(onClick = viewModel::startAddingWork) {
                                Icon(Icons.Default.Add, contentDescription = "Добавить работу")
                            }
                        }
                    }
                )
            }
            uiState.currentSection == "links" && (uiState.currentLinkId != null || uiState.isAddingLink) -> {
                val title = if (uiState.isAddingLink) "Добавление ссылки" else "Редактирование ссылки"
                AppTopBar(
                    title = title,
                    onBack = viewModel::cancelLinkForm
                )
            }
            uiState.currentSection == "links" -> {
                AppTopBar(
                    title = "Полезные ссылки",
                    onBack = viewModel::navigateBack,
                    actions = {
                        Row {
                            IconButton(onClick = viewModel::openFilter) {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = "Фильтр",
                                    tint = if (uiState.filterLinkSubject != null) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                            IconButton(onClick = viewModel::startAddingLink) {
                                Icon(Icons.Default.Add, contentDescription = "Добавить ссылку")
                            }
                        }
                    }
                )
            }
            uiState.currentSection == "courses" && (uiState.currentCourseId != null || uiState.isAddingCourse) -> {
                val title = if (uiState.isAddingCourse) "Добавление курса" else "Редактирование курса"
                AppTopBar(
                    title = title,
                    onBack = viewModel::cancelCourseForm
                )
            }
            uiState.currentSection == "courses" -> {
                AppTopBar(
                    title = "Курсы / СДО",
                    onBack = viewModel::navigateBack,
                    actions = {
                        Row {
                            IconButton(
                                onClick = { viewModel.syncMoodleCourses() },
                                enabled = !uiState.isSyncingMoodle
                            ) {
                                if (uiState.isSyncingMoodle) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Sync,
                                        contentDescription = "Синхронизировать с Moodle"
                                    )
                                }
                            }
                            IconButton(onClick = viewModel::openCourseFilter) {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = "Фильтр",
                                    tint = if (uiState.filterCourseSubject != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = viewModel::startAddingCourse) {
                                Icon(Icons.Default.Add, contentDescription = "Добавить курс")
                            }
                        }
                    }
                )
            }
            uiState.currentSection == "archive" -> {
                AppTopBar(
                    title = "Архив",
                    onBack = viewModel::navigateBack,
                    actions = {
                        IconButton(onClick = viewModel::openArchiveFilter) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = "Фильтр",
                                tint = if (uiState.archiveFilterType != null || uiState.archiveFilterSubject != null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                )
            }
            else -> {
                AppTopBar(
                    title = when (uiState.currentSection) {
                        else -> "Раздел"
                    },
                    onBack = viewModel::navigateBack
                )
            }
        }

        when {
            uiState.currentSection == null -> {
                MainSectionsList(sections) { sectionId ->
                    viewModel.navigateToSection(sectionId)
                }
            }
            uiState.currentSection == "works" && (uiState.currentWorkId != null || uiState.isAddingWork) -> {
                val workToEdit = uiState.currentWorkId?.let { id -> uiState.works.find { it.id == id } }
                WorkForm(
                    initialWork = workToEdit,
                    onSave = viewModel::saveWork,
                    onCancel = viewModel::cancelWorkForm,
                    subjects = viewModel.getSubjectsFromWorks()
                )
            }
            uiState.currentSection == "works" -> {
                WorksSection(
                    works = uiState.works,
                    filterWorkType = uiState.filterWorkType,
                    filterSubject = uiState.filterSubject,
                    onToggleStatus = viewModel::toggleWorkStatus,
                    onEdit = viewModel::editWork,
                    onDeleteRequest = viewModel::requestDeleteWork,
                    visibilityStates = uiState.workVisibilityStates
                )
            }
            uiState.currentSection == "links" && (uiState.currentLinkId != null || uiState.isAddingLink) -> {
                val linkToEdit = uiState.currentLinkId?.let { id -> uiState.links.find { it.id == id } }
                LinkForm(
                    initialLink = linkToEdit,
                    onSave = viewModel::saveLink,
                    onCancel = viewModel::cancelLinkForm,
                    subjects = viewModel.getSubjectsFromLinks()
                )
            }
            uiState.currentSection == "links" -> {
                LinksSection(
                    links = uiState.links,
                    filterSubject = uiState.filterLinkSubject,
                    selectedTab = uiState.selectedLinksTab,
                    onTabSelected = viewModel::selectLinksTab,
                    onEdit = viewModel::editLink,
                    onDeleteRequest = viewModel::requestDeleteLink,
                    visibilityStates = uiState.linkVisibilityStates,
                    onLinkClick = { url ->
                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                    }
                )
            }
            uiState.currentSection == "courses" && (uiState.currentCourseId != null || uiState.isAddingCourse) -> {
                val courseToEdit = uiState.currentCourseId?.let { id -> uiState.courses.find { it.id == id } }
                CourseForm(
                    initialCourse = courseToEdit,
                    onSave = viewModel::saveCourse,
                    onCancel = viewModel::cancelCourseForm,
                    subjects = viewModel.getSubjectsFromCourses()
                )
            }
            uiState.currentSection == "courses" -> {
                if (uiState.moodleSyncError != null) {
                    SyncErrorSnackbar(
                        message = uiState.moodleSyncError!!,
                        onDismiss = { /* можно очистить ошибку, но пока просто показываем */ }
                    )
                }
                CoursesSection(
                    courses = uiState.courses,
                    filterSubject = uiState.filterCourseSubject,
                    onEdit = viewModel::editCourse,
                    onDeleteRequest = viewModel::requestDeleteCourse,
                    visibilityStates = uiState.courseVisibilityStates,
                    isSyncing = uiState.isSyncingMoodle
                )
            }
            uiState.currentSection == "archive" -> {
                ArchiveSection(
                    archivedWorks = uiState.works.filter { it.isArchived },
                    filterType = uiState.archiveFilterType,
                    filterSubject = uiState.archiveFilterSubject,
                    onOpenLink = { url ->
                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                    }
                )
            }
            else -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Раздел в разработке",
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (uiState.showFilterDialog) {
            val isWorks = uiState.currentSection == "works"
            val subjects = if (isWorks) {
                viewModel.getSubjectsFromWorks()
            } else {
                viewModel.getSubjectsFromLinks()
            }
            val workTypes = viewModel.getWorkTypes()

            FilterDialog(
                showWorkType = isWorks,
                showSubject = isWorks,
                showLinkSubject = !isWorks,
                currentWorkType = uiState.tempFilterWorkType,
                currentSubject = uiState.tempFilterSubject,
                currentLinkSubject = uiState.tempFilterLinkSubject,
                onWorkTypeChange = viewModel::setTempFilterWorkType,
                onSubjectChange = viewModel::setTempFilterSubject,
                onLinkSubjectChange = viewModel::setTempFilterLinkSubject,
                onApply = {
                    viewModel.applyFilter(
                        uiState.tempFilterWorkType,
                        uiState.tempFilterSubject,
                        uiState.tempFilterLinkSubject
                    )
                },
                onDismiss = viewModel::dismissFilter,
                workTypes = workTypes,
                subjects = subjects
            )
        }

        if (uiState.showCourseFilterDialog) {
            FilterSubjectDialog(
                currentSubject = uiState.tempFilterCourseSubject,
                onSubjectChange = viewModel::setTempFilterCourseSubject,
                onApply = { viewModel.applyCourseFilter(uiState.tempFilterCourseSubject) },
                onDismiss = viewModel::dismissCourseFilter,
                subjects = viewModel.getSubjectsFromCourses()
            )
        }

        if (uiState.showArchiveFilterDialog) {
            val subjects = viewModel.getSubjectsFromWorks()
            val workTypes = viewModel.getWorkTypes()
            FilterDialog(
                showWorkType = true,
                showSubject = true,
                showLinkSubject = false,
                currentWorkType = uiState.tempArchiveFilterType,
                currentSubject = uiState.tempArchiveFilterSubject,
                currentLinkSubject = null,
                onWorkTypeChange = viewModel::setTempArchiveFilterType,
                onSubjectChange = viewModel::setTempArchiveFilterSubject,
                onLinkSubjectChange = {},
                onApply = {
                    viewModel.applyArchiveFilter(
                        uiState.tempArchiveFilterType,
                        uiState.tempArchiveFilterSubject
                    )
                },
                onDismiss = viewModel::dismissArchiveFilter,
                workTypes = workTypes,
                subjects = subjects
            )
        }

        if (uiState.showDeleteDialog) {
            AlertDialog(
                onDismissRequest = viewModel::cancelDelete,
                title = { Text("Удаление") },
                text = { Text("Вы уверены, что хотите удалить этот элемент?") },
                confirmButton = {
                    TextButton(onClick = viewModel::confirmDelete) {
                        Text("Удалить", color = Color(0xFFE53935))
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::cancelDelete) {
                        Text("Отмена")
                    }
                }
            )
        }
    }
}

private val sections = listOf(
    ReferenceSection("works", "Мои работы", Icons.Default.Folder, "Файлы и ссылки на работы"),
    ReferenceSection("links", "Полезные ссылки", Icons.Default.Link, "Внешние ресурсы"),
    ReferenceSection("courses", "Курсы / СДО", Icons.Default.School, "Курсы с прогрессом"),
    ReferenceSection("archive", "Архив", Icons.Default.Archive, "Завершённые работы")
)
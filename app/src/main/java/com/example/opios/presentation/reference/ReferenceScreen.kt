package com.example.opios.presentation.reference

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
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

@Composable
fun ReferenceScreen(
    viewModel: ReferenceViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        viewModel.handleBackPress()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // ---- Верхняя панель (упрощённая) ----
        val topBarTitle = when {
            uiState.isAddingWork || uiState.currentWorkId != null ->
                if (uiState.isAddingWork) "Добавление работы" else "Редактирование работы"
            uiState.isAddingLink || uiState.currentLinkId != null ->
                if (uiState.isAddingLink) "Добавление ссылки" else "Редактирование ссылки"
            uiState.isAddingCourse || uiState.currentCourseId != null ->
                if (uiState.isAddingCourse) "Добавление курса" else "Редактирование курса"
            uiState.currentSection == "works" -> "Мои работы"
            uiState.currentSection == "links" -> "Полезные ссылки"
            uiState.currentSection == "courses" -> "Курсы / СДО"
            uiState.currentSection == "archive" -> "Архив"
            else -> "Справочник"
        }

        val onBack = when {
            uiState.isAddingWork || uiState.currentWorkId != null -> viewModel::cancelWorkForm
            uiState.isAddingLink || uiState.currentLinkId != null -> viewModel::cancelLinkForm
            uiState.isAddingCourse || uiState.currentCourseId != null -> viewModel::cancelCourseForm
            uiState.currentSection != null -> viewModel::navigateBack
            else -> null
        }

        AppTopBar(
            title = topBarTitle,
            onBack = onBack,
            actions = {
                when (uiState.currentSection) {
                    "works" -> {
                        if (!uiState.isAddingWork && uiState.currentWorkId == null) {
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
                    }
                    "links" -> {
                        if (!uiState.isAddingLink && uiState.currentLinkId == null) {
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
                    }
                    "courses" -> {
                        if (!uiState.isAddingCourse && uiState.currentCourseId == null) {
                            Row {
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
                    }
                    "archive" -> {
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
                    else -> {}
                }
            }
        )

        // ---- Единый анимируемый контент ----
        AnimatedContent(
            targetState = getFullKey(uiState),
            transitionSpec = {
                val initialLevel = getLevel(initialState)
                val targetLevel = getLevel(targetState)
                val isForward = targetLevel > initialLevel

                val enterOffset = if (isForward) { fullWidth: Int -> fullWidth } else { fullWidth: Int -> -fullWidth }
                val exitOffset = if (isForward) { fullWidth: Int -> -fullWidth } else { fullWidth: Int -> fullWidth }

                slideInHorizontally(
                    initialOffsetX = enterOffset,
                    animationSpec = tween(350)
                ) + fadeIn(animationSpec = tween(350)) togetherWith
                        slideOutHorizontally(
                            targetOffsetX = exitOffset,
                            animationSpec = tween(350)
                        ) + fadeOut(animationSpec = tween(350))
            },
            modifier = Modifier.fillMaxSize()
        ) { key ->
            when {
                // Форма работы
                key == "work_form" -> {
                    val workToEdit = uiState.currentWorkId?.let { id -> uiState.works.find { it.id == id } }
                    WorkForm(
                        initialWork = workToEdit,
                        onSave = viewModel::saveWork,
                        onCancel = viewModel::cancelWorkForm
                    )
                }
                // Форма ссылки
                key == "link_form" -> {
                    val linkToEdit = uiState.currentLinkId?.let { id -> uiState.links.find { it.id == id } }
                    LinkForm(
                        initialLink = linkToEdit,
                        onSave = viewModel::saveLink,
                        onCancel = viewModel::cancelLinkForm
                    )
                }
                // Форма курса
                key == "course_form" -> {
                    val courseToEdit = uiState.currentCourseId?.let { id -> uiState.courses.find { it.id == id } }
                    CourseForm(
                        initialCourse = courseToEdit,
                        onSave = viewModel::saveCourse,
                        onCancel = viewModel::cancelCourseForm
                    )
                }
                // Раздел "Мои работы"
                key == "works" -> WorksSection(
                    works = uiState.works,
                    filterWorkType = uiState.filterWorkType,
                    filterSubject = uiState.filterSubject,
                    onToggleStatus = viewModel::toggleWorkStatus,
                    onEdit = viewModel::editWork,
                    onDeleteRequest = viewModel::requestDeleteWork,
                    visibilityStates = uiState.workVisibilityStates
                )
                // Раздел "Полезные ссылки"
                key == "links" -> LinksSection(
                    links = uiState.links,
                    filterSubject = uiState.filterLinkSubject,
                    onEdit = viewModel::editLink,
                    onDeleteRequest = viewModel::requestDeleteLink,
                    visibilityStates = uiState.linkVisibilityStates
                )
                // Раздел "Курсы / СДО"
                key == "courses" -> CoursesSection(
                    courses = uiState.courses,
                    filterSubject = uiState.filterCourseSubject,
                    onEdit = viewModel::editCourse,
                    onDeleteRequest = viewModel::requestDeleteCourse,
                    visibilityStates = uiState.courseVisibilityStates
                )
                // Раздел "Архив"
                key == "archive" -> ArchiveSection(
                    archivedWorks = uiState.works.filter { it.isArchived },
                    filterType = uiState.archiveFilterType,
                    filterSubject = uiState.archiveFilterSubject,
                    onOpenLink = { url ->
                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                    }
                )
                // Главный экран
                else -> MainSectionsList(sections) { sectionId ->
                    viewModel.navigateToSection(sectionId)
                }
            }
        }
    }

    // ---- Диалоги (вне Column) ----
    if (uiState.showFilterDialog) {
        val isWorks = uiState.currentSection == "works"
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
            onDismiss = viewModel::dismissFilter
        )
    }

    if (uiState.showCourseFilterDialog) {
        FilterSubjectDialog(
            currentSubject = uiState.tempFilterCourseSubject,
            onSubjectChange = viewModel::setTempFilterCourseSubject,
            onApply = { viewModel.applyCourseFilter(uiState.tempFilterCourseSubject) },
            onDismiss = viewModel::dismissCourseFilter
        )
    }

    if (uiState.showArchiveFilterDialog) {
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
            onDismiss = viewModel::dismissArchiveFilter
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

// ---- Вспомогательные функции для единого ключа ----
private fun getFullKey(state: ReferenceViewModel.UiState): String {
    return when {
        state.isAddingWork || state.currentWorkId != null -> "work_form"
        state.isAddingLink || state.currentLinkId != null -> "link_form"
        state.isAddingCourse || state.currentCourseId != null -> "course_form"
        state.currentSection != null -> state.currentSection
        else -> "main"
    }
}

private fun getLevel(key: String): Int {
    return when (key) {
        "main" -> 0
        "works", "links", "courses", "archive" -> 1
        "work_form", "link_form", "course_form" -> 2
        else -> 0
    }
}

private val sections = listOf(
    ReferenceSection("works", "Мои работы", Icons.Default.Folder, "Файлы и ссылки на работы"),
    ReferenceSection("links", "Полезные ссылки", Icons.Default.Link, "Внешние ресурсы"),
    ReferenceSection("courses", "Курсы / СДО", Icons.Default.School, "Курсы с прогрессом"),
    ReferenceSection("archive", "Архив", Icons.Default.Archive, "Завершённые работы")
)
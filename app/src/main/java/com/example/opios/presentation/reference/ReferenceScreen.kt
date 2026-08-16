package com.example.opios.presentation.reference

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.reference.common.FilterSubjectDialog
import com.example.opios.presentation.reference.common.MainSectionsList
import com.example.opios.presentation.reference.sections.LinkForm
import com.example.opios.presentation.reference.sections.LinksSection
import com.example.opios.presentation.reference.sections.WorkForm
import com.example.opios.presentation.reference.sections.WorksSection
import com.example.opios.presentation.reference.sections.CourseForm
import com.example.opios.presentation.reference.sections.CoursesSection


@Composable
fun ReferenceScreen() {
    var currentSection by remember { mutableStateOf<String?>(null) }

    // Состояния для "Моих работ"
    var currentWorkId by remember { mutableStateOf<String?>(null) }
    var isAddingWork by remember { mutableStateOf(false) }
    var works by remember { mutableStateOf(ReferenceMockData.getWorks()) }

    // Фильтры для работ
    var filterWorkType by remember { mutableStateOf<String?>(null) }
    var filterSubject by remember { mutableStateOf<String?>(null) }

    // Состояния для "Полезных ссылок"
    var currentLinkId by remember { mutableStateOf<String?>(null) }
    var isAddingLink by remember { mutableStateOf(false) }
    var links by remember { mutableStateOf(ReferenceMockData.getLinks()) }

    // Фильтр для ссылок (только предмет)
    var filterLinkSubject by remember { mutableStateOf<String?>(null) }

    // Состояния для "Курсов/СДО"
    var currentCourseId by remember { mutableStateOf<String?>(null) }
    var isAddingCourse by remember { mutableStateOf(false) }
    var courses by remember { mutableStateOf(ReferenceMockData.getCourses()) }
    var filterCourseSubject by remember { mutableStateOf<String?>(null) }
    var showCourseFilterDialog by remember { mutableStateOf(false) }
    var tempFilterCourseSubject by remember { mutableStateOf<String?>(null)}

    // Диалог фильтра
    var showFilterDialog by remember { mutableStateOf(false) }
    var tempFilterWorkType by remember { mutableStateOf<String?>(null) }
    var tempFilterSubject by remember { mutableStateOf<String?>(null) }
    var tempFilterLinkSubject by remember { mutableStateOf<String?>(null) }

    // Диалог удаления
    var showDeleteDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<Pair<String, String>?>(null) }

    val sections = listOf(
        ReferenceSection("works", "Мои работы", Icons.Default.Folder, "Файлы и ссылки на работы"),
        ReferenceSection("links", "Полезные ссылки", Icons.Default.Link, "Внешние ресурсы"),
        ReferenceSection("courses", "Курсы / СДО", Icons.Default.School, "Курсы с прогрессом"),
        ReferenceSection("archive", "Архив", Icons.Default.Archive, "Завершённые работы")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // ---- Верхняя панель ----
        when {
            currentSection == null -> {
                AppTopBar(title = "Справочник", actions = {})
            }
            currentSection == "works" && (currentWorkId != null || isAddingWork) -> {
                val title = if (isAddingWork) "Добавление работы" else "Редактирование работы"
                AppTopBar(
                    title = title,
                    onBack = {
                        currentWorkId = null
                        isAddingWork = false
                    }
                )
            }
            currentSection == "works" -> {
                AppTopBar(
                    title = "Мои работы",
                    onBack = { currentSection = null },
                    actions = {
                        Row {
                            IconButton(onClick = {
                                tempFilterWorkType = filterWorkType
                                tempFilterSubject = filterSubject
                                tempFilterLinkSubject = null // сброс для ссылок
                                showFilterDialog = true
                            }) {
                                Icon(
                                    imageVector = if (filterWorkType != null || filterSubject != null) {
                                        Icons.Default.FilterList
                                    } else {
                                        Icons.Default.FilterList
                                    },
                                    contentDescription = "Фильтр",
                                    tint = if (filterWorkType != null || filterSubject != null) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                            IconButton(onClick = { isAddingWork = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Добавить работу")
                            }
                        }
                    }
                )
            }
            currentSection == "links" && (currentLinkId != null || isAddingLink) -> {
                val title = if (isAddingLink) "Добавление ссылки" else "Редактирование ссылки"
                AppTopBar(
                    title = title,
                    onBack = {
                        currentLinkId = null
                        isAddingLink = false
                    }
                )
            }
            currentSection == "links" -> {
                AppTopBar(
                    title = "Полезные ссылки",
                    onBack = { currentSection = null },
                    actions = {
                        Row {
                            IconButton(onClick = {
                                tempFilterLinkSubject = filterLinkSubject
                                tempFilterWorkType = null // сброс для работ
                                tempFilterSubject = null
                                showFilterDialog = true
                            }) {
                                Icon(
                                    imageVector = if (filterLinkSubject != null) {
                                        Icons.Default.FilterList
                                    } else {
                                        Icons.Default.FilterList
                                    },
                                    contentDescription = "Фильтр",
                                    tint = if (filterLinkSubject != null) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                            IconButton(onClick = { isAddingLink = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Добавить ссылку")
                            }
                        }
                    }
                )
            }
            currentSection == "courses" && (currentCourseId != null || isAddingCourse) -> {
                val title = if (isAddingCourse) "Добавление курса" else "Редактирование курса"
                AppTopBar(
                    title = title,
                    onBack = {
                        currentCourseId = null
                        isAddingCourse = false
                    }
                )
            }
            // ---- Курсы: список ----
            currentSection == "courses" -> {
                AppTopBar(
                    title = "Курсы / СДО",
                    onBack = { currentSection = null },
                    actions = {
                        Row {
                            IconButton(onClick = {
                                tempFilterCourseSubject = filterCourseSubject
                                showCourseFilterDialog = true
                            }) {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = "Фильтр",
                                    tint = if (filterCourseSubject != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = { isAddingCourse = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Добавить курс")
                            }
                        }
                    }
                )
            }
            else -> {
                AppTopBar(
                    title = when (currentSection) {
                        "courses" -> "Курсы / СДО"
                        "archive" -> "Архив"
                        else -> "Раздел"
                    },
                    onBack = { currentSection = null }
                )
            }
        }

        // ---- Контент ----
        when {
            currentSection == null -> {
                MainSectionsList(sections) { sectionId ->
                    currentSection = sectionId
                }
            }
            currentSection == "works" && (currentWorkId != null || isAddingWork) -> {
                val workToEdit = currentWorkId?.let { id -> works.find { it.id == id } }
                WorkForm(
                    initialWork = workToEdit,
                    onSave = { updatedWork ->
                        works = if (isAddingWork) {
                            works + updatedWork
                        } else {
                            works.map { if (it.id == updatedWork.id) updatedWork else it }
                        }
                        currentWorkId = null
                        isAddingWork = false
                    },
                    onCancel = {
                        currentWorkId = null
                        isAddingWork = false
                    }
                )
            }
            currentSection == "works" -> {
                WorksSection(
                    works = works,
                    filterWorkType = filterWorkType,
                    filterSubject = filterSubject,
                    onToggleStatus = { workId ->
                        works = works.map {
                            if (it.id == workId) it.copy(status = !it.status) else it
                        }
                    },
                    onEdit = { workId ->
                        currentWorkId = workId
                    },
                    onDeleteRequest = { workId ->
                        itemToDelete = "works" to workId
                        showDeleteDialog = true
                    }
                )
            }
            currentSection == "links" && (currentLinkId != null || isAddingLink) -> {
                val linkToEdit = currentLinkId?.let { id -> links.find { it.id == id } }
                LinkForm(
                    initialLink = linkToEdit,
                    onSave = { updatedLink ->
                        links = if (isAddingLink) {
                            links + updatedLink
                        } else {
                            links.map { if (it.id == updatedLink.id) updatedLink else it }
                        }
                        currentLinkId = null
                        isAddingLink = false
                    },
                    onCancel = {
                        currentLinkId = null
                        isAddingLink = false
                    }
                )
            }
            currentSection == "links" -> {
                LinksSection(
                    links = links,
                    filterSubject = filterLinkSubject,
                    onEdit = { linkId ->
                        currentLinkId = linkId
                    },
                    onDeleteRequest = { linkId ->
                        itemToDelete = "links" to linkId
                        showDeleteDialog = true
                    }
                )
            }
            currentSection == "courses" && (currentCourseId != null || isAddingCourse) -> {
                val courseToEdit = currentCourseId?.let { id -> courses.find { it.id == id } }
                CourseForm(
                    initialCourse = courseToEdit,
                    onSave = { updatedCourse ->
                        courses = if (isAddingCourse) {
                            courses + updatedCourse
                        } else {
                            courses.map { if (it.id == updatedCourse.id) updatedCourse else it }
                        }
                        currentCourseId = null
                        isAddingCourse = false
                    },
                    onCancel = {
                        currentCourseId = null
                        isAddingCourse = false
                    }
                )
            }
            // ---- Список курсов ----
            currentSection == "courses" -> {
                CoursesSection(
                    courses = courses,
                    filterSubject = filterCourseSubject,
                    onEdit = { courseId ->
                        currentCourseId = courseId
                    },
                    onDeleteRequest = { courseId ->
                        itemToDelete = "courses" to courseId
                        showDeleteDialog = true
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

        // ---- Диалог фильтрации ----
        if (showFilterDialog) {
            // Определяем, какой раздел активен, чтобы показать нужные поля
            val isWorks = currentSection == "works"
            FilterDialog(
                showWorkType = isWorks,
                showSubject = isWorks,
                showLinkSubject = !isWorks,
                currentWorkType = if (isWorks) tempFilterWorkType else null,
                currentSubject = if (isWorks) tempFilterSubject else null,
                currentLinkSubject = if (!isWorks) tempFilterLinkSubject else null,
                onWorkTypeChange = { tempFilterWorkType = it },
                onSubjectChange = { tempFilterSubject = it },
                onLinkSubjectChange = { tempFilterLinkSubject = it },
                onApply = {
                    if (isWorks) {
                        filterWorkType = tempFilterWorkType
                        filterSubject = tempFilterSubject
                    } else {
                        filterLinkSubject = tempFilterLinkSubject
                    }
                    showFilterDialog = false
                },
                onReset = {
                    if (isWorks) {
                        tempFilterWorkType = null
                        tempFilterSubject = null
                        filterWorkType = null
                        filterSubject = null
                    } else {
                        tempFilterLinkSubject = null
                        filterLinkSubject = null
                    }
                    showFilterDialog = false
                },
                onDismiss = {
                    showFilterDialog = false
                }
            )
        }

        // ---- Диалог удаления ----
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                    itemToDelete = null
                },
                title = { Text("Удаление") },
                text = { Text("Вы уверены, что хотите удалить этот элемент?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            itemToDelete?.let { (type, id) ->
                                when (type) {
                                    "works" -> works = works.filter { it.id != id }
                                    "links" -> links = links.filter { it.id != id }
                                    "courses" -> courses = courses.filter { it.id != id }
                                }
                            }
                            showDeleteDialog = false
                            itemToDelete = null
                        }
                    ) {
                        Text("Удалить", color = Color(0xFFE53935))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            itemToDelete = null
                        }
                    ) {
                        Text("Отмена")
                    }
                }
            )
        }
        if (showCourseFilterDialog) {
            FilterSubjectDialog(
                currentSubject = tempFilterCourseSubject,
                onSubjectChange = { tempFilterCourseSubject = it },
                onApply = {
                    filterCourseSubject = tempFilterCourseSubject
                    showCourseFilterDialog = false
                },
                onReset = {
                    tempFilterCourseSubject = null
                    filterCourseSubject = null
                    showCourseFilterDialog = false
                },
                onDismiss = {
                    showCourseFilterDialog = false
                }
            )
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDialog(
    showWorkType: Boolean,
    showSubject: Boolean,
    showLinkSubject: Boolean,
    currentWorkType: String?,
    currentSubject: String?,
    currentLinkSubject: String?,
    onWorkTypeChange: (String?) -> Unit,
    onSubjectChange: (String?) -> Unit,
    onLinkSubjectChange: (String?) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var workTypeExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }
    var linkSubjectExpanded by remember { mutableStateOf(false) }

    val workTypes = listOf(null) + ReferenceMockData.getWorkTypes()
    val subjects = listOf(null) + ReferenceMockData.getSubjects()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .width(350.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Фильтр",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (showWorkType) {
                    // Тип работы
                    ExposedDropdownMenuBox(
                        expanded = workTypeExpanded,
                        onExpandedChange = { workTypeExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = currentWorkType ?: "Все типы",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Тип работы") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = workTypeExpanded) }
                        )
                        ExposedDropdownMenu(
                            expanded = workTypeExpanded,
                            onDismissRequest = { workTypeExpanded = false }
                        ) {
                            workTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type ?: "Все типы") },
                                    onClick = {
                                        onWorkTypeChange(type)
                                        workTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (showSubject) {
                    // Предмет для работ
                    ExposedDropdownMenuBox(
                        expanded = subjectExpanded,
                        onExpandedChange = { subjectExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = currentSubject ?: "Все предметы",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Предмет") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) }
                        )
                        ExposedDropdownMenu(
                            expanded = subjectExpanded,
                            onDismissRequest = { subjectExpanded = false }
                        ) {
                            subjects.forEach { subject ->
                                DropdownMenuItem(
                                    text = { Text(subject ?: "Все предметы") },
                                    onClick = {
                                        onSubjectChange(subject)
                                        subjectExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (showLinkSubject) {
                    // Предмет для ссылок
                    ExposedDropdownMenuBox(
                        expanded = linkSubjectExpanded,
                        onExpandedChange = { linkSubjectExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = currentLinkSubject ?: "Все предметы",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Предмет") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = linkSubjectExpanded) }
                        )
                        ExposedDropdownMenu(
                            expanded = linkSubjectExpanded,
                            onDismissRequest = { linkSubjectExpanded = false }
                        ) {
                            subjects.forEach { subject ->
                                DropdownMenuItem(
                                    text = { Text(subject ?: "Все предметы") },
                                    onClick = {
                                        onLinkSubjectChange(subject)
                                        linkSubjectExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApply,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Применить")
                    }
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Сбросить")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Отмена")
                }
            }
        }
    }
}


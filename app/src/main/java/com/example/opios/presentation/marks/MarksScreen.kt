package com.example.opios.presentation.marks

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.opios.domain.model.Subject
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.components.RefreshableLazyColumn
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.utils.detailEnterTransition
import com.example.opios.presentation.common.utils.detailExitTransition
import com.example.opios.presentation.marks.components.SubjectItem
import com.example.opios.presentation.marks.sections.SubjectDetailScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SortOrder {
    ALPHABETICAL,
    BY_SCORE_ASC,
    BY_SCORE_DESC
}

@Composable
fun MarksScreen() {
    val currentSemesterKey = "spring2025"
    var selectedSemester by remember { mutableStateOf(mockSemesters.find { it.key == currentSemesterKey } ?: mockSemesters.firstOrNull()) }
    var expandedSemester by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var sortOrder by remember { mutableStateOf(SortOrder.ALPHABETICAL) }
    var expandedSort by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    BackHandler(enabled = selectedSubject != null) {
        selectedSubject = null
    }

    val currentKey = if (selectedSubject != null) "detail" else "main"

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Зачётка",
            actions = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { expandedSemester = true }
                    ) {
                        Text(text = selectedSemester?.label ?: "Выберите семестр")
                    }
                    DropdownMenu(
                        expanded = expandedSemester,
                        onDismissRequest = { expandedSemester = false }
                    ) {
                        mockSemesters.forEach { semester ->
                            val isCurrent = semester.key == currentSemesterKey
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = semester.label,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedSemester = semester
                                    expandedSemester = false
                                }
                            )
                        }
                    }

                    IconButton(
                        onClick = { expandedSort = true }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Сортировка"
                        )
                    }
                    DropdownMenu(
                        expanded = expandedSort,
                        onDismissRequest = { expandedSort = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("По алфавиту") },
                            onClick = {
                                sortOrder = SortOrder.ALPHABETICAL
                                expandedSort = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("По возрастанию баллов") },
                            onClick = {
                                sortOrder = SortOrder.BY_SCORE_ASC
                                expandedSort = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("По убыванию баллов") },
                            onClick = {
                                sortOrder = SortOrder.BY_SCORE_DESC
                                expandedSort = false
                            }
                        )
                    }
                }
            }
        )

        AnimatedContent(
            targetState = currentKey,
            transitionSpec = {
                val isForward = targetState == "detail" && initialState == "main"
                detailEnterTransition(isForward) togetherWith detailExitTransition(isForward)
            },
            modifier = Modifier.fillMaxSize()
        ) { key ->
            when (key) {
                "main" -> {
                    val subjects = selectedSemester?.subjects ?: emptyList()
                    val sortedSubjects = when (sortOrder) {
                        SortOrder.ALPHABETICAL -> subjects.sortedBy { it.name }
                        SortOrder.BY_SCORE_ASC -> subjects.sortedBy { it.scoreForColor ?: 0.0 }
                        SortOrder.BY_SCORE_DESC -> subjects.sortedByDescending { it.scoreForColor ?: 0.0 }
                    }

                    RefreshableLazyColumn(
                        items = sortedSubjects,
                        isRefreshing = isRefreshing,
                        onRefresh = {
                            coroutineScope.launch {
                                isRefreshing = true
                                delay(1500L)
                                selectedSemester = mockSemesters.find { it.key == currentSemesterKey } ?: mockSemesters.firstOrNull()
                                isRefreshing = false
                            }
                        },
                        state = listState,
                        contentPadding = PaddingValues(horizontal = AppDimens.paddingLarge),
                        key = { it.id },
                        emptyContent = {
                            EmptyStateView()
                        }
                    ) { subject ->
                        SubjectItem(
                            subject = subject,
                            onClick = { selectedSubject = subject }
                        )
                    }
                }
                "detail" -> {
                    selectedSubject?.let { subject ->
                        SubjectDetailScreen(
                            subject = subject,
                            onBack = { selectedSubject = null }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(AppDimens.paddingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.School,
            contentDescription = null,
            modifier = Modifier.padding(bottom = 16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Нет данных по этому семестру",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Возможно, у вас ещё не начались занятия или не привязан аккаунт вуза.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
        Button(
            onClick = { /* TODO: открыть настройки аккаунта */ },
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Перейти в настройки")
        }
    }
}
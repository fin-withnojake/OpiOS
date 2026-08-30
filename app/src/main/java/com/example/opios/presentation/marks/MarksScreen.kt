package com.example.opios.presentation.marks

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.domain.model.Subject
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.components.ProgressCircle
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.theme.getColorForGrade
import com.example.opios.presentation.marks.sections.SubjectDetailScreen

@Composable
fun MarksScreen(
    viewModel: MarksViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    // Локальное состояние для UI-эффектов (анимация, выбор семестра)
    var expandedSemester by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var isClosing by remember { mutableStateOf(false) }
    var lastSubject by remember { mutableStateOf<Subject?>(null) }

    val listState = rememberLazyListState()

    // Обработка назад из деталей
    BackHandler(enabled = selectedSubject != null) {
        lastSubject = selectedSubject
        selectedSubject = null
        isClosing = true
        viewModel.closeDetail()
    }

    // Анимация выезда деталей
    val configuration = LocalConfiguration.current
    val screenWidthPx = with(LocalDensity.current) {
        configuration.screenWidthDp.dp.toPx()
    }

    val offset by animateFloatAsState(
        targetValue = if (isClosing) screenWidthPx else 0f,
        animationSpec = tween(350),
        label = "detail_offset"
    )

    LaunchedEffect(offset) {
        if (offset == screenWidthPx && isClosing) {
            isClosing = false
            lastSubject = null
        }
    }

    // Синхронизация выбранного предмета с uiState
    LaunchedEffect(uiState.selectedSubject) {
        if (uiState.selectedSubject != null && uiState.isDetailOpen) {
            selectedSubject = uiState.selectedSubject
            isClosing = false
            lastSubject = null
        } else if (!uiState.isDetailOpen && selectedSubject != null) {
            // Закрытие из ViewModel (например, через кнопку назад)
            lastSubject = selectedSubject
            selectedSubject = null
            isClosing = true
        }
    }

    val topBarTitle = if (selectedSubject != null) {
        selectedSubject!!.name
    } else {
        "Зачётка"
    }

    val showDetail = selectedSubject != null || (isClosing && lastSubject != null)
    val detailSubject = selectedSubject ?: lastSubject

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = topBarTitle,
            onBack = if (selectedSubject != null) {
                {
                    lastSubject = selectedSubject
                    selectedSubject = null
                    isClosing = true
                    viewModel.closeDetail()
                }
            } else null,
            actions = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    if (selectedSubject == null && !isClosing && !uiState.isLoading) {
                        TextButton(onClick = { expandedSemester = true }) {
                            val selectedLabel = uiState.semesters
                                .find { it.key == uiState.selectedSemesterKey }
                                ?.label ?: "Выберите семестр"
                            Text(text = selectedLabel)
                        }
                        DropdownMenu(
                            expanded = expandedSemester,
                            onDismissRequest = { expandedSemester = false }
                        ) {
                            uiState.semesters.forEach { semester ->
                                val isCurrent = semester.key == uiState.selectedSemesterKey
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = semester.label,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        viewModel.selectSemester(semester.key)
                                        expandedSemester = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Загрузка...")
                    }
                }
                uiState.error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Ошибка: ${uiState.error}")
                            Button(onClick = { viewModel.loadData() }) {
                                Text("Повторить")
                            }
                        }
                    }
                }
                else -> {
                    val subjects = uiState.subjects

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = AppDimens.paddingLarge),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall)
                    ) {
                        items(
                            items = subjects,
                            key = { it.id }
                        ) { subject ->
                            val color = subject.scoreForColor?.let { getColorForGrade(it.toString()) } ?: Color.Gray
                            val isDark = androidx.compose.foundation.isSystemInDarkTheme()
                            val alpha = if (isDark) 0.25f else 0.12f
                            val cardBackground = color.copy(alpha = alpha)

                            AppCard(
                                onClick = {
                                    isClosing = false
                                    selectedSubject = subject
                                    lastSubject = null
                                    viewModel.openSubject(subject)
                                },
                                modifier = Modifier.padding(vertical = AppDimens.paddingSmall),
                                containerColor = cardBackground
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = subject.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = subject.examType,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    val displayText = when {
                                        subject.isFinished && subject.grade.contains("Зачтено", ignoreCase = true) -> "✓"
                                        subject.isFinished -> subject.grade
                                        subject.progress > 0f -> subject.currentSum?.let { "%.1f".format(it) } ?: "…"
                                        else -> "…"
                                    }

                                    ProgressCircle(
                                        progress = if (subject.isFinished) 1f else subject.progress,
                                        color = color,
                                        text = displayText,
                                        textColor = MaterialTheme.colorScheme.onSurface,
                                        size = 48.dp
                                    )
                                }
                            }
                        }

                        if (subjects.isEmpty()) {
                            item {
                                EmptyStateView()
                            }
                        }
                    }
                }
            }

            if (showDetail && detailSubject != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = offset
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { /* поглощаем касания */ }
                        }
                ) {
                    SubjectDetailScreen(
                        subject = detailSubject,
                        onBack = {
                            lastSubject = selectedSubject
                            selectedSubject = null
                            isClosing = true
                            viewModel.closeDetail()
                        }
                    )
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
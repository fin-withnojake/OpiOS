package com.example.opios.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = viewModel(),
    onComplete: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    // Синхронизация состояния
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            viewModel.goToPage(pagerState.currentPage)
        }
    }
    LaunchedEffect(state.currentPage) {
        if (state.currentPage != pagerState.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Контент с пагинацией (занимает всё свободное место)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> OnboardingPage(
                        title = "Добро пожаловать!",
                        description = "Это ваш личный цифровой помощник для учёбы. Здесь вы сможете:\n\n📘 Смотреть оценки и успеваемость\n📅 Планировать расписание\n📚 Хранить учебные материалы\n🧰 Пользоваться сервисами",
                        icon = Icons.Filled.School
                    )
                    1 -> OnboardingPage(
                        title = "Подключите аккаунт вуза",
                        description = "Войдите в личный кабинет ПетрГУ, чтобы получать актуальные оценки и расписание.",
                        icon = Icons.Filled.AccountCircle,
                        buttonText = "Войти",
                        onButtonClick = { viewModel.performAction() }
                    )
                    2 -> OnboardingPage(
                        title = "Подключите сервисы",
                        description = "Привяжите Google Drive для хранения работ и Moodle для доступа к курсам.",
                        icon = Icons.Filled.CloudDone,
                        buttonText = "Привязать Google Drive",
                        secondButtonText = "Привязать Moodle",
                        onButtonClick = { viewModel.performAction() },
                        onSecondButtonClick = { viewModel.performAction() }
                    )
                }
            }

            // Индикаторы (точки) – только ширина, без заполнения высоты
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                repeat(3) { index ->
                    val color = if (pagerState.currentPage == index)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .padding(horizontal = 4.dp)
                            .background(color, shape = MaterialTheme.shapes.small)
                    )
                }
            }

            // Кнопки навигации – только ширина, без заполнения высоты
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                if (pagerState.currentPage > 0) {
                    TextButton(onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }) {
                        Text("Назад")
                    }
                } else {
                    // Пустая заглушка для сохранения места
                    TextButton(onClick = {}) { Text("") }
                }

                if (pagerState.currentPage == 2) {
                    Button(
                        onClick = {
                            if (state.hasPerformedAction) {
                                showDialog = true
                            } else {
                                onComplete()
                            }
                        }
                    ) {
                        Text("Готово!")
                    }
                } else {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    ) {
                        Text("Далее →")
                    }
                }
            }
        }

        // Диалог поздравления
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("🎉 Молодец, ты всё настроил!", fontSize = 20.sp) },
                text = { Text("Комфортного пользования 😊") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                            onComplete()
                        }
                    ) {
                        Text("Завершить")
                    }
                }
            )
        }
    }
}

@Composable
fun OnboardingPage(
    title: String,
    description: String,
    icon: ImageVector,                  // теперь векторная иконка
    buttonText: String? = null,
    secondButtonText: String? = null,
    onButtonClick: (() -> Unit)? = null,
    onSecondButtonClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,   // для доступности
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        // кнопки (без изменений)
        if (buttonText != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onButtonClick ?: {}) {
                Text(buttonText)
            }
        }
        if (secondButtonText != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onSecondButtonClick ?: {}) {
                Text(secondButtonText)
            }
        }
    }
}
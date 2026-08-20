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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.opios.R
import com.example.opios.data.local.PreferencesManager
import com.example.opios.presentation.common.Screen

@Composable
fun FeatureList() {
    val features = listOf(
        Screen.Marks to stringResource(R.string.onboarding_feature_marks),
        Screen.Schedule to stringResource(R.string.onboarding_feature_schedule),
        Screen.Reference to stringResource(R.string.onboarding_feature_reference),
        Screen.Services to stringResource(R.string.onboarding_feature_services)
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        features.forEach { (screen, text) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = screen.icon,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    preferencesManager: PreferencesManager,
    onComplete: () -> Unit
) {
    val factory = remember { OnboardingViewModelFactory(preferencesManager) }
    val viewModel: OnboardingViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsState()
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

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
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { page ->
                    when (page) {
                        0 -> OnboardingPage(
                            title = stringResource(R.string.onboarding_title_welcome),
                            description = stringResource(R.string.onboarding_desc_welcome),
                            customContent = { FeatureList() }
                        )
                        1 -> OnboardingPage(
                            title = stringResource(R.string.onboarding_title_account),
                            description = stringResource(R.string.onboarding_desc_account),
                            icon = Icons.Filled.AccountCircle,
                            buttonText = stringResource(R.string.onboarding_button_login),
                            onButtonClick = { viewModel.connectVuzAccount() },                            isLoading = state.isLoading,
                            errorMessage = state.errorMessage,
                            onClearError = { viewModel.clearError() }
                        )
                        2 -> OnboardingPage(
                            title = stringResource(R.string.onboarding_title_services),
                            description = stringResource(R.string.onboarding_desc_services),
                            icon = Icons.Filled.CloudDone,
                            buttonText = stringResource(R.string.onboarding_button_drive),
                            secondButtonText = stringResource(R.string.onboarding_button_moodle),
                            onButtonClick = { viewModel.connectDrive() },
                            onSecondButtonClick = { viewModel.connectMoodle() },
                            isLoading = state.isLoading,
                            errorMessage = state.errorMessage,
                            onClearError = { viewModel.clearError() }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.Center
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (pagerState.currentPage > 0) {
                        TextButton(onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }) {
                            Text(stringResource(R.string.onboarding_button_back))
                        }
                    } else {
                        TextButton(onClick = {}) { Text("") }
                    }

                    if (pagerState.currentPage == 2) {
                        Button(
                            onClick = {
                                if (state.hasPerformedAction) {
                                    showDialog = true
                                } else {
                                    viewModel.finish()
                                    onComplete()
                                }
                            }
                        ) {
                            Text(stringResource(R.string.onboarding_button_finish))
                        }
                    } else {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        ) {
                            Text(stringResource(R.string.onboarding_button_next))
                        }
                    }
                }
            }

            if (pagerState.currentPage < 2) {
                TextButton(
                    onClick = {
                        viewModel.skip()
                        onComplete()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Text(stringResource(R.string.onboarding_button_skip))
                }
            }

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text(stringResource(R.string.onboarding_dialog_title), fontSize = 20.sp) },
                    text = { Text(stringResource(R.string.onboarding_dialog_text)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDialog = false
                                viewModel.finish()
                                onComplete()
                            }
                        ) {
                            Text(stringResource(R.string.onboarding_dialog_confirm))
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun OnboardingPage(
    title: String,
    description: String,
    icon: ImageVector? = null,
    customContent: @Composable (() -> Unit)? = null,
    buttonText: String? = null,
    secondButtonText: String? = null,
    onButtonClick: (() -> Unit)? = null,
    onSecondButtonClick: (() -> Unit)? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onClearError: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Иконка
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Заголовок
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Описание
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        // Кастомный контент (список фич)
        if (customContent != null) {
            Spacer(modifier = Modifier.height(24.dp))
            customContent()
        }

        // Ошибка (если есть) — показываем после контента
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Кнопки
        if (buttonText != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    onClearError?.invoke()
                    onButtonClick?.invoke()
                },
                enabled = !isLoading
            ) {
                Text(buttonText)
            }
        }
        if (secondButtonText != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    onClearError?.invoke()
                    onSecondButtonClick?.invoke()
                },
                enabled = !isLoading
            ) {
                Text(secondButtonText)
            }
        }
    }
}
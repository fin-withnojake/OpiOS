package com.example.opios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.opios.data.local.PreferencesManager
import com.example.opios.presentation.common.MainScreen
import com.example.opios.presentation.common.theme.OpiOSTheme
import com.example.opios.presentation.onboarding.OnboardingScreen
import com.example.opios.presentation.onboarding.OnboardingViewModel
import com.example.opios.presentation.onboarding.OnboardingViewModelFactory

class MainActivity : ComponentActivity() {

    private val preferencesManager by lazy { PreferencesManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OpiOSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppContent(preferencesManager)
                }
            }
        }
    }
}

@Composable
fun AppContent(preferencesManager: PreferencesManager) {
    // Синхронно читаем флаг и сохраняем в состояние
    var onboardingCompleted by remember { mutableStateOf(preferencesManager.isOnboardingCompleted()) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Главный экран всегда виден
        MainScreen()

        // Онбординг поверх, если ещё не пройден
        if (!onboardingCompleted) {
            val factory = OnboardingViewModelFactory(preferencesManager)
            val viewModel: OnboardingViewModel = viewModel(factory = factory)
            OnboardingScreen(
                viewModel = viewModel,
                onComplete = {
                    viewModel.finish()
                    // Обновляем состояние, чтобы скрыть онбординг
                    onboardingCompleted = true
                }
            )
        }
    }
}
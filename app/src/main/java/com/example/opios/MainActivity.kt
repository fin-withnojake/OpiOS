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
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    )
        }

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
    var onboardingCompleted by remember { mutableStateOf(preferencesManager.isOnboardingCompleted()) }

    Box(modifier = Modifier.fillMaxSize()) {
        MainScreen()

        if (!onboardingCompleted) {
            val factory = OnboardingViewModelFactory(preferencesManager)
            val viewModel: OnboardingViewModel = viewModel(factory = factory)
            OnboardingScreen(
                viewModel = viewModel,
                onComplete = {
                    viewModel.finish()
                    onboardingCompleted = true
                }
            )
        }
    }
}
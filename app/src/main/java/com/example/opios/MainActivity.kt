package com.example.opios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import com.example.opios.data.network.AuthManager
import com.example.opios.data.local.PreferencesManager
import com.example.opios.presentation.common.MainScreen
import com.example.opios.presentation.common.theme.LocalDarkTheme
import com.example.opios.presentation.common.theme.OpiOSTheme
import com.example.opios.presentation.onboarding.OnboardingScreen
import com.example.opios.presentation.settings.SettingsViewModel
import com.example.opios.presentation.settings.ThemeMode

class MainActivity : ComponentActivity() {
    private lateinit var prefs: PreferencesManager
    private lateinit var authManager: AuthManager
    private lateinit var settingsViewModel: SettingsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = PreferencesManager(this)
        authManager = AuthManager(this)
        settingsViewModel = ViewModelProvider(
            this,
            SettingsViewModel.Factory(prefs, authManager)
        )[SettingsViewModel::class.java]

        setContent {
            var showOnboarding by remember { mutableStateOf(!prefs.isOnboardingCompleted()) }

            val isSystemDark = isSystemInDarkTheme()
            val uiState by settingsViewModel.uiState.collectAsState()
            val darkTheme by remember(uiState.themeMode, isSystemDark) {
                derivedStateOf {
                    when (uiState.themeMode) {
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                        ThemeMode.SYSTEM -> isSystemDark
                    }
                }
            }

            if (showOnboarding) {
                OnboardingScreen(
                    preferencesManager = prefs,
                    onComplete = { showOnboarding = false }
                )
            } else {
                CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
                    OpiOSTheme(darkTheme = darkTheme) {
                        MainScreen(
                            settingsViewModel = settingsViewModel,
                            authManager = authManager,
                            onOpenOnboarding = { showOnboarding = true }
                        )
                    }
                }
            }
        }
    }
}
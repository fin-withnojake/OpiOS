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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.opios.data.local.AppDatabase
import com.example.opios.data.local.DataSeeder
import com.example.opios.data.local.PreferencesManager
import com.example.opios.data.network.AuthManager
import com.example.opios.data.repository.MarksRepository
import com.example.opios.presentation.common.MainScreen
import com.example.opios.presentation.common.theme.LocalDarkTheme
import com.example.opios.presentation.common.theme.OpiOSTheme
import com.example.opios.presentation.marks.MarksViewModel
import com.example.opios.presentation.onboarding.OnboardingScreen
import com.example.opios.presentation.settings.SettingsViewModel
import com.example.opios.presentation.settings.ThemeMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var prefs: PreferencesManager
    private lateinit var authManager: AuthManager
    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var marksViewModel: MarksViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = PreferencesManager(this)
        authManager = AuthManager(this)

        // Создаём единый репозиторий для зачётки
        val db = AppDatabase.getInstance(applicationContext)
        val repository = MarksRepository(
            db.semesterDao(),
            db.subjectDao(),
            db.detailItemDao()
        )

        // SettingsViewModel с передачей репозитория
        settingsViewModel = ViewModelProvider(
            this,
            SettingsViewModel.Factory(prefs, authManager, repository)
        )[SettingsViewModel::class.java]

        // MarksViewModel с тем же репозиторием
        marksViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MarksViewModel(repository) as T
                }
            }
        )[MarksViewModel::class.java]

        // Инициализация базы данных тестовыми данными (временно, потом убрать)
        lifecycleScope.launch {
            val seeder = DataSeeder(
                db.semesterDao(),
                db.subjectDao(),
                db.detailItemDao()
            )
            seeder.seed()
        }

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
                            marksViewModel = marksViewModel,
                            onOpenOnboarding = { showOnboarding = true }
                        )
                    }
                }
            }
        }
    }
}
package com.example.opios.presentation.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.opios.data.local.PreferencesManager
import com.example.opios.data.network.AuthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsViewModel(
    private val prefs: PreferencesManager,
    private val authManager: AuthManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val state = SettingsUiState(
                themeMode = getThemeModeFromString(prefs.getThemeMode()),
                notificationsEnabled = prefs.isNotificationsEnabled(),
                remindTime = getRemindTimeFromMinutes(prefs.getRemindTime()),
                userGroup = prefs.getGroup(),
                batterySaver = prefs.isBatterySaverEnabled(),
                showNextEarly = prefs.isShowNextEarlyEnabled(),
                showTomorrow = prefs.isShowTomorrowEnabled(),
                smallWidgetStyle = getSmallWidgetStyleFromString(prefs.getSmallWidgetStyle()),
                largeWidgetStyle = getLargeWidgetStyleFromString(prefs.getLargeWidgetStyle()),
                hideTeacher = prefs.isHideTeacherEnabled(),
                hidePast = prefs.isHidePastEnabled(),
                vuzAccountConnected = prefs.isVuzAccountConnected(),
                driveAccountConnected = prefs.isDriveAccountConnected(),
                moodleAccountConnected = prefs.isMoodleAccountConnected(),
                lastSyncTime = prefs.getLastSyncTime() ?: "Ещё не обновлялось",
                isGroupLoading = false
            )
            _uiState.value = state
        }
    }

    private fun getThemeModeFromString(value: String): ThemeMode {
        return ThemeMode.values().find { it.value.equals(value, ignoreCase = true) } ?: ThemeMode.SYSTEM
    }

    private fun getRemindTimeFromMinutes(minutes: Int): RemindTime {
        return RemindTime.values().find { it.minutes == minutes } ?: RemindTime.THIRTY
    }

    private fun getSmallWidgetStyleFromString(value: String): SmallWidgetStyle {
        return SmallWidgetStyle.values().find { it.value.equals(value, ignoreCase = true) } ?: SmallWidgetStyle.DOT
    }

    private fun getLargeWidgetStyleFromString(value: String): LargeWidgetStyle {
        return LargeWidgetStyle.values().find { it.value.equals(value, ignoreCase = true) } ?: LargeWidgetStyle.WITH_TEACHER
    }

    // --- Привязка ---
    fun connectVuzAccount() {
        prefs.setVuzAccountConnected(true)
        _uiState.value = _uiState.value.copy(vuzAccountConnected = true)
    }

    fun connectDriveAccount() {
        prefs.setDriveAccountConnected(true)
        _uiState.value = _uiState.value.copy(driveAccountConnected = true)
    }

    fun connectMoodleAccount() {
        prefs.setMoodleAccountConnected(true)
        _uiState.value = _uiState.value.copy(moodleAccountConnected = true)
    }

    // --- Отвязка ---
    fun unlinkVuzAccount() {
        viewModelScope.launch {
            // Очищаем сохранённые куки вуза
            authManager.clearVuzCookies()
            prefs.setVuzAccountConnected(false)
            _uiState.update { it.copy(vuzAccountConnected = false) }
        }
    }

    fun unlinkDriveAccount() {
        viewModelScope.launch {
            // Очищаем токены Google Drive
            prefs.setDriveAccountConnected(false)
            _uiState.update { it.copy(driveAccountConnected = false) }
        }
    }

    fun unlinkMoodleAccount() {
        viewModelScope.launch {
            // Очищаем куки Moodle
            authManager.clearMoodleCookies()
            prefs.setMoodleAccountConnected(false)
            _uiState.update { it.copy(moodleAccountConnected = false) }
        }
    }

    // --- Остальные методы (без изменений) ---
    fun refreshGroupFromProfile() { /* ... */ }
    fun selectGroup(groupId: Int, groupName: String) { /* ... */ }
    fun toggleWidgetsScreen(show: Boolean) { /* ... */ }
    fun setThemeMode(mode: ThemeMode) { /* ... */ }
    fun setNotificationsEnabled(enabled: Boolean) { /* ... */ }
    fun setRemindTime(time: RemindTime) { /* ... */ }
    fun setUserGroup(group: String) { /* ... */ }
    fun setBatterySaver(enabled: Boolean) { /* ... */ }
    fun setShowNextEarly(enabled: Boolean) { /* ... */ }
    fun setShowTomorrow(enabled: Boolean) { /* ... */ }
    fun setSmallWidgetStyle(style: SmallWidgetStyle) { /* ... */ }
    fun setLargeWidgetStyle(style: LargeWidgetStyle) { /* ... */ }
    fun setHideTeacher(enabled: Boolean) { /* ... */ }
    fun setHidePast(enabled: Boolean) { /* ... */ }
    fun forceSync() { /* ... */ }
    fun resetOnboarding() { /* ... */ }

    class Factory(
        private val prefs: PreferencesManager,
        private val authManager: AuthManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                return SettingsViewModel(prefs, authManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
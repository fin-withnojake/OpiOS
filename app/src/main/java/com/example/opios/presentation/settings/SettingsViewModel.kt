package com.example.opios.presentation.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.opios.data.local.PreferencesManager
import com.example.opios.data.network.AuthManager
import com.example.opios.data.repository.MarksRepository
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
    private val authManager: AuthManager,
    private val marksRepository: MarksRepository  // добавлено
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

    // --- Преобразования ---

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

    // --- Привязка аккаунтов ---

    fun connectVuzAccount() {
        prefs.setVuzAccountConnected(true)
        _uiState.update { it.copy(vuzAccountConnected = true) }
    }

    fun connectDriveAccount() {
        prefs.setDriveAccountConnected(true)
        _uiState.update { it.copy(driveAccountConnected = true) }
    }

    fun connectMoodleAccount() {
        prefs.setMoodleAccountConnected(true)
        _uiState.update { it.copy(moodleAccountConnected = true) }
    }

    // --- Отвязка аккаунтов ---

    fun unlinkVuzAccount() {
        viewModelScope.launch {
            authManager.clearVuzCookies()
            prefs.setVuzAccountConnected(false)
            _uiState.update { it.copy(vuzAccountConnected = false) }
        }
    }

    fun unlinkDriveAccount() {
        viewModelScope.launch {
            prefs.setDriveAccountConnected(false)
            _uiState.update { it.copy(driveAccountConnected = false) }
        }
    }

    fun unlinkMoodleAccount() {
        viewModelScope.launch {
            authManager.clearMoodleCookies()
            prefs.setMoodleAccountConnected(false)
            _uiState.update { it.copy(moodleAccountConnected = false) }
        }
    }

    // --- Группа ---

    fun refreshGroupFromProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGroupLoading = true) }
            try {
                val groupId = authManager.fetchGroupId()
                Log.d("SettingsVM", "fetchGroupId returned: $groupId")
                if (groupId != null) {
                    prefs.setGroupId(groupId)
                    prefs.setGroup(groupId.toString())
                    _uiState.update {
                        it.copy(
                            userGroup = groupId.toString(),
                            isGroupLoading = false
                        )
                    }
                    Log.d("SettingsVM", "Group saved: $groupId")
                } else {
                    _uiState.update { it.copy(isGroupLoading = false) }
                    Log.w("SettingsVM", "Group not found")
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isGroupLoading = false) }
                Log.e("SettingsVM", "Error refreshing group", e)
            }
        }
    }

    fun selectGroup(groupId: Int, groupName: String) {
        prefs.setGroupId(groupId)
        prefs.setGroup(groupName)
        _uiState.update { it.copy(userGroup = groupName) }
    }

    // --- Экран виджетов ---

    fun toggleWidgetsScreen(show: Boolean) {
        _uiState.update { it.copy(isWidgetsScreen = show) }
        if (show) {
            Log.d("SettingsVM", "Widgets screen opened")
        } else {
            Log.d("SettingsVM", "Widgets screen closed")
        }
    }

    // --- Настройки приложения ---

    fun setThemeMode(mode: ThemeMode) {
        prefs.setThemeMode(mode.value)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.setNotificationsEnabled(enabled)
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun setRemindTime(time: RemindTime) {
        prefs.setRemindTime(time.minutes)
        _uiState.update { it.copy(remindTime = time) }
    }

    fun setUserGroup(group: String) {
        prefs.setGroup(group)
        _uiState.update { it.copy(userGroup = group) }
        group.toIntOrNull()?.let { prefs.setGroupId(it) }
    }

    fun setBatterySaver(enabled: Boolean) {
        prefs.setBatterySaverEnabled(enabled)
        _uiState.update { it.copy(batterySaver = enabled) }
    }

    fun setShowNextEarly(enabled: Boolean) {
        prefs.setShowNextEarlyEnabled(enabled)
        _uiState.update { it.copy(showNextEarly = enabled) }
    }

    fun setShowTomorrow(enabled: Boolean) {
        prefs.setShowTomorrowEnabled(enabled)
        _uiState.update { it.copy(showTomorrow = enabled) }
    }

    // --- Стили виджетов ---

    fun setSmallWidgetStyle(style: SmallWidgetStyle) {
        prefs.setSmallWidgetStyle(style.value)
        _uiState.update { it.copy(smallWidgetStyle = style) }
    }

    fun setLargeWidgetStyle(style: LargeWidgetStyle) {
        prefs.setLargeWidgetStyle(style.value)
        _uiState.update { it.copy(largeWidgetStyle = style) }
    }

    fun setHideTeacher(enabled: Boolean) {
        prefs.setHideTeacherEnabled(enabled)
        _uiState.update { it.copy(hideTeacher = enabled) }
    }

    fun setHidePast(enabled: Boolean) {
        prefs.setHidePastEnabled(enabled)
        _uiState.update { it.copy(hidePast = enabled) }
    }

    // --- Синхронизация ---

    fun forceSync() {
        val now = SimpleDateFormat("Сегодня, HH:mm", Locale.getDefault()).format(Date())
        prefs.setLastSyncTime(now)
        _uiState.update { it.copy(lastSyncTime = now) }
        Log.d("SettingsVM", "Force sync executed at $now")
        // Запускаем синхронизацию заново
        loadSemesters()
    }

    // --- Онбординг ---

    fun resetOnboarding() {
        prefs.setOnboardingCompleted(false)
        Log.d("SettingsVM", "Onboarding reset")
    }

    // --- Factory ---

    class Factory(
        private val prefs: PreferencesManager,
        private val authManager: AuthManager,
        private val marksRepository: MarksRepository  // добавлено
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                return SettingsViewModel(prefs, authManager, marksRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    // --- Профиль и семестры ---

    fun refreshUserProfile() {
        viewModelScope.launch {
            val profile = authManager.fetchUserProfile()
            if (profile != null) {
                _uiState.update { it.copy(userProfile = profile) }
                if (profile.group.isNotBlank() && profile.group != prefs.getGroup()) {
                    prefs.setGroup(profile.group)
                    profile.group.toIntOrNull()?.let { prefs.setGroupId(it) }
                    _uiState.update { it.copy(userGroup = profile.group) }
                }
                Log.d("SettingsVM", "User profile loaded: ${profile.lastName} ${profile.firstName}")
            } else {
                Log.w("SettingsVM", "Failed to load user profile")
            }
        }
    }

    fun loadSemesters() {
        viewModelScope.launch {
            val semesters = authManager.fetchSemesters()
            _uiState.update { it.copy(semesters = semesters) }
            Log.d("SettingsVM", "Semesters loaded: ${semesters.keys}")
            // Синхронизируем с БД зачётки
            marksRepository.syncSemestersFromMap(semesters)
        }
    }
}
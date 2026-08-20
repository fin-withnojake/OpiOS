package com.example.opios.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.opios.data.local.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsViewModel(
    private val prefs: PreferencesManager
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
                lastSyncTime = prefs.getLastSyncTime() ?: "Ещё не обновлялось"
            )
            _uiState.value = state
        }
    }

    // Вспомогательные функции преобразования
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

    // Методы управления состоянием
    fun toggleWidgetsScreen(show: Boolean) {
        _uiState.value = _uiState.value.copy(isWidgetsScreen = show)
    }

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

    fun setThemeMode(mode: ThemeMode) {
        prefs.setThemeMode(mode.value)
        _uiState.value = _uiState.value.copy(themeMode = mode)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.setNotificationsEnabled(enabled)
        _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
    }

    fun setRemindTime(time: RemindTime) {
        prefs.setRemindTime(time.minutes)
        _uiState.value = _uiState.value.copy(remindTime = time)
    }

    fun setUserGroup(group: String) {
        prefs.setGroup(group)
        _uiState.value = _uiState.value.copy(userGroup = group)
    }

    fun setBatterySaver(enabled: Boolean) {
        prefs.setBatterySaverEnabled(enabled)
        _uiState.value = _uiState.value.copy(batterySaver = enabled)
    }

    fun setShowNextEarly(enabled: Boolean) {
        prefs.setShowNextEarlyEnabled(enabled)
        _uiState.value = _uiState.value.copy(showNextEarly = enabled)
    }

    fun setShowTomorrow(enabled: Boolean) {
        prefs.setShowTomorrowEnabled(enabled)
        _uiState.value = _uiState.value.copy(showTomorrow = enabled)
    }

    fun setSmallWidgetStyle(style: SmallWidgetStyle) {
        prefs.setSmallWidgetStyle(style.value)
        _uiState.value = _uiState.value.copy(smallWidgetStyle = style)
    }

    fun setLargeWidgetStyle(style: LargeWidgetStyle) {
        prefs.setLargeWidgetStyle(style.value)
        _uiState.value = _uiState.value.copy(largeWidgetStyle = style)
    }

    fun setHideTeacher(enabled: Boolean) {
        prefs.setHideTeacherEnabled(enabled)
        _uiState.value = _uiState.value.copy(hideTeacher = enabled)
    }

    fun setHidePast(enabled: Boolean) {
        prefs.setHidePastEnabled(enabled)
        _uiState.value = _uiState.value.copy(hidePast = enabled)
    }

    fun forceSync() {
        val now = SimpleDateFormat("Сегодня, HH:mm", Locale.getDefault()).format(Date())
        prefs.setLastSyncTime(now)
        _uiState.value = _uiState.value.copy(lastSyncTime = now)
    }

    fun resetOnboarding() {
        prefs.setOnboardingCompleted(false)
    }

    // Фабрика для создания ViewModel с параметром
    class Factory(private val prefs: PreferencesManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                return SettingsViewModel(prefs) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
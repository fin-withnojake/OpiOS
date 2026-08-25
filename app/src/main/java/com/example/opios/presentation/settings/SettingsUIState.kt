package com.example.opios.presentation.settings

import com.example.opios.data.models.UserProfile

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val remindTime: RemindTime = RemindTime.THIRTY,
    val userGroup: String = "",
    val batterySaver: Boolean = true,
    val showNextEarly: Boolean = true,
    val showTomorrow: Boolean = true,
    val smallWidgetStyle: SmallWidgetStyle = SmallWidgetStyle.DOT,
    val largeWidgetStyle: LargeWidgetStyle = LargeWidgetStyle.WITH_TEACHER,
    val hideTeacher: Boolean = false,
    val hidePast: Boolean = true,
    val vuzAccountConnected: Boolean = false,
    val driveAccountConnected: Boolean = false,
    val moodleAccountConnected: Boolean = false,
    val lastSyncTime: String = "",
    val isWidgetsScreen: Boolean = false,
    val isGroupLoading: Boolean = false,
    val userProfile: UserProfile? = null,
    val semesters: Map<Int, List<String>> = emptyMap()
)
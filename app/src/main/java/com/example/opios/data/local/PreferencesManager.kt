package com.example.opios.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.opios.presentation.settings.LargeWidgetStyle
import com.example.opios.presentation.settings.RemindTime
import com.example.opios.presentation.settings.SettingsKeys
import com.example.opios.presentation.settings.SmallWidgetStyle
import com.example.opios.presentation.settings.ThemeMode

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_ONBOARDING_PAGE = "onboarding_page"
        // Аккаунты
        private const val KEY_VUZ_ACCOUNT_CONNECTED = "vuz_account_connected"
        private const val KEY_DRIVE_ACCOUNT_CONNECTED = "drive_account_connected"
        private const val KEY_MOODLE_ACCOUNT_CONNECTED = "moodle_account_connected"
    }

    fun isOnboardingCompleted(): Boolean =
        prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun setOnboardingCompleted(completed: Boolean) =
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()

    fun getOnboardingPage(): Int =
        prefs.getInt(KEY_ONBOARDING_PAGE, 0)

    fun setOnboardingPage(page: Int) =
        prefs.edit().putInt(KEY_ONBOARDING_PAGE, page).apply()

    fun getThemeMode(): String =
        prefs.getString(SettingsKeys.THEME_MODE, ThemeMode.SYSTEM.value)!!

    fun setThemeMode(mode: String) =
        prefs.edit().putString(SettingsKeys.THEME_MODE, mode).apply()

    fun isNotificationsEnabled(): Boolean =
        prefs.getBoolean(SettingsKeys.NOTIFICATIONS_ENABLED, true)

    fun setNotificationsEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(SettingsKeys.NOTIFICATIONS_ENABLED, enabled).apply()

    fun getRemindTime(): Int =
        prefs.getInt(SettingsKeys.REMIND_TIME, RemindTime.THIRTY.minutes)

    fun setRemindTime(minutes: Int) =
        prefs.edit().putInt(SettingsKeys.REMIND_TIME, minutes).apply()

    fun getGroup(): String =
        prefs.getString(SettingsKeys.USER_GROUP, "31101")!!

    fun setGroup(group: String) =
        prefs.edit().putString(SettingsKeys.USER_GROUP, group).apply()

    fun getGroupId(): Int =
        prefs.getInt(SettingsKeys.USER_GROUP_ID, 22102)

    fun setGroupId(groupId: Int) =
        prefs.edit().putInt(SettingsKeys.USER_GROUP_ID, groupId).apply()

    fun isBatterySaverEnabled(): Boolean =
        prefs.getBoolean(SettingsKeys.BATTERY_SAVER, true)

    fun setBatterySaverEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(SettingsKeys.BATTERY_SAVER, enabled).apply()

    fun isShowNextEarlyEnabled(): Boolean =
        prefs.getBoolean(SettingsKeys.SHOW_NEXT_EARLY, true)

    fun setShowNextEarlyEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(SettingsKeys.SHOW_NEXT_EARLY, enabled).apply()

    fun isShowTomorrowEnabled(): Boolean =
        prefs.getBoolean(SettingsKeys.SHOW_TOMORROW, true)

    fun setShowTomorrowEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(SettingsKeys.SHOW_TOMORROW, enabled).apply()

    fun getSmallWidgetStyle(): String =
        prefs.getString(SettingsKeys.SMALL_WIDGET_STYLE, SmallWidgetStyle.DOT.value)!!

    fun setSmallWidgetStyle(style: String) =
        prefs.edit().putString(SettingsKeys.SMALL_WIDGET_STYLE, style).apply()

    fun getLargeWidgetStyle(): String =
        prefs.getString(SettingsKeys.LARGE_WIDGET_STYLE, LargeWidgetStyle.WITH_TEACHER.value)!!

    fun setLargeWidgetStyle(style: String) =
        prefs.edit().putString(SettingsKeys.LARGE_WIDGET_STYLE, style).apply()

    fun isHideTeacherEnabled(): Boolean =
        prefs.getBoolean(SettingsKeys.HIDE_TEACHER, false)

    fun setHideTeacherEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(SettingsKeys.HIDE_TEACHER, enabled).apply()

    fun isHidePastEnabled(): Boolean =
        prefs.getBoolean(SettingsKeys.HIDE_PAST, true)

    fun setHidePastEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(SettingsKeys.HIDE_PAST, enabled).apply()

    // ----- Аккаунты -----
    fun isVuzAccountConnected(): Boolean =
        prefs.getBoolean(KEY_VUZ_ACCOUNT_CONNECTED, false)

    fun setVuzAccountConnected(connected: Boolean) =
        prefs.edit().putBoolean(KEY_VUZ_ACCOUNT_CONNECTED, connected).apply()

    fun isDriveAccountConnected(): Boolean =
        prefs.getBoolean(KEY_DRIVE_ACCOUNT_CONNECTED, false)

    fun setDriveAccountConnected(connected: Boolean) =
        prefs.edit().putBoolean(KEY_DRIVE_ACCOUNT_CONNECTED, connected).apply()

    fun isMoodleAccountConnected(): Boolean =
        prefs.getBoolean(KEY_MOODLE_ACCOUNT_CONNECTED, false)

    fun setMoodleAccountConnected(connected: Boolean) =
        prefs.edit().putBoolean(KEY_MOODLE_ACCOUNT_CONNECTED, connected).apply()

    fun getLastSyncTime(): String? =
        prefs.getString(SettingsKeys.LAST_SYNC_TIME, null)

    fun setLastSyncTime(time: String) =
        prefs.edit().putString(SettingsKeys.LAST_SYNC_TIME, time).apply()
}
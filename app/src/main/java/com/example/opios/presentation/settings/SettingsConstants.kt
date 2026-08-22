package com.example.opios.presentation.settings

enum class ThemeMode(val value: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system")
}

enum class RemindTime(val minutes: Int) {
    FIFTEEN(15),
    THIRTY(30),
    SIXTY(60)
}

enum class SmallWidgetStyle(val value: String) {
    COMPACT("compact"),
    DOT("dot"),
    TIME("time")
}

enum class LargeWidgetStyle(val value: String) {
    WITH_TEACHER("teacher"),
    WITHOUT_TEACHER("noteacher"),
    WITH_PAST("past")
}

enum class ThemeOption(val displayName: String) {
    LIGHT("Светлая"),
    DARK("Тёмная"),
    SYSTEM("Системная")
}

// Ключи для PreferencesManager
object SettingsKeys {
    const val THEME_MODE = "theme_mode"
    const val NOTIFICATIONS_ENABLED = "notifications_enabled"
    const val REMIND_TIME = "remind_time"
    const val USER_GROUP = "user_group"
    const val USER_GROUP_ID = "user_group_id"   // <-- добавлено
    const val BATTERY_SAVER = "battery_saver"
    const val SHOW_NEXT_EARLY = "show_next_early"
    const val SHOW_TOMORROW = "show_tomorrow"
    const val SMALL_WIDGET_STYLE = "small_widget_style"
    const val LARGE_WIDGET_STYLE = "large_widget_style"
    const val HIDE_TEACHER = "hide_teacher"
    const val HIDE_PAST = "hide_past"
    const val VUZ_ACCOUNT_CONNECTED = "vuz_account_connected"
    const val DRIVE_ACCOUNT_CONNECTED = "drive_account_connected"
    const val MOODLE_ACCOUNT_CONNECTED = "moodle_account_connected"
    const val LAST_SYNC_TIME = "last_sync_time"
}
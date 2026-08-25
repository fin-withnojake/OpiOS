package com.example.opios.presentation.settings.sections

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.School
import androidx.compose.runtime.Composable
import com.example.opios.presentation.settings.components.SettingsActionItem
import com.example.opios.presentation.settings.components.SettingsGroup

@Composable
fun AccountsSection(
    vuzConnected: Boolean,
    driveConnected: Boolean,
    moodleConnected: Boolean,
    onVuzClick: () -> Unit,
    onDriveClick: () -> Unit,
    onMoodleClick: () -> Unit
) {
    SettingsGroup(title = "Аккаунты и вход") {
        SettingsActionItem(
            label = "Аккаунт вуза (ПетрГУ)",
            actionText = if (vuzConnected) "Подключён ✓" else "Привязать",
            onClick = onVuzClick,
            icon = Icons.Filled.School
        )
        SettingsActionItem(
            label = "Google Drive",
            actionText = if (driveConnected) "Подключён ✓" else "Привязать",
            onClick = onDriveClick,
            icon = Icons.Filled.Cloud
        )
        SettingsActionItem(
            label = "Moodle",
            actionText = if (moodleConnected) "Подключён ✓" else "Привязать",
            onClick = onMoodleClick,
            icon = Icons.AutoMirrored.Filled.LibraryBooks
        )
    }
}
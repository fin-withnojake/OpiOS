package com.example.opios.presentation.settings.sections

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.School
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.settings.components.SettingsActionItem
import com.example.opios.presentation.settings.components.SettingsGroup

@Composable
fun AccountsSection() {
    SettingsGroup(title = "Аккаунты и вход") {
        SettingsActionItem(
            label = "Аккаунт вуза (ПетрГУ)",
            actionText = "Привязать",
            onClick = { /* заглушка */ },
            icon = Icons.Filled.School
        )
        SettingsActionItem(
            label = "Google Drive",
            actionText = "Привязать",
            onClick = { /* заглушка */ },
            icon = Icons.Filled.Cloud
        )
        SettingsActionItem(
            label = "Moodle",
            actionText = "Привязать",
            onClick = { /* заглушка */ },
            icon = Icons.Filled.LibraryBooks
        )
    }
}
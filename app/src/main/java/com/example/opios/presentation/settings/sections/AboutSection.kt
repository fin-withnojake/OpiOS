package com.example.opios.presentation.settings.sections

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.runtime.Composable
import com.example.opios.presentation.settings.components.SettingsActionItem
import com.example.opios.presentation.settings.components.SettingsGroup
import com.example.opios.presentation.settings.components.SettingsInfoItem

@Composable
fun AboutSection() {
    SettingsGroup(title = "О приложении") {
        SettingsInfoItem(
            label = "Версия",
            value = "1.0.0",
            icon = Icons.Filled.Info
        )
        SettingsInfoItem(
            label = "Разработчик",
            value = "finita",
            icon = Icons.Filled.Person
        )
        SettingsActionItem(
            label = "Политика конфиденциальности",
            actionText = "Открыть",
            onClick = { /* ссылка */ },
            icon = Icons.Filled.PrivacyTip
        )
        SettingsActionItem(
            label = "Пользовательское соглашение",
            actionText = "Открыть",
            onClick = { /* ссылка */ },
            icon = Icons.Filled.Gavel
        )
    }
}
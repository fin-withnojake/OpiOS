package com.example.opios.presentation.settings.sections

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Update
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.settings.components.SettingsButton
import com.example.opios.presentation.settings.components.SettingsGroup
import com.example.opios.presentation.settings.components.SettingsInfoItem

@Composable
fun SyncSection(
    onOpenOnboarding: () -> Unit // новый параметр
) {
    var lastSyncTime by remember { mutableStateOf("Сегодня, 14:30") }

    SettingsGroup(title = "Синхронизация и отладка") {
        SettingsInfoItem(
            label = "Последнее обновление",
            value = lastSyncTime,
            icon = Icons.Filled.Update
        )
        SettingsButton(
            text = "Принудительное обновление",
            onClick = { lastSyncTime = "Только что" },
            icon = Icons.Filled.Refresh
        )
        SettingsButton(
            text = "Журнал ошибок",
            onClick = { /* заглушка */ },
            icon = Icons.Filled.BugReport
        )
        SettingsButton(
            text = "Запустить экран первой настройки",
            onClick = onOpenOnboarding, // теперь реальное действие
            icon = Icons.Filled.RocketLaunch
        )
    }
    Spacer(modifier = Modifier.height(AppDimens.paddingMedium))
}
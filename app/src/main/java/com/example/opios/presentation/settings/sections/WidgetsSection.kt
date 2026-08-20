package com.example.opios.presentation.settings.sections

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.settings.components.SettingsActionItem
import com.example.opios.presentation.settings.components.SettingsGroup

@Composable
fun WidgetsSection(onNavigateToWidgets: () -> Unit) {
    SettingsGroup(title = "Виджеты") {
        SettingsActionItem(
            label = "Настройки виджетов",
            actionText = "Перейти →",
            onClick = onNavigateToWidgets,
            icon = Icons.Filled.Widgets
        )
    }
}
package com.example.opios.presentation.settings.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.settings.RemindTime
import com.example.opios.presentation.settings.SettingsUiState
import com.example.opios.presentation.settings.ThemeMode
import com.example.opios.presentation.settings.components.SettingsGroup
import com.example.opios.presentation.settings.components.SettingsSwitchItem

private fun ThemeMode.displayName(): String = when (this) {
    ThemeMode.LIGHT -> "Светлая"
    ThemeMode.DARK -> "Тёмная"
    ThemeMode.SYSTEM -> "Системная"
}

@Composable
fun AppSettingsSection(
    uiState: SettingsUiState,
    onThemeChange: (ThemeMode) -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onRemindTimeChange: (RemindTime) -> Unit,
    onRefreshGroup: () -> Unit,
    onSelectGroup: (Int, String) -> Unit
) {
    var themeExpanded by remember { mutableStateOf(false) }
    var remindExpanded by remember { mutableStateOf(false) }
    var showGroupDialog by remember { mutableStateOf(false) }

    SettingsGroup(title = "Настройки приложения") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppDimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Palette,
                contentDescription = null,
                modifier = Modifier.size(24.dp).padding(end = 8.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Тема",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.wrapContentSize(Alignment.TopEnd)) {
                TextButton(
                    onClick = { themeExpanded = true },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = MaterialTheme.colorScheme.background
                    )
                ) {
                    Text(text = uiState.themeMode.displayName())
                }

                DropdownMenu(
                    expanded = themeExpanded,
                    onDismissRequest = { themeExpanded = false },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .width(120.dp)
                ) {
                    ThemeMode.values().forEach { mode ->
                        val isSelected = uiState.themeMode == mode
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Выбрано",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = mode.displayName(),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            },
                            onClick = {
                                onThemeChange(mode)
                                themeExpanded = false
                            }
                        )
                    }
                }
            }
        }

        SettingsSwitchItem(
            label = "Уведомления",
            checked = uiState.notificationsEnabled,
            onCheckedChange = onNotificationsToggle,
            icon = Icons.Filled.Notifications
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppDimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Timer,
                contentDescription = null,
                modifier = Modifier.size(24.dp).padding(end = 8.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Напоминать за",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.wrapContentSize(Alignment.TopEnd)) {
                TextButton(
                    onClick = { remindExpanded = true },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = MaterialTheme.colorScheme.background
                    )
                ) {
                    Text(text = "${uiState.remindTime.minutes} мин")
                }

                DropdownMenu(
                    expanded = remindExpanded,
                    onDismissRequest = { remindExpanded = false },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .width(100.dp)
                ) {
                    RemindTime.values().forEach { time ->
                        val isSelected = uiState.remindTime == time
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Выбрано",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = "${time.minutes} мин",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            },
                            onClick = {
                                onRemindTimeChange(time)
                                remindExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppDimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Group,
                contentDescription = null,
                modifier = Modifier.size(24.dp).padding(end = 8.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Группа пользователя",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = if (uiState.userGroup.isNotEmpty()) uiState.userGroup else "Не выбрана",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = AppDimens.paddingSmall)
            )

            if (uiState.vuzAccountConnected) {
                Box(modifier = Modifier.wrapContentSize(Alignment.CenterEnd)) {
                    if (uiState.isGroupLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        TextButton(
                            onClick = onRefreshGroup,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Обновить группу",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Обновить")
                        }
                    }
                }
            } else {
                TextButton(
                    onClick = { showGroupDialog = true },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Выбрать")
                }
            }
        }

        if (showGroupDialog) {
            AlertDialog(
                onDismissRequest = { showGroupDialog = false },
                title = { Text("Выберите группу") },
                text = {
                    val mockGroups = (22100..22120).map { it.toString() }
                    Column {
                        mockGroups.forEach { group ->
                            TextButton(
                                onClick = {
                                    val groupId = group.toIntOrNull() ?: 0
                                    if (groupId > 0) {
                                        onSelectGroup(groupId, group)
                                    }
                                    showGroupDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = group, modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showGroupDialog = false }) {
                        Text("Отмена")
                    }
                }
            )
        }
    }
}
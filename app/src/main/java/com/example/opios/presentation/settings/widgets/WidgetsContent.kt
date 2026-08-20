package com.example.opios.presentation.settings.widgets

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.settings.SettingsUiState
import com.example.opios.presentation.settings.SettingsViewModel
import com.example.opios.presentation.settings.components.SettingsGroup
import com.example.opios.presentation.settings.components.SettingsInfoItem
import com.example.opios.presentation.settings.components.SettingsSwitchItem

@Composable
fun WidgetsContent(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    SettingsGroup(title = "Общие") {
        SettingsSwitchItem(
            label = "Экономия батареи",
            checked = uiState.batterySaver,
            onCheckedChange = viewModel::setBatterySaver,
            icon = Icons.Filled.BatterySaver
        )
        SettingsSwitchItem(
            label = "Показывать следующую пару за 15 минут до конца текущей",
            checked = uiState.showNextEarly,
            onCheckedChange = viewModel::setShowNextEarly,
            icon = Icons.Filled.Timer
        )
        SettingsSwitchItem(
            label = "Показывать расписание на завтра, если сегодня нет пар",
            checked = uiState.showTomorrow,
            onCheckedChange = viewModel::setShowTomorrow,
            icon = Icons.Filled.CalendarToday
        )
    }

    Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

    SettingsGroup(title = "Внешний вид") {
        SettingsInfoItem(
            label = "Стиль малого виджета",
            value = uiState.smallWidgetStyle.name.lowercase().replaceFirstChar { it.uppercase() },
            icon = Icons.Filled.CropSquare
        )
        SettingsInfoItem(
            label = "Стиль большого виджета",
            value = uiState.largeWidgetStyle.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() },
            icon = Icons.Filled.CropFree
        )
        SettingsSwitchItem(
            label = "Скрывать преподавателя",
            checked = uiState.hideTeacher,
            onCheckedChange = viewModel::setHideTeacher,
            icon = Icons.Filled.PersonOff
        )
        SettingsSwitchItem(
            label = "Скрывать прошедшие занятия",
            checked = uiState.hidePast,
            onCheckedChange = viewModel::setHidePast,
            icon = Icons.Filled.History
        )
    }
}
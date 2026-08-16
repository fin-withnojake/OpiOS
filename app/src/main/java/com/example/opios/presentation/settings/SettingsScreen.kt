package com.example.opios.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.common.AppTopBar

@Composable
fun SettingsScreen() {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(title = "Настройки")
        Text(text = "Экран Настроек (скоро)", modifier = Modifier.padding(16.dp))
    }
}
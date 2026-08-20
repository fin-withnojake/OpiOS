package com.example.opios.presentation.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens

@Composable
fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    AppCard {
        Column(modifier = Modifier.padding(AppDimens.cardPadding)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = AppDimens.paddingSmall)
            )
            HorizontalDivider(
                modifier = Modifier.padding(bottom = AppDimens.paddingSmall),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            )
            content()
        }
    }
}
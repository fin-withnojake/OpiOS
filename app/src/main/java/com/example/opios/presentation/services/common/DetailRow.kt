package com.example.opios.presentation.services.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.common.theme.AppDimens

@Composable
fun DetailRow(
    label: String,
    value: String,
    onCopy: (String) -> Unit,
    onClick: (() -> Unit)? = null,   // параметр теперь есть
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppDimens.paddingSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            modifier = Modifier
                .weight(1f)
                .then(
                    if (onClick != null) Modifier.clickable { onClick() }
                    else Modifier
                )
        )
        IconButton(
            onClick = { onCopy(value) },
            modifier = Modifier.size(AppDimens.iconButtonSize)
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Копировать",
                modifier = Modifier.size(AppDimens.iconButtonIconSize)
            )
        }
    }
}
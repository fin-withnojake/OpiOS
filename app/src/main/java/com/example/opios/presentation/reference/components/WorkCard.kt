package com.example.opios.presentation.reference.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.reference.WorkItem
import com.example.opios.presentation.reference.utils.getWorkCardColor

// Форматирует 8 цифр в ДД.ММ.ГГГГ
private fun formatDateDisplay(dueDate: String?): String {
    if (dueDate == null) return "Дата не указана"
    if (dueDate.length == 8 && dueDate.all { it.isDigit() }) {
        return "${dueDate.substring(0, 2)}.${dueDate.substring(2, 4)}.${dueDate.substring(4, 8)}"
    }
    // Если не 8 цифр (старый формат), показываем как есть
    return dueDate
}

@Composable
fun WorkCard(
    work: WorkItem,
    onToggleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDeleteRequest: () -> Unit,
    onOpenLink: () -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultColor = MaterialTheme.colorScheme.surface
    val cardColor = getWorkCardColor(work, defaultColor)

    AppCard(
        onClick = { work.fileUrl?.let { onOpenLink() } },
        containerColor = cardColor,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = work.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${work.subject} • ${formatDateDisplay(work.dueDate)}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!work.description.isNullOrEmpty()) {
                    Text(
                        text = work.description!!,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleStatus,
                    modifier = Modifier.size(AppDimens.iconButtonSize)
                ) {
                    Icon(
                        if (work.status) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = if (work.status) "Сдана" else "Не сдана",
                        tint = if (work.status) Color(0xFF4CAF50) else Color(0xFFE53935),
                        modifier = Modifier.size(AppDimens.iconButtonIconSize)
                    )
                }
                Column {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(AppDimens.iconButtonSize)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Редактировать",
                            modifier = Modifier.size(AppDimens.iconButtonIconSize)
                        )
                    }
                    IconButton(
                        onClick = onDeleteRequest,
                        modifier = Modifier.size(AppDimens.iconButtonSize)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Удалить",
                            modifier = Modifier.size(AppDimens.iconButtonIconSize)
                        )
                    }
                }
            }
        }
    }
}
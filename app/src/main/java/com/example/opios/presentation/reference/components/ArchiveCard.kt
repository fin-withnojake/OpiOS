package com.example.opios.presentation.reference.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.reference.WorkItem

@Composable
fun ArchiveCard(
    work: WorkItem,
    onOpenLink: () -> Unit
) {
    AppCard(
        onClick = { if (work.fileUrl != null) onOpenLink() },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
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
                    text = "${work.subject} • ${work.dueDate ?: "Дата не указана"}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (work.fileUrl != null) {
                    Text(
                        text = "🔗 Открыть файл",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onOpenLink() }
                    )
                }
                Text(
                    text = if (work.status) "✅ Сдана" else "❌ Не сдана",
                    fontSize = 12.sp,
                    color = if (work.status) Color(0xFF4CAF50) else Color(0xFFE53935)
                )
            }
        }
    }
}
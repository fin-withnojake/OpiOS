package com.example.opios.presentation.marks.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.domain.model.Subject
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.components.ProgressCircle
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.theme.getColorForGrade

@Composable
fun SubjectItem(subject: Subject, onClick: () -> Unit) {
    val color = subject.scoreForColor?.let { getColorForGrade(it.toString()) } ?: Color.Gray
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val alpha = if (isDark) 0.25f else 0.12f
    val cardBackground = color.copy(alpha = alpha)

    AppCard(
        onClick = onClick,
        modifier = Modifier.padding(vertical = AppDimens.paddingSmall),
        containerColor = cardBackground
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 18.sp
                )
                Text(
                    text = subject.examType,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val displayText = when {
                subject.isFinished && subject.grade.contains("Зачтено", ignoreCase = true) -> "✓"
                subject.isFinished -> subject.grade
                subject.progress > 0f -> subject.currentSum?.let { "%.1f".format(it) } ?: "…"
                else -> "…"
            }

            ProgressCircle(
                progress = if (subject.isFinished) 1f else subject.progress,
                color = color,
                text = displayText,
                textColor = MaterialTheme.colorScheme.onSurface,
                size = 48.dp
            )
        }
    }
}
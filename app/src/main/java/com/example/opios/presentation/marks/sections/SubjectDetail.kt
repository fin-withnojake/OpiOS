package com.example.opios.presentation.marks.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.domain.model.DetailItem
import com.example.opios.domain.model.Subject
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.components.ProgressCircle
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.theme.getColorForGrade

@Composable
fun SubjectDetailScreen(subject: Subject, onBack: () -> Unit) {
    // Полноэкранный фон, чтобы скрыть основной список под собой
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // добавляем фон
    ) {
        // Убираем AppTopBar, так как он теперь общий в MarksScreen
        // Добавляем только контент, но с отступом сверху, чтобы не перекрывать верхнюю панель
        val color = subject.scoreForColor?.let { getColorForGrade(it.toString()) } ?: Color.Gray

        AppCard(
            onClick = null,
            elevation = AppDimens.cardElevationLarge,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = AppDimens.paddingLarge,   // отступ от верхней панели
                    start = AppDimens.paddingLarge,
                    end = AppDimens.paddingLarge,
                    bottom = AppDimens.paddingLarge
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = subject.examType,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Преподаватель: ${subject.teacher.ifEmpty { "не указан" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = AppDimens.paddingSmall)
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

            HorizontalDivider(
                modifier = Modifier.padding(vertical = AppDimens.paddingMedium)
            )

            subject.details.forEach { detail ->
                DetailItemRow(detail = detail)
            }

            if (subject.details.isEmpty()) {
                Text(
                    text = "Нет данных о работах",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = AppDimens.paddingMedium)
                )
            }
        }
    }
}

@Composable
fun DetailItemRow(detail: DetailItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = detail.name,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 17.sp
        )

        DottedDivider(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )

        val scoreText = if (detail.isCompleted) {
            detail.score
        } else {
            "0 – ${detail.maxScore}"
        }
        val scoreColor = if (detail.isCompleted) {
            MaterialTheme.colorScheme.onSurface
        } else {
            Color.Gray.copy(alpha = 0.6f)
        }

        Text(
            text = scoreText,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            color = scoreColor,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
fun DottedDivider(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2f
        val dotSpacing = 8f
        val dashLength = 4f
        val totalWidth = size.width
        var x = 0f
        while (x < totalWidth) {
            drawLine(
                color = Color.Gray.copy(alpha = 0.5f),
                start = Offset(x, size.height / 2f),
                end = Offset(x + dashLength, size.height / 2f),
                strokeWidth = strokeWidth
            )
            x += dashLength + dotSpacing
        }
    }
}
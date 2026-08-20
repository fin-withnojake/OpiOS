package com.example.opios.presentation.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.theme.getLessonBackgroundColor
import com.example.opios.presentation.common.theme.getTypeColor
import com.example.opios.presentation.schedule.ScheduleLesson
import java.util.*

@Composable
fun LessonCard(lesson: ScheduleLesson, isToday: Boolean) {
    val currentTime = Calendar.getInstance()
    val currentMinutes = currentTime.get(Calendar.HOUR_OF_DAY) * 60 + currentTime.get(Calendar.MINUTE)
    val isCurrent = isToday && (currentMinutes in lesson.startMinutes until lesson.endMinutes)

    val typeColor = getTypeColor(lesson.type)
    val backgroundColor = getLessonBackgroundColor(lesson.type, isCurrent)

    AppCard(
        modifier = Modifier.padding(vertical = AppDimens.paddingSmall),
        onClick = { /* детали */ },
        containerColor = backgroundColor,
        elevation = 0.dp,
        innerPadding = false // отключаем внутренние отступы
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.cardPadding), // отступы задаём здесь
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Левая цветная полоска
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(40.dp)
                    .background(typeColor, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(AppDimens.paddingMedium))

            // Время и тип
            Column(modifier = Modifier.width(85.dp)) {
                Text(
                    text = lesson.time,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = lesson.type,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(AppDimens.paddingMedium))

            // Основная информация
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.subject,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${lesson.teacher} • ${lesson.room}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            // Иконка онлайн-ссылки
            if (lesson.online && lesson.link != null) {
                IconButton(
                    onClick = { /* открыть ссылку */ },
                    modifier = Modifier.size(AppDimens.iconButtonSize)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Онлайн-ссылка",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(AppDimens.iconButtonIconSize)
                    )
                }
            }
        }
    }
}
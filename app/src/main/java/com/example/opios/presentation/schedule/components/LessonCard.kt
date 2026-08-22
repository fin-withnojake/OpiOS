package com.example.opios.presentation.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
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
        containerColor = backgroundColor,
        elevation = 0.dp,
        innerPadding = false
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(AppDimens.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Полоска во всю высоту
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(5.dp)
                    .background(typeColor, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(AppDimens.paddingMedium))

            // 🔥 Левая колонка – теперь растягивается на всю высоту и центрирует содержимое
            Column(
                modifier = Modifier
                    .width(85.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center // ← центрируем по вертикали
            ) {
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

            // Правая колонка – информация
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.subject,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = lesson.teacher,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Text(
                    text = lesson.room,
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
                        imageVector = Icons.Default.Link,
                        contentDescription = "Онлайн-ссылка",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(AppDimens.iconButtonIconSize)
                    )
                }
            }
        }
    }
}
package com.example.opios.presentation.schedule.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opios.presentation.schedule.utils.clearTime
import com.example.opios.presentation.schedule.utils.getMonthName
import java.util.*

@Composable
fun CalendarDialog(
    initialDate: Calendar,
    onDateSelected: (Calendar) -> Unit,
    onDismiss: () -> Unit
) {
    var currentMonth by remember { mutableStateOf(initialDate.clone() as Calendar) }
    currentMonth.set(Calendar.DAY_OF_MONTH, 1)

    val initialDateCleared = initialDate.clone() as Calendar
    clearTime(initialDateCleared)

    val today = Calendar.getInstance()
    clearTime(today)

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .width(320.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Заголовок
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val newMonth = currentMonth.clone() as Calendar
                            newMonth.add(Calendar.MONTH, -1)
                            newMonth.set(Calendar.DAY_OF_MONTH, 1)
                            currentMonth = newMonth
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Предыдущий месяц")
                    }
                    Text(
                        text = "${getMonthName(currentMonth.get(Calendar.MONTH))} ${currentMonth.get(Calendar.YEAR)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(
                        onClick = {
                            val newMonth = currentMonth.clone() as Calendar
                            newMonth.add(Calendar.MONTH, 1)
                            newMonth.set(Calendar.DAY_OF_MONTH, 1)
                            currentMonth = newMonth
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Следующий месяц")
                    }
                }

                val weekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    weekDays.forEach { day ->
                        Text(
                            text = day,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                val firstDayOfMonth = currentMonth.clone() as Calendar
                firstDayOfMonth.set(Calendar.DAY_OF_MONTH, 1)
                val dayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK)
                val startOffset = (dayOfWeek + 5) % 7
                val daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)

                var dayCounter = 1
                for (week in 0..5) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (col in 0..6) {
                            val isInMonth = when {
                                week == 0 && col < startOffset -> false
                                week == 0 && col >= startOffset -> dayCounter <= daysInMonth
                                week > 0 -> dayCounter <= daysInMonth
                                else -> false
                            }
                            if (isInMonth) {
                                val day = dayCounter
                                val date = currentMonth.clone() as Calendar
                                date.set(Calendar.DAY_OF_MONTH, day)
                                clearTime(date)

                                val isToday = date.timeInMillis == today.timeInMillis
                                val isSelected = date.timeInMillis == initialDateCleared.timeInMillis

                                val borderModifier = if (isToday) {
                                    Modifier.border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                } else Modifier

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                        )
                                        .then(borderModifier)
                                        .clickable { onDateSelected(date) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp
                                    )
                                }
                                dayCounter++
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                )
                            }
                        }
                    }
                    if (dayCounter > daysInMonth) break
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors()
                ) {
                    Text("Закрыть")
                }
            }
        }
    }
}
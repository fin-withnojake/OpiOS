package com.example.opios.presentation.schedule.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.schedule.SearchResult
import com.example.opios.presentation.schedule.ScheduleViewModel
import com.example.opios.presentation.schedule.utils.clearTime
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SearchDialog(
    onDismiss: () -> Unit,
    onItemClick: (SearchResult) -> Unit,
    viewModel: ScheduleViewModel
) {
    var query by remember { mutableStateOf("") }
    val results by remember { derivedStateOf { if (query.isNotBlank()) viewModel.search(query) else emptyList() } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .width(350.dp)
                .padding(AppDimens.paddingLarge),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = AppDimens.paddingLarge)
                    .padding(top = AppDimens.paddingSmall, bottom = AppDimens.paddingSmall)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Поиск пар", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppDimens.paddingSmall),
                    placeholder = { Text("Введите запрос") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors()
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .padding(top = AppDimens.paddingMedium)
                ) {
                    if (results.isNotEmpty()) {
                        items(results) { result ->
                            val lesson = result.lesson
                            val today = Calendar.getInstance()
                            clearTime(today)
                            val dateStr = if (result.date.timeInMillis == today.timeInMillis) {
                                "Сегодня"
                            } else {
                                SimpleDateFormat("d MMM", Locale("ru")).format(result.date.time)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onItemClick(result) }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(lesson.subject, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${lesson.teacher} • ${lesson.room} • ${lesson.time}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(dateStr, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            HorizontalDivider()
                        }
                    } else if (query.isNotBlank()) {
                        item {
                            Text(
                                "Ничего не найдено",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
package com.example.opios.presentation.schedule

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.data.local.AppDatabase
import com.example.opios.data.local.PreferencesManager
import com.example.opios.data.repository.ScheduleRepository
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.components.RefreshableLazyColumn
import com.example.opios.presentation.schedule.components.DaySection
import com.example.opios.presentation.schedule.sections.CalendarDialog
import com.example.opios.presentation.schedule.sections.SearchDialog
import com.example.opios.presentation.schedule.utils.clearTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*

@Composable
fun ScheduleScreen() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val db = AppDatabase.getInstance(application)
    val repository = ScheduleRepository(db.scheduleEntryDao())
    val preferences = remember { PreferencesManager(context) }

    // Получаем текущую группу из PreferencesManager
    val groupId = preferences.getGroupId()

    // Создаём ViewModel, пересоздаём при изменении groupId
    val viewModel = remember(groupId) {
        ScheduleViewModel(repository, groupId)
    }

    val displayedDays by viewModel.displayedDays.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var showCalendarDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    // Ожидаем появления выбранной даты в списке и плавно скроллим
    LaunchedEffect(selectedDate) {
        selectedDate?.let { targetDate ->
            var attempts = 0
            while (attempts < 20) {
                val index = displayedDays.indexOfFirst { it.date.timeInMillis == targetDate.timeInMillis }
                if (index != -1) {
                    listState.animateScrollToItem(index)
                    break
                }
                delay(50)
                attempts++
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Расписание",
            actions = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = { showCalendarDialog = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Календарь")
                    }
                    IconButton(onClick = { showSearchDialog = true }) {
                        Icon(Icons.Default.Search, contentDescription = "Поиск")
                    }
                }
            }
        )

        when (uiState) {
            is ScheduleUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ScheduleUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ошибка загрузки", color = MaterialTheme.colorScheme.error)
                        Text((uiState as ScheduleUiState.Error).message, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadSchedule() }) {
                            Text("Обновить")
                        }
                    }
                }
            }
            is ScheduleUiState.Success -> {
                if (displayedDays.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Нет занятий в ближайшее время")
                    }
                } else {
                    RefreshableLazyColumn(
                        items = displayedDays,
                        isRefreshing = isRefreshing,
                        onRefresh = {
                            coroutineScope.launch {
                                isRefreshing = true
                                viewModel.loadSchedule()
                                delay(500)
                                isRefreshing = false
                            }
                        },
                        state = listState,
                        contentPadding = PaddingValues(vertical = 8.dp),
                        key = { it.date.timeInMillis }
                    ) { day ->
                        DaySection(day)
                    }
                }
            }
        }
    }

    if (showCalendarDialog) {
        CalendarDialog(
            initialDate = selectedDate?.let {
                val cal = it.clone() as Calendar
                clearTime(cal)
                cal
            } ?: run {
                val cal = Calendar.getInstance()
                clearTime(cal)
                cal
            },
            onDateSelected = { date ->
                viewModel.selectDate(date)
                showCalendarDialog = false
            },
            onDismiss = { showCalendarDialog = false }
        )
    }

    if (showSearchDialog) {
        SearchDialog(
            onDismiss = { showSearchDialog = false },
            onItemClick = { result ->
                val dayIndex = displayedDays.indexOfFirst { it.date.timeInMillis == result.date.timeInMillis }
                if (dayIndex != -1) {
                    coroutineScope.launch {
                        listState.animateScrollToItem(dayIndex)
                    }
                }
                showSearchDialog = false
            },
            viewModel = viewModel
        )
    }
}
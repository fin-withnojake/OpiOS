package com.example.opios.presentation.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.schedule.sections.CalendarDialog
import com.example.opios.presentation.schedule.components.DaySection
import com.example.opios.presentation.schedule.sections.SearchDialog
import com.example.opios.presentation.schedule.utils.clearTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*


@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = viewModel()
) {
    val displayedDays by viewModel.displayedDays.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var showCalendarDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(selectedDate) {
        selectedDate?.let { date ->
            val index = displayedDays.indexOfFirst { it.date.timeInMillis == date.timeInMillis }
            if (index != -1) {
                listState.animateScrollToItem(index)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Расписание",
            actions = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = { showCalendarDialog = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Календарь")
                    }
                    IconButton(onClick = { showSearchDialog = true }) {
                        Icon(Icons.Default.Search, contentDescription = "Поиск")
                    }
                }
            }
        )

        // Pull-to-refresh через SwipeRefreshLayout
        AndroidView(
            factory = { context ->
                SwipeRefreshLayout(context).apply {
                    setOnRefreshListener {
                        coroutineScope.launch {
                            isRefreshing = true
                            delay(1500L)
                            viewModel.resetToToday()
                            isRefreshing = false
                        }
                    }

                    // Блокируем свайп, если список не в начале
                    setOnChildScrollUpCallback { _, _ ->
                        // Возвращаем true, если прокрутка возможна (т.е. не в начале)
                        val firstVisible = listState.firstVisibleItemIndex
                        val offset = listState.firstVisibleItemScrollOffset
                        firstVisible > 0 || offset > 0
                    }

                    val composeView = ComposeView(context).apply {
                        setContent {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                items(displayedDays) { day ->
                                    DaySection(day)
                                }
                            }
                        }
                    }
                    addView(composeView)
                }
            },
            update = { view ->
                view.isRefreshing = isRefreshing
            },
            modifier = Modifier.fillMaxSize()
        )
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
package com.example.opios.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class ScheduleViewModel : ViewModel() {
    private val _allDays = MutableStateFlow<List<ScheduleDay>>(emptyList())
    val allDays: StateFlow<List<ScheduleDay>> = _allDays.asStateFlow()

    private val _displayedDays = MutableStateFlow<List<ScheduleDay>>(emptyList())
    val displayedDays: StateFlow<List<ScheduleDay>> = _displayedDays.asStateFlow()

    private val _selectedDate = MutableStateFlow<Calendar?>(null)
    val selectedDate: StateFlow<Calendar?> = _selectedDate.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val days = ScheduleMockData.generateDays(30)
            _allDays.value = days
            filterDays()
        }
    }

    fun filterDays(selectedDate: Calendar? = null) {
        val today = Calendar.getInstance()
        clearTime(today)
        val all = _allDays.value
        val filtered = if (selectedDate != null && selectedDate.before(today)) {
            val daysFromToday = all.filter { it.date.after(today) || it.date.timeInMillis == today.timeInMillis }
            val selectedDay = all.firstOrNull { it.date.timeInMillis == selectedDate.timeInMillis }
            if (selectedDay != null) {
                (listOf(selectedDay) + daysFromToday).distinctBy { it.date.timeInMillis }.sortedBy { it.date.timeInMillis }
            } else {
                daysFromToday
            }
        } else {
            all.filter { it.date.after(today) || it.date.timeInMillis == today.timeInMillis }
        }
        _displayedDays.value = filtered
        _selectedDate.value = selectedDate
    }

    fun selectDate(date: Calendar) {
        filterDays(date)
    }

    fun resetToToday() {
        filterDays(null)
    }

    fun search(query: String): List<SearchResult> {
        if (query.isBlank()) return emptyList()
        val lower = query.lowercase()

        // Проверяем, есть ли специальный префикс "тип:"
        val typePrefix = "тип:"
        return if (lower.startsWith(typePrefix)) {
            val type = lower.removePrefix(typePrefix)
            _allDays.value.flatMap { day ->
                day.lessons.filter { it.type.lowercase().contains(type) }
                    .map { SearchResult(it, day.date) }
            }
        } else {
            // обычный поиск по тексту
            _allDays.value.flatMap { day ->
                day.lessons.filter { lesson ->
                    lesson.subject.lowercase().contains(lower) ||
                            lesson.teacher.lowercase().contains(lower) ||
                            lesson.room.lowercase().contains(lower)
                }.map { SearchResult(it, day.date) }
            }
        }
    }

    private fun clearTime(calendar: Calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
    }
}
package com.example.opios.presentation.schedule

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opios.data.local.entity.ScheduleEntryEntity
import com.example.opios.data.mapper.toDomainDays
import com.example.opios.data.repository.ScheduleRepository
import com.example.opios.presentation.schedule.utils.clearTime
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ScheduleViewModel(
    private val repository: ScheduleRepository,
    private val groupId: Int = 22102
) : ViewModel() {

    companion object {
        private const val TAG = "ScheduleVM"
        private const val START_DATE_STR = "11.05.2026"
    }

    private val _uiState = MutableStateFlow<ScheduleUiState>(ScheduleUiState.Loading)
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private val _displayedDays = MutableStateFlow<List<ScheduleDay>>(emptyList())
    val displayedDays: StateFlow<List<ScheduleDay>> = _displayedDays.asStateFlow()

    private val _selectedDate = MutableStateFlow<Calendar?>(null)
    val selectedDate: StateFlow<Calendar?> = _selectedDate.asStateFlow()

    private val dateFormatter = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    private val apiDateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    private val startDate: Calendar by lazy {
        val cal = Calendar.getInstance()
        val parts = START_DATE_STR.split(".")
        cal.set(parts[2].toInt(), parts[1].toInt() - 1, parts[0].toInt())
        clearTime(cal)
        cal
    }

    // 🔥 Вычисляем конец семестра по правилам
    private val endDate: Calendar by lazy {
        val today = Calendar.getInstance()
        clearTime(today)
        val year = today.get(Calendar.YEAR)

        val jan20 = Calendar.getInstance().apply {
            set(year, Calendar.JANUARY, 20)
            clearTime(this)
        }
        val jun20 = Calendar.getInstance().apply {
            set(year, Calendar.JUNE, 20)
            clearTime(this)
        }

        val result = when {
            today.timeInMillis >= jan20.timeInMillis && today.timeInMillis <= jun20.timeInMillis -> jun20
            today.timeInMillis < jan20.timeInMillis -> jan20
            else -> Calendar.getInstance().apply {
                set(year + 1, Calendar.JANUARY, 20)
                clearTime(this)
            }
        }

        if (result.timeInMillis < startDate.timeInMillis) {
            val copy = startDate.clone() as Calendar
            copy.add(Calendar.DAY_OF_YEAR, 1)
            copy
        } else {
            result
        }
    }

    private val daysForward: Int by lazy {
        val diff = endDate.timeInMillis - startDate.timeInMillis
        (diff / (24 * 60 * 60 * 1000)).toInt() + 1
    }

    init {
        _selectedDate.value = startDate.clone() as Calendar
        subscribeToDatabase()
        loadSchedule()
    }

    fun loadSchedule() {
        viewModelScope.launch {
            Log.d(TAG, "loadSchedule: start")
            try {
                var currentWeekStart = startDate.clone() as Calendar
                currentWeekStart.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

                val loadEndDate = startDate.clone() as Calendar
                loadEndDate.add(Calendar.DAY_OF_YEAR, daysForward)

                while (currentWeekStart.before(loadEndDate)) {
                    val dateStr = apiDateFormatter.format(currentWeekStart.time)
                    try {
                        repository.fetchAndSaveWeek(groupId, dateStr)
                        Log.d(TAG, "Week $dateStr saved")
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to fetch week $dateStr: ${e.message}")
                    }
                    currentWeekStart.add(Calendar.DAY_OF_YEAR, 7)
                }

                _uiState.value = ScheduleUiState.Success
                Log.d(TAG, "loadSchedule: success")
            } catch (e: Exception) {
                Log.e(TAG, "loadSchedule: error", e)
                _uiState.value = ScheduleUiState.Error(e.message ?: "Ошибка загрузки")
            }
        }
    }

    private fun subscribeToDatabase() {
        viewModelScope.launch {
            val fromDate = dateFormatter.format(startDate.time)

            repository.getScheduleFromDate(groupId, fromDate)
                .catch { e ->
                    Log.e(TAG, "subscribeToDatabase: error", e)
                    _uiState.value = ScheduleUiState.Error(e.message ?: "Ошибка чтения БД")
                }
                .collect { entries ->
                    Log.d(TAG, "subscribeToDatabase: collected ${entries.size} entries")
                    val days = entries.toDomainDays()
                    val localEndDate = startDate.clone() as Calendar
                    localEndDate.add(Calendar.DAY_OF_YEAR, daysForward)
                    val allDaysWithEmpty = generateEmptyDaysUntil(localEndDate, days)
                    _displayedDays.value = allDaysWithEmpty
                    if (_uiState.value is ScheduleUiState.Error && allDaysWithEmpty.isNotEmpty()) {
                        _uiState.value = ScheduleUiState.Success
                    }
                    if (_uiState.value is ScheduleUiState.Loading && allDaysWithEmpty.isNotEmpty()) {
                        _uiState.value = ScheduleUiState.Success
                    }
                }
        }
    }

    private fun generateEmptyDaysUntil(endDate: Calendar, existingDays: List<ScheduleDay>): List<ScheduleDay> {
        val result = mutableListOf<ScheduleDay>()
        val existingMap = existingDays.associateBy { it.date.timeInMillis }

        var current = startDate.clone() as Calendar
        while (!current.after(endDate)) {
            val millis = current.timeInMillis
            val day = existingMap[millis] ?: ScheduleDay(
                date = current.clone() as Calendar,
                dateString = SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(current.time),
                lessons = emptyList()
            )
            result.add(day)
            current.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result.sortedBy { it.date.timeInMillis }
    }

    fun filterDays(selectedDate: Calendar? = null) {
        _displayedDays.value = _displayedDays.value // не меняем список
        _selectedDate.value = selectedDate ?: startDate.clone() as Calendar
    }

    fun selectDate(date: Calendar) {
        filterDays(date)
    }

    fun search(query: String): List<SearchResult> {
        if (query.isBlank()) return emptyList()
        val lower = query.lowercase()

        val typePrefix = "тип:"
        return if (lower.startsWith(typePrefix)) {
            val type = lower.removePrefix(typePrefix)
            _displayedDays.value.flatMap { day ->
                day.lessons.filter { it.type.lowercase().contains(type) }
                    .map { SearchResult(it, day.date) }
            }
        } else {
            _displayedDays.value.flatMap { day ->
                day.lessons.filter { lesson ->
                    lesson.subject.lowercase().contains(lower) ||
                            lesson.teacher.lowercase().contains(lower) ||
                            lesson.room.lowercase().contains(lower)
                }.map { SearchResult(it, day.date) }
            }
        }
    }
}

sealed class ScheduleUiState {
    object Loading : ScheduleUiState()
    object Success : ScheduleUiState()
    data class Error(val message: String) : ScheduleUiState()
}
package com.example.opios.presentation.marks

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opios.data.repository.MarksRepository
import com.example.opios.domain.model.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "MarksViewModel"

class MarksViewModel(
    private val repository: MarksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MarksUiState())
    val uiState: StateFlow<MarksUiState> = _uiState

    init {
        loadData()
        // Подписка на события синхронизации
        viewModelScope.launch {
            Log.d(TAG, "Subscribing to sync event")
            repository.syncEvent.collect {
                Log.d(TAG, "Sync event received, reloading data")
                loadData()
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Временно используем моки
                val semesters = mockSemesters // вместо repository.getAllSemestersWithSubjects()
                // val semesters = repository.getAllSemestersWithSubjects()
                val selectedKey = semesters.firstOrNull()?.key ?: ""
                val subjects = semesters.find { it.key == selectedKey }?.subjects ?: emptyList()
                _uiState.update {
                    it.copy(
                        semesters = semesters,
                        selectedSemesterKey = selectedKey,
                        subjects = subjects,
                        isLoading = false,
                        isAccountConnected = true
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading data", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка загрузки данных"
                    )
                }
            }
        }
    }

    fun selectSemester(key: String) {
        _uiState.update { state ->
            val subjects = state.semesters.find { it.key == key }?.subjects ?: emptyList()
            state.copy(
                selectedSemesterKey = key,
                subjects = subjects
            )
        }
    }

    fun openSubject(subject: Subject) {
        _uiState.update { it.copy(selectedSubject = subject, isDetailOpen = true) }
    }

    fun closeDetail() {
        _uiState.update { it.copy(selectedSubject = null, isDetailOpen = false) }
    }

    fun setSortType(sortType: SortType) {
        _uiState.update { it.copy(sortType = sortType) }
    }
}
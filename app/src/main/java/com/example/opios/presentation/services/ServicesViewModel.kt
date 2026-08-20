package com.example.opios.presentation.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ServicesViewModel : ViewModel() {

    private val _teachers = MutableStateFlow<List<Teacher>>(emptyList())
    val teachers: StateFlow<List<Teacher>> = _teachers.asStateFlow()

    private val _groupmates = MutableStateFlow<List<Groupmate>>(emptyList())
    val groupmates: StateFlow<List<Groupmate>> = _groupmates.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _currentView = MutableStateFlow<ServiceView>(ServiceView.Main)
    val currentView: StateFlow<ServiceView> = _currentView.asStateFlow()

    private val _selectedTeacher = MutableStateFlow<Teacher?>(null)
    val selectedTeacher: StateFlow<Teacher?> = _selectedTeacher.asStateFlow()

    private val _selectedGroupmate = MutableStateFlow<Groupmate?>(null)
    val selectedGroupmate: StateFlow<Groupmate?> = _selectedGroupmate.asStateFlow()

    private val _searchHistory = MutableStateFlow<List<String>>(emptyList())
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _teachers.value = ServicesMockData.teachers
            _groupmates.value = ServicesMockData.groupmates
            _currentView.value = ServiceView.Main
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(1500L)
            // Для демонстрации обновления перемешиваем списки
            _teachers.value = ServicesMockData.teachers.shuffled()
            _groupmates.value = ServicesMockData.groupmates.shuffled()
            _isRefreshing.value = false
        }
    }

    fun addSearchQuery(query: String) {
        if (query.isBlank()) return
        val newHistory = _searchHistory.value.toMutableList()
        newHistory.remove(query)
        newHistory.add(0, query)
        if (newHistory.size > 5) newHistory.removeAt(5)
        _searchHistory.value = newHistory
    }

    fun showMainView() {
        _currentView.value = ServiceView.Main
        _selectedTeacher.value = null
        _selectedGroupmate.value = null
    }

    fun showTeachersList() {
        _currentView.value = ServiceView.TeachersList
    }

    fun showGroupmatesList() {
        _currentView.value = ServiceView.GroupmatesList
    }

    fun showTeacherDetail(teacher: Teacher) {
        _selectedTeacher.value = teacher
        _currentView.value = ServiceView.TeacherDetail
    }

    fun showGroupmateDetail(groupmate: Groupmate) {
        _selectedGroupmate.value = groupmate
        _currentView.value = ServiceView.GroupmateDetail
    }

    fun goBack() {
        when (_currentView.value) {
            ServiceView.TeachersList, ServiceView.GroupmatesList -> showMainView()
            ServiceView.TeacherDetail -> showTeachersList()
            ServiceView.GroupmateDetail -> showGroupmatesList()
            else -> { /* ничего не делаем */ }
        }
    }

    fun onTeacherClick(teacher: Teacher) = showTeacherDetail(teacher)
    fun onGroupmateClick(groupmate: Groupmate) = showGroupmateDetail(groupmate)
}

enum class ServiceView {
    Main,
    TeachersList,
    TeacherDetail,
    GroupmatesList,
    GroupmateDetail
}
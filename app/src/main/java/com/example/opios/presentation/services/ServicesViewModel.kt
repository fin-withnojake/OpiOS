package com.example.opios.presentation.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opios.data.local.PreferencesManager
import com.example.opios.data.mapper.toDomain
import com.example.opios.data.repository.ServicesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ServicesViewModel(
    private val repository: ServicesRepository,
    private val preferences: PreferencesManager
) : ViewModel() {

    private val _allTeachers = MutableStateFlow<List<Teacher>>(emptyList())
    val allTeachers: StateFlow<List<Teacher>> = _allTeachers.asStateFlow()

    private val _myTeachersWithSubjects = MutableStateFlow<List<MyTeacher>>(emptyList())
    val myTeachersWithSubjects: StateFlow<List<MyTeacher>> = _myTeachersWithSubjects.asStateFlow()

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

    private val groupId: Int
        get() = preferences.getGroupId()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                repository.fetchAndSaveLecturers()
            } catch (e: Exception) { /* логируем */ }
            repository.getTeachersFlow()
                .distinctUntilChanged()
                .collectLatest { entities ->
                    _allTeachers.value = entities.map { it.toDomain() }
                }
        }

        viewModelScope.launch {
            try {
                val myList = repository.getMyTeachersWithSubjects(groupId)
                _myTeachersWithSubjects.value = myList
            } catch (e: Exception) { /* логируем */ }
        }

        viewModelScope.launch {
            try {
                repository.fetchAndSaveGroupMates(groupId)
            } catch (e: Exception) { /* логируем */ }
            repository.getGroupMatesFlow(groupId)
                .distinctUntilChanged()
                .collectLatest { entities ->
                    _groupmates.value = entities.map { it.toDomain() }
                }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                repository.fetchAndSaveLecturers()
                _allTeachers.value = repository.getTeachers().map { it.toDomain() }

                val myList = repository.getMyTeachersWithSubjects(groupId)
                _myTeachersWithSubjects.value = myList

                repository.fetchAndSaveGroupMates(groupId)
            } catch (e: Exception) { /* обработка */ }
            finally {
                _isRefreshing.value = false
            }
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

    fun showProfileDetail() {
        _currentView.value = ServiceView.ProfileDetail
    }

    fun goBack() {
        when (_currentView.value) {
            ServiceView.TeachersList, ServiceView.GroupmatesList -> showMainView()
            ServiceView.TeacherDetail -> showTeachersList()
            ServiceView.GroupmateDetail -> showGroupmatesList()
            ServiceView.ProfileDetail -> showMainView()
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
    GroupmateDetail,
    ProfileDetail
}
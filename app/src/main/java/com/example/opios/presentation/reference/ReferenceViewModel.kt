package com.example.opios.presentation.reference

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.opios.data.network.AuthManager
import com.example.opios.data.network.MoodleCourseParser
import com.example.opios.data.provider.SystemLinksProvider
import com.example.opios.data.repository.ReferenceRepository
import com.example.opios.presentation.reference.items.CourseItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ReferenceViewModel(
    application: Application,
    private val repository: ReferenceRepository,
    private val authManager: AuthManager
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllLinksFlow().collect { links ->
                Log.d("ReferenceVM", "Links collected: ${links.size}")
                _uiState.update { it.copy(links = links) }
            }
        }

        viewModelScope.launch {
            repository.getActiveWorksFlow().collect { works ->
                _uiState.update { it.copy(works = works) }
            }
        }
        viewModelScope.launch {
            repository.getAllCoursesFlow().collect { courses ->
                _uiState.update { it.copy(courses = courses) }
            }
        }

        viewModelScope.launch {
            val systemLinksAdded = prefs.getBoolean("system_links_added", false)
            // Проверяем, есть ли вообще ссылки в БД
            val existingLinks = repository.getAllLinks()
            if (existingLinks.isEmpty()) {
                // Если ссылок нет, вставляем системные (даже если флаг true)
                Log.d("ReferenceVM", "Links empty, restoring system links")
                repository.insertAllLinks(SystemLinksProvider.systemLinks)
                prefs.edit().putBoolean("system_links_added", true).apply()
            } else if (!systemLinksAdded) {
                // Первый запуск – вставляем системные
                Log.d("ReferenceVM", "First launch: inserting system links")
                repository.insertAllLinks(SystemLinksProvider.systemLinks)
                prefs.edit().putBoolean("system_links_added", true).apply()
                Log.d("ReferenceVM", "System links inserted and flag saved")
            } else {
                Log.d("ReferenceVM", "System links already added, skipping")
            }
        }

        viewModelScope.launch {
            checkAndArchive()
        }
    }

    data class UiState(
        val currentSection: String? = null,

        val works: List<WorkItem> = emptyList(),
        val currentWorkId: String? = null,
        val isAddingWork: Boolean = false,
        val filterWorkType: String? = null,
        val filterSubject: String? = null,
        val workVisibilityStates: Map<String, Boolean> = emptyMap(),

        val links: List<LinkItem> = emptyList(),
        val currentLinkId: String? = null,
        val isAddingLink: Boolean = false,
        val filterLinkSubject: String? = null,
        val linkVisibilityStates: Map<String, Boolean> = emptyMap(),
        val selectedLinksTab: Int = 0,

        val courses: List<CourseItem> = emptyList(),
        val currentCourseId: String? = null,
        val isAddingCourse: Boolean = false,
        val filterCourseSubject: String? = null,
        val courseVisibilityStates: Map<String, Boolean> = emptyMap(),
        val isSyncingMoodle: Boolean = false,
        val moodleSyncError: String? = null,

        val archiveFilterType: String? = null,
        val archiveFilterSubject: String? = null,
        val showArchiveFilterDialog: Boolean = false,
        val tempArchiveFilterType: String? = null,
        val tempArchiveFilterSubject: String? = null,

        val showFilterDialog: Boolean = false,
        val showCourseFilterDialog: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val itemToDelete: Pair<String, String>? = null,

        val tempFilterWorkType: String? = null,
        val tempFilterSubject: String? = null,
        val tempFilterLinkSubject: String? = null,
        val tempFilterCourseSubject: String? = null
    )

    // ---- Синхронизация с Moodle ----
    fun syncMoodleCourses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingMoodle = true, moodleSyncError = null) }
            try {
                val isMoodleConnected = prefs.getBoolean("moodle_account_connected", false)
                if (!isMoodleConnected) {
                    _uiState.update { it.copy(isSyncingMoodle = false, moodleSyncError = "Аккаунт Moodle не привязан") }
                    return@launch
                }

                val parser = MoodleCourseParser(authManager)
                val moodleCourses = parser.fetchMoodleCourses()
                if (moodleCourses.isEmpty()) {
                    _uiState.update { it.copy(isSyncingMoodle = false, moodleSyncError = "Не удалось получить курсы из Moodle") }
                    return@launch
                }

                repository.deleteAllMoodleCourses()
                repository.insertAllCourses(moodleCourses)

                _uiState.update { it.copy(isSyncingMoodle = false, moodleSyncError = null) }
            } catch (e: Exception) {
                Log.e("ReferenceVM", "Error syncing Moodle courses", e)
                _uiState.update { it.copy(isSyncingMoodle = false, moodleSyncError = e.message ?: "Ошибка синхронизации") }
            }
        }
    }

    // ---- Navigation ----
    fun navigateToSection(sectionId: String) {
        val current = _uiState.value.currentSection
        if (current != null && current != sectionId) {
            resetFiltersForSection(current)
        }
        _uiState.update { it.copy(currentSection = sectionId) }
    }

    fun navigateBack() {
        val current = _uiState.value.currentSection
        if (current != null) {
            resetFiltersForSection(current)
        }
        _uiState.update { it.copy(currentSection = null) }
    }

    private fun resetFiltersForSection(sectionId: String) {
        when (sectionId) {
            "works" -> {
                _uiState.update {
                    it.copy(
                        filterWorkType = null,
                        filterSubject = null
                    )
                }
            }
            "links" -> {
                _uiState.update {
                    it.copy(
                        filterLinkSubject = null,
                        selectedLinksTab = 0
                    )
                }
            }
            "courses" -> {
                _uiState.update {
                    it.copy(
                        filterCourseSubject = null
                    )
                }
            }
            "archive" -> {
                _uiState.update {
                    it.copy(
                        archiveFilterType = null,
                        archiveFilterSubject = null
                    )
                }
            }
        }
    }

    // ---- Works ----
    fun startAddingWork() {
        _uiState.update { it.copy(isAddingWork = true, currentWorkId = null) }
    }

    fun cancelWorkForm() {
        _uiState.update { it.copy(isAddingWork = false, currentWorkId = null) }
    }

    fun saveWork(work: WorkItem) {
        val current = _uiState.value
        viewModelScope.launch {
            if (current.isAddingWork) {
                repository.insertWork(work)
                val newVisibility = current.workVisibilityStates.toMutableMap().apply {
                    this[work.id] = false
                }
                _uiState.update {
                    it.copy(
                        works = current.works + work,
                        workVisibilityStates = newVisibility,
                        isAddingWork = false
                    )
                }
                delay(500)
                val updatedMap = _uiState.value.workVisibilityStates.toMutableMap()
                updatedMap[work.id] = true
                _uiState.update { it.copy(workVisibilityStates = updatedMap) }
            } else {
                repository.updateWork(work)
                val newWorks = current.works.map { if (it.id == work.id) work else it }
                _uiState.update {
                    it.copy(
                        works = newWorks,
                        currentWorkId = null
                    )
                }
            }
        }
    }

    fun editWork(workId: String) {
        _uiState.update { it.copy(currentWorkId = workId, isAddingWork = false) }
    }

    fun toggleWorkStatus(workId: String) {
        viewModelScope.launch {
            val work = _uiState.value.works.find { it.id == workId } ?: return@launch
            val updatedWork = work.copy(status = !work.status)
            repository.updateWork(updatedWork)
            val newWorks = _uiState.value.works.map { if (it.id == workId) updatedWork else it }
            _uiState.update { it.copy(works = newWorks) }
        }
    }

    fun requestDeleteWork(workId: String) {
        _uiState.update {
            it.copy(showDeleteDialog = true, itemToDelete = "works" to workId)
        }
    }

    private suspend fun checkAndArchive() {
        val currentDate = Calendar.getInstance()
        val year = currentDate.get(Calendar.YEAR)
        val month = currentDate.get(Calendar.MONTH)

        val archiveMonths = listOf(1, 6)
        val shouldArchive = archiveMonths.any { it == month && currentDate.get(Calendar.DAY_OF_MONTH) <= 5 }

        if (!shouldArchive) return

        val lastCheckKey = "last_archive_${year}_$month"
        val lastCheck = prefs.getString(lastCheckKey, null)
        if (lastCheck != null) return

        val works = _uiState.value.works.filter { !it.isArchived }
        val toArchive = works.filter { work ->
            work.dueDate != null && isDueDateInPastSemester(work.dueDate!!, year, month)
        }

        if (toArchive.isNotEmpty()) {
            toArchive.forEach { work ->
                val archivedWork = work.copy(isArchived = true)
                repository.updateWork(archivedWork)
            }
            val updatedWorks = _uiState.value.works.map { work ->
                if (toArchive.any { it.id == work.id }) work.copy(isArchived = true) else work
            }
            _uiState.update { it.copy(works = updatedWorks) }
        }

        prefs.edit().putString(lastCheckKey, "done").apply()
    }

    private fun isDueDateInPastSemester(dueDate: String, currentYear: Int, currentMonth: Int): Boolean {
        val format = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val date = format.parse(dueDate) ?: return false
        val cal = Calendar.getInstance().apply { time = date }
        val workYear = cal.get(Calendar.YEAR)
        val workMonth = cal.get(Calendar.MONTH)

        return if (currentMonth == 1) {
            (workYear == currentYear - 1 && workMonth in 8..11) ||
                    (workYear == currentYear && workMonth in 0..0)
        } else if (currentMonth == 6) {
            workYear == currentYear && workMonth in 1..5
        } else false
    }

    // ---- Links ----
    fun selectLinksTab(index: Int) {
        _uiState.update { it.copy(selectedLinksTab = index) }
    }

    fun startAddingLink() {
        _uiState.update { it.copy(isAddingLink = true, currentLinkId = null) }
    }

    fun cancelLinkForm() {
        _uiState.update { it.copy(isAddingLink = false, currentLinkId = null) }
    }

    fun saveLink(link: LinkItem) {
        val current = _uiState.value
        viewModelScope.launch {
            if (current.isAddingLink) {
                val newLink = link.copy(isDefault = false)
                repository.insertLink(newLink)
                val newVisibility = current.linkVisibilityStates.toMutableMap().apply {
                    this[newLink.id] = false
                }
                _uiState.update {
                    it.copy(
                        links = current.links + newLink,
                        linkVisibilityStates = newVisibility,
                        isAddingLink = false
                    )
                }
                delay(500)
                val updatedMap = _uiState.value.linkVisibilityStates.toMutableMap()
                updatedMap[newLink.id] = true
                _uiState.update { it.copy(linkVisibilityStates = updatedMap) }
            } else {
                repository.updateLink(link)
                val newLinks = current.links.map { if (it.id == link.id) link else it }
                _uiState.update {
                    it.copy(
                        links = newLinks,
                        currentLinkId = null
                    )
                }
            }
        }
    }

    fun editLink(linkId: String) {
        _uiState.update { it.copy(currentLinkId = linkId, isAddingLink = false) }
    }

    fun requestDeleteLink(linkId: String) {
        _uiState.update {
            it.copy(showDeleteDialog = true, itemToDelete = "links" to linkId)
        }
    }

    // ---- Courses ----
    fun startAddingCourse() {
        _uiState.update { it.copy(isAddingCourse = true, currentCourseId = null) }
    }

    fun cancelCourseForm() {
        _uiState.update { it.copy(isAddingCourse = false, currentCourseId = null) }
    }

    fun saveCourse(course: CourseItem) {
        val current = _uiState.value
        viewModelScope.launch {
            if (current.isAddingCourse) {
                repository.insertCourse(course)
                val newVisibility = current.courseVisibilityStates.toMutableMap().apply {
                    this[course.id] = false
                }
                _uiState.update {
                    it.copy(
                        courses = current.courses + course,
                        courseVisibilityStates = newVisibility,
                        isAddingCourse = false
                    )
                }
                delay(500)
                val updatedMap = _uiState.value.courseVisibilityStates.toMutableMap()
                updatedMap[course.id] = true
                _uiState.update { it.copy(courseVisibilityStates = updatedMap) }
            } else {
                repository.updateCourse(course)
                val newCourses = current.courses.map { if (it.id == course.id) course else it }
                _uiState.update {
                    it.copy(
                        courses = newCourses,
                        currentCourseId = null
                    )
                }
            }
        }
    }

    fun editCourse(courseId: String) {
        _uiState.update { it.copy(currentCourseId = courseId, isAddingCourse = false) }
    }

    fun requestDeleteCourse(courseId: String) {
        _uiState.update {
            it.copy(showDeleteDialog = true, itemToDelete = "courses" to courseId)
        }
    }

    // ---- Delete ----
    fun confirmDelete() {
        val item = _uiState.value.itemToDelete ?: return
        val (type, id) = item

        _uiState.update { it.copy(showDeleteDialog = false, itemToDelete = null) }

        viewModelScope.launch {
            when (type) {
                "works" -> {
                    val work = _uiState.value.works.find { it.id == id } ?: return@launch
                    repository.deleteWork(work)
                    val currentVisibility = _uiState.value.workVisibilityStates.toMutableMap()
                    currentVisibility[id] = false
                    _uiState.update { it.copy(workVisibilityStates = currentVisibility) }
                    delay(500)
                    val newWorks = _uiState.value.works.filter { it.id != id }
                    val newVis = _uiState.value.workVisibilityStates.toMutableMap().apply { remove(id) }
                    _uiState.update {
                        it.copy(
                            works = newWorks,
                            workVisibilityStates = newVis
                        )
                    }
                }
                "links" -> {
                    val link = _uiState.value.links.find { it.id == id } ?: return@launch
                    repository.deleteLink(link)
                    val currentVisibility = _uiState.value.linkVisibilityStates.toMutableMap()
                    currentVisibility[id] = false
                    _uiState.update { it.copy(linkVisibilityStates = currentVisibility) }
                    delay(500)
                    val newLinks = _uiState.value.links.filter { it.id != id }
                    val newVis = _uiState.value.linkVisibilityStates.toMutableMap().apply { remove(id) }
                    _uiState.update {
                        it.copy(
                            links = newLinks,
                            linkVisibilityStates = newVis
                        )
                    }
                }
                "courses" -> {
                    val course = _uiState.value.courses.find { it.id == id } ?: return@launch
                    repository.deleteCourse(course)
                    val currentVisibility = _uiState.value.courseVisibilityStates.toMutableMap()
                    currentVisibility[id] = false
                    _uiState.update { it.copy(courseVisibilityStates = currentVisibility) }
                    delay(500)
                    val newCourses = _uiState.value.courses.filter { it.id != id }
                    val newVis = _uiState.value.courseVisibilityStates.toMutableMap().apply { remove(id) }
                    _uiState.update {
                        it.copy(
                            courses = newCourses,
                            courseVisibilityStates = newVis
                        )
                    }
                }
            }
        }
    }

    fun cancelDelete() {
        _uiState.update {
            it.copy(showDeleteDialog = false, itemToDelete = null)
        }
    }

    // ---- Filters (Works, Links) ----
    fun openFilter() {
        val state = _uiState.value
        _uiState.update {
            it.copy(
                showFilterDialog = true,
                tempFilterWorkType = state.filterWorkType,
                tempFilterSubject = state.filterSubject,
                tempFilterLinkSubject = state.filterLinkSubject
            )
        }
    }

    fun applyFilter(workType: String?, subject: String?, linkSubject: String?) {
        _uiState.update {
            it.copy(
                filterWorkType = workType,
                filterSubject = subject,
                filterLinkSubject = linkSubject,
                showFilterDialog = false
            )
        }
    }

    fun dismissFilter() {
        _uiState.update { it.copy(showFilterDialog = false) }
    }

    fun setTempFilterWorkType(value: String?) {
        _uiState.update { it.copy(tempFilterWorkType = value) }
    }

    fun setTempFilterSubject(value: String?) {
        _uiState.update { it.copy(tempFilterSubject = value) }
    }

    fun setTempFilterLinkSubject(value: String?) {
        _uiState.update { it.copy(tempFilterLinkSubject = value) }
    }

    // ---- Course filter ----
    fun openCourseFilter() {
        _uiState.update {
            it.copy(
                showCourseFilterDialog = true,
                tempFilterCourseSubject = it.filterCourseSubject
            )
        }
    }

    fun applyCourseFilter(subject: String?) {
        _uiState.update {
            it.copy(
                filterCourseSubject = subject,
                showCourseFilterDialog = false
            )
        }
    }

    fun dismissCourseFilter() {
        _uiState.update { it.copy(showCourseFilterDialog = false) }
    }

    fun setTempFilterCourseSubject(value: String?) {
        _uiState.update { it.copy(tempFilterCourseSubject = value) }
    }

    // ---- Archive filter ----
    fun openArchiveFilter() {
        _uiState.update {
            it.copy(
                showArchiveFilterDialog = true,
                tempArchiveFilterType = it.archiveFilterType,
                tempArchiveFilterSubject = it.archiveFilterSubject
            )
        }
    }

    fun applyArchiveFilter(type: String?, subject: String?) {
        _uiState.update {
            it.copy(
                archiveFilterType = type,
                archiveFilterSubject = subject,
                showArchiveFilterDialog = false
            )
        }
    }

    fun dismissArchiveFilter() {
        _uiState.update { it.copy(showArchiveFilterDialog = false) }
    }

    fun setTempArchiveFilterType(value: String?) {
        _uiState.update { it.copy(tempArchiveFilterType = value) }
    }

    fun setTempArchiveFilterSubject(value: String?) {
        _uiState.update { it.copy(tempArchiveFilterSubject = value) }
    }

    fun handleBackPress(): Boolean {
        val state = _uiState.value
        return when {
            state.isAddingWork || state.currentWorkId != null -> {
                cancelWorkForm()
                true
            }
            state.isAddingLink || state.currentLinkId != null -> {
                cancelLinkForm()
                true
            }
            state.isAddingCourse || state.currentCourseId != null -> {
                cancelCourseForm()
                true
            }
            state.currentSection != null -> {
                navigateBack()
                true
            }
            else -> false
        }
    }
    // ---- Получение списков для фильтров из реальных данных ----
    fun getSubjectsFromWorks(): List<String> {
        return _uiState.value.works.map { it.subject }.distinct().sorted()
    }

    fun getSubjectsFromLinks(): List<String> {
        return _uiState.value.links.map { it.subject }.distinct().sorted()
    }

    fun getSubjectsFromCourses(): List<String> {
        return _uiState.value.courses.map { it.subject }.distinct().sorted()
    }

    fun getWorkTypes(): List<String> {
        return _uiState.value.works.map { it.title }.distinct().sorted()
    }
}
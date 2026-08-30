package com.example.opios.presentation.marks

import com.example.opios.domain.model.Semester
import com.example.opios.domain.model.Subject

data class MarksUiState(
    val semesters: List<Semester> = emptyList(),
    val selectedSemesterKey: String = "",
    val subjects: List<Subject> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAccountConnected: Boolean = false,
    val sortType: SortType = SortType.ALPHABETICAL,
    val selectedSubject: Subject? = null,
    val isDetailOpen: Boolean = false
)

enum class SortType {
    ALPHABETICAL,      // по названию (А–Я)
    SCORE_ASC,         // по баллам (от низких к высоким)
    SCORE_DESC         // по баллам (от высоких к низким)
}
package com.example.opios.presentation.onboarding

import androidx.lifecycle.ViewModel
import com.example.opios.data.local.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class OnboardingViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    fun nextPage() {
        _state.update { it.copy(currentPage = it.currentPage + 1) }
    }

    fun previousPage() {
        _state.update { it.copy(currentPage = it.currentPage - 1) }
    }

    fun goToPage(page: Int) {
        _state.update { it.copy(currentPage = page) }
    }

    fun performAction() {
        _state.update { it.copy(hasPerformedAction = true) }
    }

    fun finish() {
        preferencesManager.setOnboardingCompleted(true)
    }

    fun skip() {
        preferencesManager.setOnboardingCompleted(true)
    }
}
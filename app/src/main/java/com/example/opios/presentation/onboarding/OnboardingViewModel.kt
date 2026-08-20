package com.example.opios.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opios.data.local.PreferencesManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(
        OnboardingState(currentPage = preferencesManager.getOnboardingPage())
    )
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    fun nextPage() {
        val newPage = state.value.currentPage + 1
        _state.update { it.copy(currentPage = newPage) }
        preferencesManager.setOnboardingPage(newPage)
    }

    fun previousPage() {
        val newPage = state.value.currentPage - 1
        _state.update { it.copy(currentPage = newPage) }
        preferencesManager.setOnboardingPage(newPage)
    }

    fun goToPage(page: Int) {
        _state.update { it.copy(currentPage = page) }
        preferencesManager.setOnboardingPage(page)
    }

    // Действия с обработкой ошибок
    fun connectVuzAccount() {
        performAction("vuz") { /* здесь логика подключения к вузу */ }
    }

    fun connectDrive() {
        performAction("drive") { /* здесь логика подключения к Google Drive */ }
    }

    fun connectMoodle() {
        performAction("moodle") { /* здесь логика подключения к Moodle */ }
    }

    private fun performAction(actionType: String, block: suspend () -> Unit) {
        if (state.value.isLoading) return // защита от повторных нажатий

        viewModelScope.launch {
            // Показываем загрузку
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                // Выполняем действие (заглушка с задержкой)
                block()
                // Если успешно — помечаем, что действие выполнено
                _state.update { it.copy(hasPerformedAction = true, isLoading = false) }
                // В реальном проекте здесь можно сохранить состояние подключения в PreferencesManager
            } catch (e: Exception) {
                // Ошибка — показываем сообщение, не считаем действие выполненным
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = when (actionType) {
                            "vuz" -> "Не удалось войти в аккаунт вуза"
                            "drive" -> "Не удалось подключить Google Drive"
                            "moodle" -> "Не удалось подключить Moodle"
                            else -> "Ошибка подключения"
                        }
                    )
                }
            }
        }
    }

    // Заглушка для примера — имитируем успех или ошибку
    // Можно будет заменить на реальные вызовы API
    suspend fun mockConnection(success: Boolean = true) {
        delay(1500) // имитация задержки сети
        if (!success) throw Exception("Mock error")
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun finish() {
        preferencesManager.setOnboardingCompleted(true)
        preferencesManager.setOnboardingPage(0)
    }

    fun skip() {
        preferencesManager.setOnboardingCompleted(true)
        preferencesManager.setOnboardingPage(0)
    }
}
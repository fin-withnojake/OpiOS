package com.example.opios.presentation.onboarding

data class OnboardingState(
    val currentPage: Int = 0,
    val hasPerformedAction: Boolean = false
)
package com.example.opios.presentation.common.theme

import androidx.compose.runtime.compositionLocalOf

/**
 * CompositionLocal для хранения текущего состояния тёмной темы.
 * Позволяет динамически обновлять тему без перезапуска Activity.
 */
val LocalDarkTheme = compositionLocalOf { false }
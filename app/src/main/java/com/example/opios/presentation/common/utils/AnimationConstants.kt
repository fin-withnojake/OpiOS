package com.example.opios.presentation.common.utils

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith

// Для переходов между вкладками (затухание)
fun fadeEnterTransition() = fadeIn(animationSpec = tween(300))
fun fadeExitTransition() = fadeOut(animationSpec = tween(300))

// Для появления/исчезновения карточек внутри экрана
fun itemEnterTransition() = fadeIn(animationSpec = tween(400)) +
        scaleIn(initialScale = 0.5f, animationSpec = tween(400))

fun itemExitTransition() = fadeOut(animationSpec = tween(350)) +
        scaleOut(targetScale = 0.5f, animationSpec = tween(350))

// Для перехода между основным экраном и подэкраном (слайд)
fun detailSlideInSpec(): AnimationSpec<Float> = tween(durationMillis = 350)

fun detailSlideOutSpec(): AnimationSpec<Float> = tween(durationMillis = 350)

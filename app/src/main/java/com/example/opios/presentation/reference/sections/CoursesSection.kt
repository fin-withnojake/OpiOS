package com.example.opios.presentation.reference.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.utils.itemEnterTransition
import com.example.opios.presentation.common.utils.itemExitTransition
import com.example.opios.presentation.reference.CourseItem
import com.example.opios.presentation.reference.components.CourseCard

@Composable
fun CoursesSection(
    courses: List<CourseItem>,
    filterSubject: String?,
    onEdit: (String) -> Unit,
    onDeleteRequest: (String) -> Unit,
    visibilityStates: Map<String, Boolean>
) {
    val filteredCourses = courses.filter { course ->
        filterSubject == null || course.subject == filterSubject
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(AppDimens.paddingLarge),
        verticalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall)
    ) {
        items(filteredCourses, key = { it.id }) { course ->
            val isVisible = visibilityStates[course.id] ?: true

            AnimatedVisibility(
                visible = isVisible,
                enter = itemEnterTransition(),
                exit = itemExitTransition(),
                modifier = Modifier.animateContentSize()
            ) {
                CourseCard(
                    course = course,
                    onEdit = { onEdit(course.id) },
                    onDeleteRequest = { onDeleteRequest(course.id) },
                    onOpenLink = { /* контекст внутри CourseCard */ }
                )
            }
        }
    }
}
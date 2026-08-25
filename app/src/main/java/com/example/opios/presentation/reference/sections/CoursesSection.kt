package com.example.opios.presentation.reference.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.utils.itemEnterTransition
import com.example.opios.presentation.common.utils.itemExitTransition
import com.example.opios.presentation.reference.items.CourseItem
import com.example.opios.presentation.reference.components.CourseCard

@Composable
fun CoursesSection(
    courses: List<CourseItem>,
    filterSubject: String?,
    onEdit: (String) -> Unit,
    onDeleteRequest: (String) -> Unit,
    visibilityStates: Map<String, Boolean>,
    isSyncing: Boolean = false
) {
    val filteredCourses = courses.filter { course ->
        filterSubject == null || course.subject == filterSubject
    }

    if (isSyncing) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (filteredCourses.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (courses.isEmpty()) {
                    "У вас пока нет курсов.\nДобавьте первый или синхронизируйте с Moodle"
                } else {
                    "Нет курсов, соответствующих фильтру"
                },
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = AppDimens.paddingLarge,
                vertical = AppDimens.paddingLarge
            ),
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
}
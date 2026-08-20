package com.example.opios.presentation.reference.sections

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.utils.itemEnterTransition
import com.example.opios.presentation.common.utils.itemExitTransition
import com.example.opios.presentation.reference.WorkItem
import com.example.opios.presentation.reference.components.WorkCard
import com.example.opios.presentation.reference.utils.getDaysUntilDeadline

@Composable
fun WorksSection(
    works: List<WorkItem>,
    filterWorkType: String?,
    filterSubject: String?,
    onToggleStatus: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDeleteRequest: (String) -> Unit,
    visibilityStates: Map<String, Boolean>
) {
    val context = LocalContext.current

    val filteredWorks = works.filter { work ->
        !work.isArchived &&
                (filterWorkType == null || work.title.startsWith(filterWorkType)) &&
                (filterSubject == null || work.subject == filterSubject)
    }

    val sortedWorks = filteredWorks.sortedWith(
        compareBy<WorkItem>(
            { it.status },
            { getDaysUntilDeadline(it.dueDate) ?: Int.MAX_VALUE }
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(AppDimens.paddingLarge),
        verticalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall)
    ) {
        items(sortedWorks, key = { it.id }) { work ->
            val isVisible = visibilityStates[work.id] ?: true

            AnimatedVisibility(
                visible = isVisible,
                enter = itemEnterTransition(),
                exit = itemExitTransition(),
                modifier = Modifier.animateContentSize()
            ) {
                WorkCard(
                    work = work,
                    onToggleStatus = { onToggleStatus(work.id) },
                    onEdit = { onEdit(work.id) },
                    onDeleteRequest = { onDeleteRequest(work.id) },
                    onOpenLink = {
                        work.fileUrl?.let { url ->
                            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                        }
                    }
                )
            }
        }
    }
}
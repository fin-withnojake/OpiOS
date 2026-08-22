package com.example.opios.presentation.reference.sections

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.opios.presentation.common.theme.AppDimens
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
                (filterWorkType == null || work.title.contains(filterWorkType, ignoreCase = true)) &&
                (filterSubject == null || work.subject == filterSubject)
    }

    val sortedWorks = filteredWorks.sortedWith(
        compareBy<WorkItem>(
            { it.status },
            { getDaysUntilDeadline(it.dueDate) ?: Int.MAX_VALUE }
        )
    )

    if (sortedWorks.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (works.none { !it.isArchived }) {
                    "У вас пока нет работ.\nДобавьте первую!"
                } else {
                    "Нет работ, соответствующих фильтру"
                },
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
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
            items(sortedWorks, key = { it.id }) { work ->
                val isVisible = visibilityStates[work.id] ?: true

                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.5f, animationSpec = tween(400)),
                    exit = fadeOut(animationSpec = tween(350)) + scaleOut(targetScale = 0.5f, animationSpec = tween(350)),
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
}
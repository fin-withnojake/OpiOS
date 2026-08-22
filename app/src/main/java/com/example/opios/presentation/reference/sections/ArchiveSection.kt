package com.example.opios.presentation.reference.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.common.utils.itemEnterTransition
import com.example.opios.presentation.common.utils.itemExitTransition
import com.example.opios.presentation.reference.WorkItem
import com.example.opios.presentation.reference.components.ArchiveCard
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ArchiveSection(
    archivedWorks: List<WorkItem>,
    filterType: String?,
    filterSubject: String?,
    onOpenLink: (String) -> Unit
) {
    val filtered = archivedWorks.filter { work ->
        (filterType == null || work.title.startsWith(filterType)) &&
                (filterSubject == null || work.subject == filterSubject)
    }

    val sorted = filtered.sortedWith(
        compareByDescending<WorkItem> { work ->
            try {
                val format = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                format.parse(work.dueDate)?.time ?: 0L
            } catch (e: Exception) {
                0L
            }
        }
    )

    if (sorted.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Архив пуст",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
            items(sorted, key = { it.id }) { work ->
                AnimatedVisibility(
                    visible = true, // всегда видимы, но анимация появляется при добавлении в список
                    enter = itemEnterTransition(),
                    exit = itemExitTransition(),
                    modifier = Modifier.animateContentSize()
                ) {
                    ArchiveCard(
                        work = work,
                        onOpenLink = { onOpenLink(work.fileUrl ?: "") }
                    )
                }
            }
        }
    }
}
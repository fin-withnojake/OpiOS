package com.example.opios.presentation.reference.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.reference.items.CourseItem

@Composable
fun CourseCard(
    course: CourseItem,
    onEdit: () -> Unit,
    onDeleteRequest: () -> Unit,
    onOpenLink: () -> Unit
) {
    val context = LocalContext.current

    AppCard(
        onClick = { onOpenLink() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(course.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    if (course.isFromMoodle) {
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = "Из Moodle",
                            modifier = Modifier
                                .size(16.dp)
                                .padding(start = 4.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Moodle",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }
                }
                Text(course.subject, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LinearProgressIndicator(
                    progress = course.progress / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .padding(top = AppDimens.paddingSmall),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    "${course.progress}%",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = AppDimens.paddingSmall)
                )
                Text(
                    course.url,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onOpenLink() }
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(AppDimens.iconButtonSize)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Редактировать",
                        modifier = Modifier.size(AppDimens.iconButtonIconSize)
                    )
                }
                IconButton(
                    onClick = onDeleteRequest,
                    modifier = Modifier.size(AppDimens.iconButtonSize)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить",
                        modifier = Modifier.size(AppDimens.iconButtonIconSize)
                    )
                }
            }
        }
    }
}
package com.example.opios.presentation.reference.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.reference.ReferenceSection

@Composable
fun MainSectionsList(
    sections: List<ReferenceSection>,
    onSectionClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(AppDimens.paddingLarge),
        verticalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium)
    ) {
        items(sections) { section ->
            SectionCard(section, onClick = { onSectionClick(section.id) })
        }
    }
}

@Composable
fun SectionCard(section: ReferenceSection, onClick: () -> Unit) {
    AppCard(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = section.icon,
                contentDescription = null,
                modifier = Modifier.size(AppDimens.iconLarge),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(AppDimens.paddingLarge))
            Column {
                Text(
                    text = section.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = section.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
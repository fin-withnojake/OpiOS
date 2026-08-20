package com.example.opios.presentation.services.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens
import java.util.*

enum class SortOrder { ASC, DESC, BIRTHDAY }

data class PersonSummary(
    val id: Int,
    val name: String,
    val birthday: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleList(
    people: List<PersonSummary>,
    onPersonClick: (PersonSummary) -> Unit,
    modifier: Modifier = Modifier,
    history: List<String> = emptyList(),
    onAddToHistory: (String) -> Unit = {},
    showBirthdaySort: Boolean = false
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf(SortOrder.ASC) }
    var expanded by remember { mutableStateOf(false) }

    val filtered = people.filter {
        it.name.lowercase().contains(searchQuery.lowercase())
    }

    val sortedFiltered = if (sortOrder == SortOrder.BIRTHDAY) {
        filtered.sortedBy { person ->
            person.birthday?.let { getDaysUntilNextBirthday(it) } ?: Long.MAX_VALUE
        }
    } else {
        if (sortOrder == SortOrder.ASC) {
            filtered.sortedBy { it.name }
        } else {
            filtered.sortedByDescending { it.name }
        }
    }

    Column(modifier = modifier.padding(AppDimens.paddingLarge)) {
        // Поле поиска с выпадающим меню сортировки
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                placeholder = { Text("Поиск по имени") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    // Иконка сортировки (без клика, меню открывается по клику на поле)
                    Icon(
                        Icons.Default.Sort,
                        contentDescription = "Сортировка"
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("По алфавиту (А-Я)") },
                    onClick = {
                        sortOrder = SortOrder.ASC
                        expanded = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("По алфавиту (Я-А)") },
                    onClick = {
                        sortOrder = SortOrder.DESC
                        expanded = false
                    }
                )
                if (showBirthdaySort) {
                    DropdownMenuItem(
                        text = { Text("По дню рождения (ближайшие)") },
                        onClick = {
                            sortOrder = SortOrder.BIRTHDAY
                            expanded = false
                        }
                    )
                }
            }
        }

        if (history.isNotEmpty()) {
            Spacer(modifier = Modifier.height(AppDimens.paddingSmall))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(history) { query ->
                    AssistChip(
                        onClick = { searchQuery = query },
                        label = { Text(query) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(AppDimens.paddingMedium))
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
            modifier = Modifier.fillMaxSize()
        ) {
            items(sortedFiltered) { person ->
                AppCard(
                    onClick = {
                        if (searchQuery.isNotBlank()) {
                            onAddToHistory(searchQuery)
                        }
                        onPersonClick(person)
                    }
                ) {
                    Text(
                        text = person.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            if (sortedFiltered.isEmpty()) {
                item {
                    Text(
                        text = "Ничего не найдено",
                        modifier = Modifier.padding(AppDimens.paddingLarge),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun getDaysUntilNextBirthday(birthdayStr: String): Long {
    try {
        val parts = birthdayStr.split(".")
        val day = parts[0].toInt()
        val month = parts[1].toInt()
        val now = Calendar.getInstance()
        val birthCalendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.MONTH, month - 1)
            set(Calendar.YEAR, now.get(Calendar.YEAR))
        }
        if (birthCalendar.timeInMillis < now.timeInMillis) {
            birthCalendar.add(Calendar.YEAR, 1)
        }
        return (birthCalendar.timeInMillis - now.timeInMillis) / (24 * 60 * 60 * 1000)
    } catch (e: Exception) {
        return Long.MAX_VALUE
    }
}
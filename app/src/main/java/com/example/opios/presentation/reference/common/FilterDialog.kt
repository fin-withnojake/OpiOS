package com.example.opios.presentation.reference.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDialog(
    showWorkType: Boolean,
    showSubject: Boolean,
    showLinkSubject: Boolean,
    workTypes: List<String>,            // реальные типы из БД
    subjects: List<String>,             // реальные предметы из БД
    currentWorkType: String?,
    currentSubject: String?,
    currentLinkSubject: String?,
    onWorkTypeChange: (String?) -> Unit,
    onSubjectChange: (String?) -> Unit,
    onLinkSubjectChange: (String?) -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit
) {
    val workTypeOptions = listOf(null) + workTypes
    val subjectOptions = listOf(null) + subjects

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .width(350.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Фильтр",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (showWorkType) {
                    FilterDropdown(
                        label = "Тип работы",
                        options = workTypeOptions,
                        displayName = { it ?: "Все типы" },
                        selected = currentWorkType,
                        onSelect = onWorkTypeChange
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (showSubject) {
                    FilterDropdown(
                        label = "Предмет",
                        options = subjectOptions,
                        displayName = { it ?: "Все предметы" },
                        selected = currentSubject,
                        onSelect = onSubjectChange
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (showLinkSubject) {
                    FilterDropdown(
                        label = "Предмет",
                        options = subjectOptions,
                        displayName = { it ?: "Все предметы" },
                        selected = currentLinkSubject,
                        onSelect = onLinkSubjectChange
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApply,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Применить")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Отмена")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> FilterDropdown(
    label: String,
    options: List<T>,
    displayName: (T) -> String,
    selected: T?,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val currentDisplayText = if (selected != null) {
        displayName(selected)
    } else {
        options.firstOrNull()?.let { displayName(it) } ?: "Все"
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = currentDisplayText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(displayName(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
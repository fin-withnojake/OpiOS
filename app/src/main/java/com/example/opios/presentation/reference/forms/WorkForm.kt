package com.example.opios.presentation.reference.forms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.reference.ReferenceMockData
import com.example.opios.presentation.reference.WorkItem
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkForm(
    initialWork: WorkItem?,
    onSave: (WorkItem) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(initialWork?.title ?: "") }
    var subject by remember { mutableStateOf(initialWork?.subject ?: "") }
    var dueDate by remember { mutableStateOf(initialWork?.dueDate ?: "") }
    var fileUrl by remember { mutableStateOf(initialWork?.fileUrl ?: "") }
    var status by remember { mutableStateOf(initialWork?.status ?: false) }
    var description by remember { mutableStateOf(initialWork?.description ?: "") }

    var workTypeExpanded by remember { mutableStateOf(false) }
    val workTypes = ReferenceMockData.getWorkTypes()

    var subjectExpanded by remember { mutableStateOf(false) }
    val subjects = ReferenceMockData.getSubjects()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        // Тип работы
        ExposedDropdownMenuBox(
            expanded = workTypeExpanded,
            onExpandedChange = { workTypeExpanded = it }
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название работы (тип + номер)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = workTypeExpanded) }
            )
            ExposedDropdownMenu(
                expanded = workTypeExpanded,
                onDismissRequest = { workTypeExpanded = false }
            ) {
                workTypes.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = {
                            title = if (type == "Другое") "" else type
                            workTypeExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Предмет
        ExposedDropdownMenuBox(
            expanded = subjectExpanded,
            onExpandedChange = { subjectExpanded = it }
        ) {
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Предмет") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) }
            )
            ExposedDropdownMenu(
                expanded = subjectExpanded,
                onDismissRequest = { subjectExpanded = false }
            ) {
                subjects.forEach { subj ->
                    DropdownMenuItem(
                        text = { Text(subj) },
                        onClick = {
                            subject = subj
                            subjectExpanded = false
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text("Другой...") },
                    onClick = {
                        subject = ""
                        subjectExpanded = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = dueDate,
            onValueChange = { dueDate = it },
            label = { Text("Дата сдачи (ДД-ММ-ГГГГ)") }, // изменён формат
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("07-08-2026") } // изменён пример
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = fileUrl,
            onValueChange = { fileUrl = it },
            label = { Text("Ссылка на файл") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("https://drive.google.com/...") }
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание (необязательно)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Статус
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Статус: ", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.width(8.dp))
            listOf("Сдана" to true, "Не сдана" to false).forEach { (label, value) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = (value == status),
                        onClick = { status = value }
                    )
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val work = WorkItem(
                        id = initialWork?.id ?: UUID.randomUUID().toString(),
                        title = title.ifEmpty { "Новая работа" },
                        subject = subject.ifEmpty { "Без предмета" },
                        dueDate = dueDate.ifEmpty { null },
                        status = status,
                        fileUrl = fileUrl.ifEmpty { null },
                        description = description.ifEmpty { null }
                    )
                    onSave(work)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (initialWork == null) "Добавить" else "Сохранить")
            }
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Отмена")
            }
        }
    }
}
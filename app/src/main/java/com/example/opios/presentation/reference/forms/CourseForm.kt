package com.example.opios.presentation.reference.forms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.reference.CourseItem
import com.example.opios.presentation.reference.ReferenceMockData
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseForm(
    initialCourse: CourseItem?,
    onSave: (CourseItem) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(initialCourse?.title ?: "") }
    var subject by remember { mutableStateOf(initialCourse?.subject ?: "") }
    var url by remember { mutableStateOf(initialCourse?.url ?: "") }
    var progress by remember { mutableStateOf(initialCourse?.progress ?: 0) }

    var subjectExpanded by remember { mutableStateOf(false) }
    val subjects = ReferenceMockData.getSubjects()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Название курса") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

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
            value = url,
            onValueChange = { url = it },
            label = { Text("Ссылка на курс") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("https://example.com/course") }
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column {
            Text("Прогресс: $progress%", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = progress.toFloat(),
                onValueChange = { progress = it.roundToInt() },
                valueRange = 0f..100f,
                steps = 10,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val newCourse = CourseItem(
                        id = initialCourse?.id ?: UUID.randomUUID().toString(),
                        title = title.ifEmpty { "Без названия" },
                        subject = subject.ifEmpty { "Без предмета" },
                        url = url.ifEmpty { "https://example.com" },
                        progress = progress
                    )
                    onSave(newCourse)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (initialCourse == null) "Добавить" else "Сохранить")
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
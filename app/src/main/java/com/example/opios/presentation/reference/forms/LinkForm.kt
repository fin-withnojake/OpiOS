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
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opios.presentation.reference.LinkItem
import com.example.opios.presentation.reference.ReferenceMockData
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkForm(
    initialLink: LinkItem?,
    onSave: (LinkItem) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf(initialLink?.name ?: "") }
    var url by remember { mutableStateOf(initialLink?.url ?: "") }
    var subject by remember { mutableStateOf(initialLink?.subject ?: "") }
    var tag by remember { mutableStateOf(initialLink?.tag ?: "") }

    var subjectExpanded by remember { mutableStateOf(false) }
    val subjects = ReferenceMockData.getSubjects()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название ссылки") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("URL") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("https://example.com") }
        )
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
            value = tag,
            onValueChange = { tag = it },
            label = { Text("Тег") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("ГОСТ, учебник, курс...") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val newLink = LinkItem(
                        id = initialLink?.id ?: UUID.randomUUID().toString(),
                        name = name.ifEmpty { "Без названия" },
                        url = url.ifEmpty { "https://example.com" },
                        subject = subject.ifEmpty { "Без предмета" },
                        tag = tag.ifEmpty { "Без тега" }
                    )
                    onSave(newLink)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (initialLink == null) "Добавить" else "Сохранить")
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
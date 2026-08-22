package com.example.opios.presentation.reference.forms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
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
    var description by remember { mutableStateOf(initialWork?.description ?: "") }
    var status by remember { mutableStateOf(initialWork?.status ?: false) }
    var fileUrl by remember { mutableStateOf(initialWork?.fileUrl ?: "") }

    // Храним только цифры (максимум 8)
    var rawDigits by remember {
        mutableStateOf(
            initialWork?.dueDate?.takeIf { it.length == 8 && it.all { c -> c.isDigit() } } ?: ""
        )
    }

    // VisualTransformation с правильным OffsetMapping
    val dateTransformation = remember {
        object : VisualTransformation {
            override fun filter(text: AnnotatedString): TransformedText {
                // Извлекаем только цифры из введённой строки (она уже может содержать точки)
                val digits = text.text.filter { it.isDigit() }.take(8)

                // Строим отформатированную строку с точками
                val formatted = buildString {
                    for (i in digits.indices) {
                        if (i == 2 || i == 4) append('.')
                        append(digits[i])
                    }
                }

                // Сопоставление позиций между сырой строкой (digits) и отформатированной
                val offsetMapping = object : OffsetMapping {
                    override fun originalToTransformed(offset: Int): Int {
                        // offset – позиция в цифровой строке (без точек)
                        if (offset == 0) return 0
                        var digitCount = 0
                        var pos = 0
                        for (ch in formatted) {
                            if (ch == '.') {
                                pos++
                            } else {
                                if (digitCount == offset) break
                                digitCount++
                                pos++
                            }
                        }
                        return pos
                    }

                    override fun transformedToOriginal(offset: Int): Int {
                        // offset – позиция в отформатированной строке (с точками)
                        var digitCount = 0
                        var i = 0
                        while (i < offset && i < formatted.length) {
                            if (formatted[i] != '.') digitCount++
                            i++
                        }
                        return digitCount
                    }
                }

                return TransformedText(AnnotatedString(formatted), offsetMapping)
            }
        }
    }

    var subjectExpanded by remember { mutableStateOf(false) }
    val subjects = ReferenceMockData.getSubjects()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Название работы
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Название работы") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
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

        // Дата сдачи с маской
        OutlinedTextField(
            value = rawDigits,
            onValueChange = { newValue ->
                // Оставляем только цифры, максимум 8
                val digits = newValue.filter { it.isDigit() }.take(8)
                rawDigits = digits
            },
            visualTransformation = dateTransformation,
            label = { Text("Дата сдачи (ДД.ММ.ГГГГ)") },
            placeholder = { Text("23012027") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Описание
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание (необязательно)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Ссылка на файл
        OutlinedTextField(
            value = fileUrl,
            onValueChange = { fileUrl = it },
            label = { Text("Ссылка на файл (Google Drive)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("https://drive.google.com/file/d/...") }
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Кнопки
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val newWork = WorkItem(
                        id = initialWork?.id ?: UUID.randomUUID().toString(),
                        title = title.ifEmpty { "Без названия" },
                        subject = subject.ifEmpty { "Без предмета" },
                        dueDate = if (rawDigits.length == 8) rawDigits else null,
                        status = status,
                        fileUrl = fileUrl.ifEmpty { null },
                        description = description.ifEmpty { null },
                        isArchived = initialWork?.isArchived ?: false
                    )
                    onSave(newWork)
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
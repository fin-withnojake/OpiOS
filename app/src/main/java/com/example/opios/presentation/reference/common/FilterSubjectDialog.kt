package com.example.opios.presentation.reference.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.reference.ReferenceMockData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSubjectDialog(
    currentSubject: String?,
    onSubjectChange: (String?) -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit
) {
    var subjectExpanded by remember { mutableStateOf(false) }
    val subjects = listOf(null) + ReferenceMockData.getSubjects()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .width(350.dp)
                .padding(AppDimens.paddingLarge),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(AppDimens.paddingLarge)) {
                Text(
                    "Фильтр по предмету",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = AppDimens.paddingLarge)
                )

                ExposedDropdownMenuBox(
                    expanded = subjectExpanded,
                    onExpandedChange = { subjectExpanded = it }
                ) {
                    OutlinedTextField(
                        value = currentSubject ?: "Все предметы",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Предмет") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = subjectExpanded,
                        onDismissRequest = { subjectExpanded = false }
                    ) {
                        subjects.forEach { subject ->
                            DropdownMenuItem(
                                text = { Text(subject ?: "Все предметы") },
                                onClick = {
                                    onSubjectChange(subject)
                                    subjectExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(AppDimens.paddingLarge))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall)
                ) {
                    Button(
                        onClick = onApply,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Применить")
                    }
                }
                Spacer(modifier = Modifier.height(AppDimens.paddingSmall))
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
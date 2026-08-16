package com.example.opios.presentation.marks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.opios.domain.model.Subject
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.marks.components.SubjectItem
import com.example.opios.presentation.marks.sections.SubjectDetailScreen

@Composable
fun MarksScreen() {
    var selectedSemester by remember { mutableStateOf(mockSemesters.firstOrNull()) }
    var expanded by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }

    if (selectedSubject != null) {
        SubjectDetailScreen(
            subject = selectedSubject!!,
            onBack = { selectedSubject = null }
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        AppTopBar(
            title = "Зачётка",
            actions = {
                TextButton(
                    onClick = { expanded = true }
                ) {
                    Text(text = selectedSemester?.label ?: "Выберите семестр")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    mockSemesters.forEach { semester ->
                        DropdownMenuItem(
                            text = { Text(semester.label) },
                            onClick = {
                                selectedSemester = semester
                                expanded = false
                            }
                        )
                    }
                }
            }
        )

        val subjects = selectedSemester?.subjects ?: emptyList()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppDimens.paddingLarge)
        ) {
            items(subjects, key = { it.id }) { subject ->
                SubjectItem(
                    subject = subject,
                    onClick = { selectedSubject = subject }
                )
            }
        }
    }
}
package com.example.opios.presentation.marks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.opios.domain.model.DetailItem
import com.example.opios.domain.model.Subject
import com.example.opios.presentation.common.AppTopBar
import com.example.opios.presentation.marks.mockSemesters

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
        // Хедер с названием вкладки и выпадающим меню семестра
        AppTopBar(
            title = "Зачётка",
            actions = {
                TextButton(onClick = { expanded = true }) {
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

        // Список предметов
        val subjects = selectedSemester?.subjects ?: emptyList()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            items(subjects) { subject ->
                SubjectItem(
                    subject = subject,
                    onClick = { selectedSubject = subject }
                )
            }
        }
    }
}

@Composable
fun SubjectItem(subject: Subject, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = subject.examType,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(44.dp)
                    .background(
                        color = getColorForGrade(subject.grade),
                        shape = MaterialTheme.shapes.small
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = subject.grade,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun SubjectDetailScreen(subject: Subject, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        AppTopBar(
            title = subject.name,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            items(subject.details) { detail ->
                DetailItemCard(detail = detail)
            }
        }
    }
}

@Composable
fun DetailItemCard(detail: DetailItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = detail.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                Text(
                    text = detail.type,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = detail.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(44.dp)
                    .background(
                        color = getColorForGrade(detail.score),
                        shape = MaterialTheme.shapes.small
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = detail.score,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}

fun getColorForGrade(grade: String): Color {
    val num = grade.toDoubleOrNull()
    return when {
        grade.contains("Зачтено") -> Color(0xFF4CAF50)
        num != null -> when {
            num <= 60 -> Color(0xFFDB2777)
            num <= 75 -> Color(0xFFD97706)
            num <= 90 -> Color(0xFF2563EB)
            else -> Color(0xFF4CAF50)
        }
        else -> Color(0xFF4CAF50)
    }
}
package com.example.opios.presentation.services.sections

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.services.Teacher
import com.example.opios.presentation.services.common.DetailRow
import com.example.opios.presentation.services.utils.openEmail
import com.example.opios.presentation.services.utils.openPhone
import com.example.opios.presentation.services.common.PeopleList
import com.example.opios.presentation.services.common.PersonSummary

@Composable
fun TeachersSection(
    teachers: List<Teacher>,
    onTeacherClick: (Teacher) -> Unit,
    history: List<String>,
    onAddToHistory: (String) -> Unit
) {
    val people = teachers.map { PersonSummary(it.id, it.name, null) }

    PeopleList(
        people = people,
        onPersonClick = { person ->
            val teacher = teachers.find { it.id == person.id }
            teacher?.let { onTeacherClick(it) }
        },
        modifier = Modifier.fillMaxSize(),
        history = history,
        onAddToHistory = onAddToHistory,
        showBirthdaySort = false
    )
}

@Composable
fun TeacherDetailSection(
    teacher: Teacher
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    fun copyText(text: String) {
        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
    }

    AppCard(
        modifier = Modifier
            .padding(AppDimens.paddingLarge)
            .wrapContentHeight(),
        onClick = null
    ) {
        Column {
            Text(
                text = teacher.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = teacher.position,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = AppDimens.paddingSmall)
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = AppDimens.paddingMedium))
            DetailRow(
                label = "E-mail",
                value = teacher.email,
                onCopy = { copyText(it) },
                onClick = { openEmail(context, teacher.email) }
            )
            DetailRow(
                label = "Телефон",
                value = teacher.phone,
                onCopy = { copyText(it) },
                onClick = { openPhone(context, teacher.phone) }
            )
        }
    }
}
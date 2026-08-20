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
import com.example.opios.presentation.services.Groupmate
import com.example.opios.presentation.services.common.DetailRow
import com.example.opios.presentation.services.utils.openEmail
import com.example.opios.presentation.services.utils.openPhone
import com.example.opios.presentation.services.common.PeopleList
import com.example.opios.presentation.services.common.PersonSummary

@Composable
fun GroupmatesSection(
    groupmates: List<Groupmate>,
    onGroupmateClick: (Groupmate) -> Unit,
    history: List<String>,
    onAddToHistory: (String) -> Unit
) {
    val people = groupmates.map { PersonSummary(it.id, it.name, it.birthday) }

    PeopleList(
        people = people,
        onPersonClick = { person ->
            val mate = groupmates.find { it.id == person.id }
            mate?.let { onGroupmateClick(it) }
        },
        modifier = Modifier.fillMaxSize(),
        history = history,
        onAddToHistory = onAddToHistory,
        showBirthdaySort = true
    )
}

@Composable
fun GroupmateDetailSection(
    groupmate: Groupmate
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
                text = groupmate.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Дата рождения: ${groupmate.birthday}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = AppDimens.paddingSmall)
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = AppDimens.paddingMedium))
            DetailRow(
                label = "E-mail",
                value = groupmate.email,
                onCopy = { copyText(it) },
                onClick = { openEmail(context, groupmate.email) }
            )
            DetailRow(
                label = "Телефон",
                value = groupmate.phone,
                onCopy = { copyText(it) },
                onClick = { openPhone(context, groupmate.phone) }
            )
        }
    }
}
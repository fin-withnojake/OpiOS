package com.example.opios.presentation.services.sections

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.data.models.UserProfile
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens

@Composable
fun AboutMeSection(
    profile: UserProfile?,
    onClick: (() -> Unit)? = null,
    isCompact: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (isCompact) {
        // Компактная карточка (как Преподаватели / Одногруппники)
        AppCard(
            modifier = modifier
                .fillMaxWidth()
                .height(80.dp),
            onClick = onClick ?: { },
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ) {
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = AppDimens.paddingMedium)
            ) {
                if (profile == null) {
                    Text(
                        text = "О себе",
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    val genderIcon = when (profile.gender.trim()) {
                        "Мужской" -> Icons.Filled.Person
                        "Женский" -> Icons.Filled.PersonOutline
                        else -> Icons.Filled.Person
                    }
                    val iconTint = when (profile.gender.trim()) {
                        "Мужской" -> Color(0xFF2196F3)
                        "Женский" -> Color(0xFFE91E63)
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall)
                    ) {
                        Icon(
                            imageVector = genderIcon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(32.dp)
                        )
                        Column {
                            Text(
                                text = "${profile.lastName} ${profile.firstName}",
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Группа ${profile.group}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Полный вид (детальный экран) с прокруткой
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(AppDimens.paddingLarge)
        ) {
            if (profile == null) {
                Text(
                    text = "Данные не загружены. Подключите аккаунт вуза в настройках.",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // ФИО
                Text(
                    text = "${profile.lastName} ${profile.firstName} ${profile.patronymic}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

                // Дата рождения
                InfoRow(label = "Дата рождения", value = profile.birthDate)

                // Номер зачётки и группа — жирным шрифтом
                InfoRow(
                    label = "Номер зачётки",
                    value = profile.recordBookNumber,
                    valueWeight = FontWeight.Bold
                )
                InfoRow(
                    label = "Группа",
                    value = profile.group,
                    valueWeight = FontWeight.Bold
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = AppDimens.paddingSmall))
                Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

                // Институт, программа, форма, годы
                InfoRow(label = "Институт", value = profile.institute)
                InfoRow(label = "Образовательная программа", value = profile.educationalProgram)
                InfoRow(label = "Форма обучения", value = profile.studyForm)
                InfoRow(label = "Год поступления", value = profile.admissionYear)
                InfoRow(label = "Год обучения", value = profile.currentYearOfStudy)

                HorizontalDivider(modifier = Modifier.padding(vertical = AppDimens.paddingSmall))
                Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

                // Пол, статус, категория зачисления
                InfoRow(label = "Пол", value = profile.gender)
                InfoRow(label = "Статус", value = profile.status)
                InfoRow(label = "Категория зачисления", value = profile.enrollmentCategory)

                HorizontalDivider(modifier = Modifier.padding(vertical = AppDimens.paddingSmall))
                Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

                // Отношение к ВС — в самом конце
                InfoRow(label = "Отношение к ВС", value = profile.militaryStatus)

                // Добавляем немного места снизу
                Spacer(modifier = Modifier.height(AppDimens.paddingLarge))
            }
        }
    }
}

@Composable
private fun InfoRow(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    valueWeight: FontWeight = FontWeight.Normal
) {
    val displayValue = value.ifBlank { "—" }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = "$label:",
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(140.dp)
        )
        Text(
            text = displayValue,
            fontWeight = valueWeight,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
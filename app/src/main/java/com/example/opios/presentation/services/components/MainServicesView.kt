package com.example.opios.presentation.services.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.data.models.UserProfile
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.services.sections.AboutMeSection

@Composable
fun MainServicesView(
    onTeachersClick: () -> Unit,
    onGroupmatesClick: () -> Unit,
    onAboutMeClick: () -> Unit,
    profile: UserProfile? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(AppDimens.paddingLarge)
    ) {
        // Блок "Персоналии" — внешняя карточка (не кликабельна, цвет surfaceVariant)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(AppDimens.cardCornerRadius)
        ) {
            Column(modifier = Modifier.padding(AppDimens.cardPadding)) {
                Text(
                    text = "Персоналии",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(AppDimens.paddingMedium))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Внутренние карточки — теперь AppCard с явным цветом,
                    // который контрастирует с фоном surfaceVariant.
                    // Например, используем surface (чуть светлее) или secondaryContainer.
                    ServiceCard(
                        title = "Преподаватели",
                        onClick = onTeachersClick,
                        modifier = Modifier.weight(1f)
                    )
                    ServiceCard(
                        title = "Одногруппники",
                        onClick = onGroupmatesClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(AppDimens.paddingMedium))

                // Карточка "О себе" – на всю ширину
                AboutMeSection(
                    profile = profile,
                    onClick = onAboutMeClick,
                    modifier = Modifier.fillMaxWidth()
                )

            }
        }

        Spacer(modifier = Modifier.height(AppDimens.paddingLarge))

        // Блок "Финансы" — тоже внешняя карточка (не кликабельна)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(AppDimens.cardCornerRadius)
        ) {
            Column(modifier = Modifier.padding(AppDimens.cardPadding)) {
                Text(
                    text = "Финансы",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(AppDimens.paddingMedium))
                FinanceCard() // теперь тоже использует AppCard
            }
        }
    }
}

@Composable
fun ServiceCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Используем AppCard с явным цветом, чтобы отличаться от фона "Персоналии".
    // В тёмной теме surfaceVariant = #2A2A2A, а здесь используем surface = #1E1E1E,
    // но чтобы было контрастнее, можно взять secondaryContainer (если он определён)
    // или просто цвет с альфой.
    // Я предлагаю использовать surface с небольшой прозрачностью или цвет primaryContainer.
    // Для простоты используем surface с альфой 0.9, чтобы он был чуть светлее фона.
    AppCard(
        modifier = modifier.height(80.dp),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        // или можно использовать MaterialTheme.colorScheme.secondaryContainer,
        // если он есть в теме.
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun FinanceCard() {
    var revealed by remember { mutableStateOf(false) }
    val scholarshipAmount = "15 000 ₽"

    AppCard(
        onClick = { revealed = !revealed },
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        // можно использовать тот же цвет, что и ServiceCard, или другой
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 0.dp), // AppCard уже имеет padding, поэтому здесь убираем лишний
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Стипендия",
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (revealed) {
                Text(
                    text = scholarshipAmount,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(
                    text = scholarshipAmount,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.blur(4.dp)
                )
            }
        }
    }
}
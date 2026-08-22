package com.example.opios.presentation.services.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.presentation.common.components.AppCard
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.services.MyTeacher
import com.example.opios.presentation.services.Teacher

@Composable
fun TeachersWithTabs(
    allTeachers: List<Teacher>,
    myTeachers: List<MyTeacher>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onTeacherClick: (Teacher) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredMy = remember(searchQuery, myTeachers) {
        if (searchQuery.isEmpty()) myTeachers
        else myTeachers.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.subjects.any { s -> s.contains(searchQuery, ignoreCase = true) }
        }
    }
    val filteredAll = remember(searchQuery, allTeachers) {
        if (searchQuery.isEmpty()) allTeachers
        else allTeachers.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val pagerState = rememberPagerState(initialPage = selectedTab, pageCount = { 2 })

    LaunchedEffect(selectedTab) {
        pagerState.animateScrollToPage(selectedTab)
    }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != selectedTab) {
            selectedTab = pagerState.currentPage
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Поле поиска
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.paddingLarge, vertical = AppDimens.paddingSmall),
            placeholder = { Text("Поиск по имени или предмету") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors()
        )

        // Чипы-вкладки
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.paddingLarge, vertical = AppDimens.paddingSmall),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Мои преподаватели", "Все преподаватели").forEachIndexed { index, title ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    color = if (pagerState.currentPage == index) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    onClick = { selectedTab = index }
                ) {
                    Text(
                        text = title,
                        modifier = Modifier
                            .padding(vertical = 8.dp, horizontal = 16.dp)
                            .fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (pagerState.currentPage == index) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = AppDimens.paddingLarge,
                            vertical = AppDimens.paddingLarge
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium) // ← увеличенное расстояние
                    ) {
                        items(filteredMy, key = { it.id }) { myTeacher ->
                            MyTeacherCard(myTeacher) { onTeacherClick(myTeacher.toTeacher()) }
                        }
                        if (filteredMy.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (searchQuery.isNotEmpty())
                                            "По запросу \"$searchQuery\" ничего не найдено"
                                        else
                                            "У вас пока нет преподавателей",
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = AppDimens.paddingLarge,
                            vertical = AppDimens.paddingLarge
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium) // ← увеличенное расстояние
                    ) {
                        items(filteredAll, key = { it.id }) { teacher ->
                            TeacherCard(teacher) { onTeacherClick(teacher) }
                        }
                        if (filteredAll.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (searchQuery.isNotEmpty())
                                            "По запросу \"$searchQuery\" ничего не найдено"
                                        else
                                            "Список преподавателей пуст",
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherCard(teacher: Teacher, onClick: () -> Unit) {
    AppCard(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.paddingSmall) // ← уменьшенный внутренний отступ
        ) {
            Text(teacher.name, fontSize = 16.sp, style = MaterialTheme.typography.bodyLarge)
            if (teacher.position.isNotBlank()) {
                Text(teacher.position, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun MyTeacherCard(myTeacher: MyTeacher, onClick: () -> Unit) {
    AppCard(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.paddingSmall) // ← уменьшенный внутренний отступ
        ) {
            Text(myTeacher.name, fontSize = 16.sp, style = MaterialTheme.typography.bodyLarge)
            if (myTeacher.position.isNotBlank()) {
                Text(myTeacher.position, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (myTeacher.subjects.isNotEmpty()) {
                Text(
                    myTeacher.subjects.joinToString(", "),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
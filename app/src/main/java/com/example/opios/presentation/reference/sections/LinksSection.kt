package com.example.opios.presentation.reference.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opios.data.provider.SystemLinksProvider
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.reference.LinkItem
import com.example.opios.presentation.reference.components.LinkCard

@Composable
fun LinksSection(
    links: List<LinkItem>,
    filterSubject: String?,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onEdit: (String) -> Unit,
    onDeleteRequest: (String) -> Unit,
    visibilityStates: Map<String, Boolean>,
    onLinkClick: (String) -> Unit
) {
    val filtered = links.filter { link ->
        filterSubject == null || link.subject == filterSubject
    }

    // Сортируем системные ссылки по порядку из провайдера
    val orderMap = SystemLinksProvider.systemLinks.mapIndexed { index, link -> link.id to index }.toMap()
    val systemLinks = filtered
        .filter { it.isDefault }
        .sortedBy { orderMap[it.id] ?: Int.MAX_VALUE }
    val userLinks = filtered
        .filter { !it.isDefault }
        .sortedBy { it.name }
    val pages = listOf(systemLinks, userLinks)

    val pagerState = rememberPagerState(
        initialPage = selectedTab,
        pageCount = { pages.size }
    )

    LaunchedEffect(selectedTab) {
        pagerState.animateScrollToPage(selectedTab)
    }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != selectedTab) {
            onTabSelected(pagerState.currentPage)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Чипы-вкладки
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.paddingLarge, vertical = AppDimens.paddingSmall),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Ресурсы ПетрГУ", "Мои ссылки").forEachIndexed { index, title ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    color = if (pagerState.currentPage == index) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    onClick = { onTabSelected(index) }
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

        // Контент с красивой заглушкой
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val currentList = pages[page]
            val pageTitle = if (page == 0) "системных ссылок" else "пользовательских ссылок"

            if (currentList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (page == 0) {
                            "Нет системных ссылок"
                        } else {
                            "У вас пока нет пользовательских ссылок.\nДобавьте первую!"
                        },
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = AppDimens.paddingLarge,
                        vertical = AppDimens.paddingLarge
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall)
                ) {
                    items(currentList, key = { it.id }) { link ->
                        val isVisible = visibilityStates[link.id] ?: true
                        AnimatedVisibility(
                            visible = isVisible,
                            enter = fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.5f, animationSpec = tween(400)),
                            exit = fadeOut(animationSpec = tween(350)) + scaleOut(targetScale = 0.5f, animationSpec = tween(350)),
                            modifier = Modifier.animateContentSize()
                        ) {
                            LinkCard(
                                link = link,
                                onEdit = { onEdit(link.id) },
                                onDeleteRequest = { onDeleteRequest(link.id) },
                                onOpenLink = { onLinkClick(link.url) }
                            )
                        }
                    }
                }
            }
        }
    }
}
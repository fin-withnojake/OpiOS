package com.example.opios.presentation.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlinx.coroutines.launch

@Composable
fun <T> RefreshableLazyColumn(
    items: List<T>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
    key: ((T) -> Any)? = null,
    emptyContent: @Composable (() -> Unit)? = null,
    itemContent: @Composable (T) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            SwipeRefreshLayout(context).apply {
                setOnRefreshListener {
                    coroutineScope.launch {
                        onRefresh()
                    }
                }

                setOnChildScrollUpCallback { _, _ ->
                    val firstVisible = state.firstVisibleItemIndex
                    val offset = state.firstVisibleItemScrollOffset
                    firstVisible > 0 || offset > 0
                }

                val composeView = ComposeView(context).apply {
                    setContent {
                        if (items.isEmpty() && !isRefreshing && emptyContent != null) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                emptyContent()
                            }
                        } else {
                            LazyColumn(
                                state = state,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = contentPadding
                            ) {
                                items(
                                    items = items,
                                    key = key
                                ) { item ->
                                    itemContent(item)
                                }
                            }
                        }
                    }
                }
                addView(composeView)
            }
        },
        update = { view ->
            view.isRefreshing = isRefreshing
        }
    )
}
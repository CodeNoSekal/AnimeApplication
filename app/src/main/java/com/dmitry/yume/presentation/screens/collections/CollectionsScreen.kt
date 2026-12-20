package com.dmitry.yume.presentation.screens.collections

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.presentation.screens.profile.main.GuestContent
import com.dmitry.yume.presentation.screens.ErrorScreen
import androidx.paging.compose.collectAsLazyPagingItems
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.components.list.AnimeList
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch


@Composable
fun CollectionsScreen(
    onItemClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onLoginClick: () -> Unit,
    onRegistrationClick: () -> Unit,
    collectionsViewModel: CollectionsViewModel = hiltViewModel()
) {
    val session by collectionsViewModel.session.collectAsStateWithLifecycle()
    when (val current = session) {
        SessionState.Guest -> GuestContent(onLoginClick, onRegistrationClick, lists = true)
        SessionState.Loading -> androidx.compose.foundation.layout.Box(
            Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center
        ) { androidx.compose.material3.CircularProgressIndicator() }
        SessionState.Unavailable -> ErrorScreen(
            title = "Не удалось проверить вход", message = "Проверьте подключение к интернету",
            onRetry = collectionsViewModel::retry
        )
        is SessionState.Authenticated -> androidx.compose.runtime.key(current.generation, current.user.id) {
            val scope = rememberCoroutineScope()
            CollectionsContent(
                animeByTab = remember {
                    collectionsViewModel.createLists().mapValues { it.value.cachedIn(scope) }
                },
                onItemClick = onItemClick,
                onSearchClick = onSearchClick,
            )
        }
    }
}

@Composable
internal fun CollectionsContent(
    animeByTab: Map<CollectionTab, Flow<PagingData<Anime>>>,
    onItemClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    initialTab: CollectionTab = CollectionTab.FAVORITES,
) {
    val tabs = CollectionTab.entries
    val pagerState = rememberPagerState(initialPage = initialTab.ordinal) { tabs.size }
    val scope = rememberCoroutineScope()

    val density = LocalDensity.current

    val searchHeightPx = with(density) { CollectionSearchHeight.toPx() }
    var searchOffsetPx by rememberSaveable { mutableFloatStateOf(0f) }

    val connection = remember(searchHeightPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y >= 0f) return Offset.Zero

                val previous = searchOffsetPx
                searchOffsetPx =
                    (searchOffsetPx + available.y).coerceIn(-searchHeightPx, 0f)

                return Offset(0f, searchOffsetPx - previous)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (available.y <= 0f) return Offset.Zero

                val previous = searchOffsetPx
                searchOffsetPx =
                    (searchOffsetPx + available.y).coerceIn(-searchHeightPx, 0f)

                return Offset(0f, searchOffsetPx - previous)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(connection)
    ) {
        CollectionsTopBar(
            searchOffset = with(density) { searchOffsetPx.toDp() },
            tabs = tabs,
            selectedIndex = pagerState.currentPage,
            onSearchClick = { onSearchClick() },
            onTabSelected = { index ->
                scope.launch {
                    pagerState.animateScrollToPage(index)
                }
            }
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            key = { tabs[it] },
        ) { page ->
            val animeItems = animeByTab.getValue(tabs[page])
                .collectAsLazyPagingItems()

            val listState = rememberLazyListState()

            AnimeList(
                state = listState,
                animeItems = animeItems,
                onItemClick = onItemClick,
                contentPadding = PaddingValues(0.dp),
                emptyContent = { EmptyCollection(tabs[page], onSearchClick) },
            )
        }
    }
}

@Preview(group = "Коллекции", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun CollectionsPreview() {
    YumePreview {
        val animeByTab = remember {
            CollectionTab.entries.associateWith { tab ->
                val items = PreviewData.listCards.filter { anime ->
                    if (tab == CollectionTab.FAVORITES) anime.favorite else anime.watchStatus == tab.status
                }
                MutableStateFlow(PagingData.from(items))
            }
        }
        CollectionsContent(
            animeByTab = animeByTab,
            initialTab = CollectionTab.WATCHING,
            onItemClick = {},
            onSearchClick = {},
        )
    }
}

@Preview(group = "Коллекции", name = "Новый аккаунт", locale = "ru", widthDp = 360, heightDp = 760)
@Composable
private fun EmptyCollectionsPreview() {
    YumePreview {
        val lists = remember {
            CollectionTab.entries.associateWith { MutableStateFlow(PagingData.empty<Anime>()) }
        }
        CollectionsContent(lists, {}, {})
    }
}

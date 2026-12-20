package com.dmitry.yume.presentation.screens.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.dmitry.yume.presentation.components.list.AnimeList
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.preview.rememberPreviewAnime
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CatalogContent(
    catalog: CatalogSession,
    onItemClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onFiltersClick: () -> Unit,
    onSortSelected: (SortingOptions) -> Unit
) {
    var showSortSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // A query change starts a new list; navigation back to the same query restores it.
    key(catalog.generation) {
        CatalogSessionContent(catalog, onItemClick, onSearchClick, onFiltersClick) {
            showSortSheet = true
        }
    }
    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            containerColor = colors.surfaceCard,
            sheetGesturesEnabled = false,
            sheetState = sheetState,
        ) {
            SortPickerContent(
                sortingState = catalog.options.sorting,
                onSortSelected = onSortSelected
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogSessionContent(
    catalog: CatalogSession,
    onItemClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onFiltersClick: () -> Unit,
    onSortClick: () -> Unit
) {
    val animeItems = catalog.anime.collectAsLazyPagingItems()

    val density = LocalDensity.current

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarHeight = statusBarHeight + CatalogTopBarContentHeight
    val topBarHeightPx = with(density) { topBarHeight.toPx() }

    var barOffsetPx by rememberSaveable { mutableFloatStateOf(0f) }
    val barOffsetDp = with(density) {barOffsetPx.toDp()}

    val connection = remember(topBarHeightPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val prev = barOffsetPx
                barOffsetPx = (barOffsetPx + available.y).coerceIn(-topBarHeightPx, 0f)
                return Offset(0f, barOffsetPx - prev)
            }
        }
    }

    val listState = rememberLazyListState()

    val refreshState = rememberPullToRefreshState()
    val isRefreshing = animeItems.loadState.refresh is LoadState.Loading && animeItems.itemCount > 0

    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize().nestedScroll(connection)
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { animeItems.refresh() },
            state = refreshState,
            modifier = Modifier.fillMaxSize(),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = refreshState,
                    isRefreshing = isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = topBarHeight + barOffsetDp)
                )
            }
        ) {
            AnimeList(
                state = listState,
                animeItems = animeItems,
                onItemClick = onItemClick,
                contentPadding = PaddingValues(top = topBarHeight + barOffsetDp)
            )
        }
        CatalogTopBar(
            onSearchClick,
            onSortClick = onSortClick,
            labelCount = with(catalog.options.filters) {
                genres.size + excludeGenres.size + tags.size + excludeTags.size +
                    kinds.size + statuses.size + collections.size + excludeCollections.size +
                    (if (yearFrom != null || yearTo != null) 1 else 0) +
                    (if (minRating != null || maxRating != null) 1 else 0)
            },
            onFiltersClick = {
                onFiltersClick()
            },
            modifier = Modifier
                .offset { IntOffset(0, barOffsetPx.roundToInt()) }
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(MaterialTheme.colorScheme.background)
        )

    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun CatalogPreview() {
    YumePreview {
        CatalogContent(
            catalog = CatalogSession(0, CatalogOptions(), rememberPreviewAnime()),
            onItemClick = {},
            onSearchClick = {},
            onFiltersClick = {},
            onSortSelected = {},
        )
    }
}

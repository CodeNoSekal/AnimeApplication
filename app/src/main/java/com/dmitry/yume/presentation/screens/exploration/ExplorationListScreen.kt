package com.dmitry.yume.presentation.screens.exploration

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.components.list.AnimeList
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.preview.rememberPreviewAnime

@Composable
fun ExplorationListScreen(
    onItemClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: ExplorationListViewModel = hiltViewModel(),
) {
    val animeItems = viewModel.anime.collectAsLazyPagingItems()

    ExplorationListContent(viewModel.title, animeItems, onBackClick, onItemClick)
}

@Composable
private fun ExplorationListContent(
    title: String,
    animeItems: LazyPagingItems<Anime>,
    onBackClick: () -> Unit,
    onItemClick: (Int) -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ExplorationBackTopBar(title, onBackClick = onBackClick)
        }
    ) { innerPadding ->
        AnimeList(
            state = rememberLazyListState(),
            animeItems = animeItems,
            onItemClick = onItemClick,
            contentPadding = innerPadding,
            emptyContent = { Text("В этой подборке пока нет аниме") },
        )
    }
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun ExplorationListPreview() {
    YumePreview {
        ExplorationListContent(
            title = "Проверено временем",
            animeItems = rememberPreviewAnime().collectAsLazyPagingItems(),
            onBackClick = {},
            onItemClick = {},
        )
    }
}

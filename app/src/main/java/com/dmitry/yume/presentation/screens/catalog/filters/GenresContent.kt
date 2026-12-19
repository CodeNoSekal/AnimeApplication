package com.dmitry.yume.presentation.screens.catalog.filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.domain.models.Genre
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.CatalogViewModel
import com.dmitry.yume.presentation.screens.catalog.FilterOptions
import com.dmitry.yume.presentation.screens.catalog.filters.components.GenreCard
import com.dmitry.yume.presentation.screens.catalog.filters.components.GenresBottomBar
import com.dmitry.yume.presentation.screens.catalog.filters.components.GenresTopBar

@Composable
fun GenresContent(
    genres: List<Genre>,
    catalogViewModel: CatalogViewModel,
    onBackClick: () -> Unit,
    navigateToCatalog: () -> Unit,
) {
    val draftFilters by catalogViewModel.draftFilters.collectAsStateWithLifecycle()

    GenresListContent(
        genres = genres,
        filters = draftFilters,
        onBackClick = onBackClick,
        onClearClick = catalogViewModel::dropGenres,
        onApplyClick = {
            catalogViewModel.applyFilters()
            navigateToCatalog()
        },
        onGenreClick = catalogViewModel::assignGenre,
    )
}

@Composable
private fun GenresListContent(
    genres: List<Genre>,
    filters: FilterOptions,
    onBackClick: () -> Unit,
    onClearClick: () -> Unit,
    onApplyClick: () -> Unit,
    onGenreClick: (Int) -> Unit,
) {
    Scaffold(
        topBar = {
            GenresTopBar(
                onBackClick = onBackClick,
                onClearClick = onClearClick
            )
        },
        bottomBar = {
            GenresBottomBar(
                onApplyClick = onApplyClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = (7.5).dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            items(
                items = genres
            ){ genre ->
                GenreCard(
                    genre,
                    included = filters.genres,
                    excluded = filters.excludeGenres,
                    onClick = { onGenreClick(genre.id) }
                )
            }
        }
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun GenresPreview() {
    YumePreview {
        GenresListContent(
            genres = PreviewData.genres,
            filters = FilterOptions(genres = setOf(1), excludeGenres = setOf(4)),
            onBackClick = {},
            onClearClick = {},
            onApplyClick = {},
            onGenreClick = {},
        )
    }
}

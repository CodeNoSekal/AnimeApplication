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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.domain.models.Genre
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.CatalogViewModel
import com.dmitry.yume.presentation.screens.catalog.FilterOptions
import com.dmitry.yume.presentation.screens.catalog.yearError
import com.dmitry.yume.presentation.screens.catalog.filters.components.GenreCard
import com.dmitry.yume.presentation.screens.catalog.filters.components.GenresBottomBar
import com.dmitry.yume.presentation.screens.catalog.filters.components.GenresTopBar

@Composable
fun GenresContent(
    tag: Boolean,
    genres: List<Genre>,
    catalogViewModel: CatalogViewModel,
    onBackClick: () -> Unit,
    navigateToCatalog: () -> Unit,
) {
    val draftFilters by catalogViewModel.draftFilters.collectAsStateWithLifecycle()

    GenresListContent(
        genres = genres,
        filters = draftFilters,
        tag = tag,
        onMode = { catalogViewModel.setMatchMode(tag, it) },
        onBackClick = onBackClick,
        onClearClick = { catalogViewModel.clearLabels(tag) },
        onApplyClick = {
            if (draftFilters.yearError != null) {
                onBackClick()
            } else {
                catalogViewModel.applyFilters()
                navigateToCatalog()
            }
        },
        onGenreClick = { catalogViewModel.assignLabel(it, tag) },
    )
}

@Composable
internal fun GenresListContent(
    genres: List<Genre>,
    filters: FilterOptions,
    onBackClick: () -> Unit,
    onClearClick: () -> Unit,
    onApplyClick: () -> Unit,
    onGenreClick: (Int) -> Unit,
    tag: Boolean = false,
    onMode: (Boolean) -> Unit = {},
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = genres.filter { it.name.contains(query.trim(), ignoreCase = true) }
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            GenresTopBar(
                onBackClick = onBackClick,
                title = if (tag) "Теги" else "Жанры",
                onClearClick = { query = ""; onClearClick() }
            )
        },
        bottomBar = {
            GenresBottomBar(
                onApplyClick = onApplyClick
            )
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MatchMode(if (tag) filters.anyTag else filters.anyGenre, onMode)
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(if (tag) "Поиск тегов" else "Поиск жанров") },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                )
                Text("Нажмите один раз, чтобы выбрать, дважды — исключить.",
                    style = com.dmitry.yume.presentation.ui.theme.YumeType.xs,
                    color = com.dmitry.yume.presentation.ui.theme.YumeTheme.colors.textSecondary)
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (filtered.isEmpty()) item {
                    val message = when {
                        query.isNotBlank() -> "Ничего не найдено"
                        tag -> "Тегов пока нет"
                        else -> "Жанров пока нет"
                    }
                    Text(message, Modifier.padding(16.dp))
                }
                items(filtered, key = { it.id }) { genre ->
                    GenreCard(
                        genre,
                        included = if (tag) filters.tags else filters.genres,
                        excluded = if (tag) filters.excludeTags else filters.excludeGenres,
                        onClick = { onGenreClick(genre.id) }
                    )
                }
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

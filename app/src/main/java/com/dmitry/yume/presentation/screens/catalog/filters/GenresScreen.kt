package com.dmitry.yume.presentation.screens.catalog.filters

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dmitry.yume.presentation.screens.PageStatus
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.presentation.screens.catalog.CatalogViewModel
import com.dmitry.yume.presentation.screens.catalog.GenresViewState

@Composable
fun GenresScreen(
    tag: Boolean,
    onBackClick: () -> Unit,
    navigateToCatalog: () -> Unit,
    catalogViewModel: CatalogViewModel = hiltViewModel(),
) {
    val genresState by catalogViewModel.genresState.collectAsStateWithLifecycle()

    val title = if (tag) "Теги" else "Жанры"
    when (genresState) {
        is GenresViewState.Loading -> PageStatus(title, onBackClick)
        is GenresViewState.Error -> PageStatus(title, onBackClick, "Не удалось загрузить фильтры", onRetry = catalogViewModel::load)
        is GenresViewState.Success -> {
            GenresContent(
                tag = tag,
                genres = (genresState as GenresViewState.Success).meta.let { if (tag) it.tags else it.genres },
                catalogViewModel = catalogViewModel,
                onBackClick = onBackClick,
                navigateToCatalog = navigateToCatalog,
            )
        }
    }
}

@Composable
internal fun LabelLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

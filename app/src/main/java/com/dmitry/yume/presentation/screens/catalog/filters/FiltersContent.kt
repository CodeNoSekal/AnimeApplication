package com.dmitry.yume.presentation.screens.catalog.filters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.AnimeKind
import com.dmitry.yume.presentation.screens.catalog.FilterOptions
import com.dmitry.yume.presentation.screens.catalog.ReleaseStatus
import com.dmitry.yume.presentation.screens.catalog.filters.components.FiltersBottomBar
import com.dmitry.yume.presentation.screens.catalog.filters.components.FiltersTopBar
import com.dmitry.yume.presentation.screens.catalog.filters.parts.FilterChips
import com.dmitry.yume.presentation.screens.catalog.filters.parts.RatingPart
import com.dmitry.yume.presentation.screens.catalog.filters.parts.YearPart
import com.dmitry.yume.presentation.screens.catalog.yearError
import com.dmitry.yume.presentation.ui.theme.label

@Composable
fun FiltersContent(
    onBackClick: () -> Unit,
    onGenresClick: () -> Unit,
    onTagsClick: () -> Unit,
    onDropClick: () -> Unit,
    onApplyClick: () -> Unit,
    filters: FilterOptions,
    onKindClick: (AnimeKind) -> Unit,
    onStatusClick: (ReleaseStatus) -> Unit,
    onCollectionClick: (WatchStatus) -> Unit,
    onYears: (Int?, Int?) -> Unit,
    onRating: (Double?, Double?) -> Unit,
    count: Int?,
    showCollections: Boolean = true,
) {
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FiltersTopBar(onBackClick, onDropClick, filters != FilterOptions())
        },
        bottomBar = {
            FiltersBottomBar(
                count = count,
                enabled = filters.yearError == null && count != 0,
                onApplyClick = onApplyClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                LabelFilter(false, filters, onGenresClick)
                LabelFilter(true, filters, onTagsClick)
            }
            YearPart(filters, onYears)
            RatingPart(filters, onRating)
            FilterChips("Тип", AnimeKind.entries, filters.kinds, { it.title }, onKindClick)
            FilterChips("Статус", ReleaseStatus.entries, filters.statuses, { it.title }, onStatusClick)
            if (showCollections) {
                FilterChips("Мои списки", WatchStatus.entries, filters.collections, { it.label() },
                    onCollectionClick, filters.excludeCollections)
            }
        }
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun FiltersContentPreview() {
    YumePreview {
        FiltersContent(
            onBackClick = {},
            onGenresClick = {},
            onTagsClick = {},
            onDropClick = {},
            onApplyClick = {},
            filters = FilterOptions(
                genres = setOf(1, 3),
                kinds = setOf(AnimeKind.Tv),
                statuses = setOf(ReleaseStatus.Ongoing),
                collections = setOf(WatchStatus.Watching),
                excludeCollections = setOf(WatchStatus.Dropped),
            ),
            onKindClick = {},
            onStatusClick = {},
            count = 128,
            onYears = { _, _ -> },
            onRating = { _, _ -> },
            onCollectionClick = {}
        )
    }
}
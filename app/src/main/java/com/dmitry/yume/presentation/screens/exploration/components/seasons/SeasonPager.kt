package com.dmitry.yume.presentation.screens.exploration.components.seasons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.Season
import com.dmitry.yume.presentation.components.PagerIndicator
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun SeasonPager(
    seasons: List<Season>,
    onSeasonClick: (Season) -> Unit
){
    val defaultPage = seasons.indexOfFirst { it.isDefault }.coerceAtLeast(0)
    val pagerState = rememberPagerState(
        initialPage = defaultPage,
        pageCount = { seasons.size }
    )


    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            key = { seasons[it].key },
            contentPadding = PaddingValues(horizontal = 12.dp),
            pageSpacing = 12.dp,
        ) {
            SeasonCard(
                season = seasons[it],
                onClick = {
                    onSeasonClick(seasons[it])
                }
            )
        }

        PagerIndicator(
            pageCount = seasons.size,
            position = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360)
@Composable
private fun SeasonPagerPreview() {
    YumePreview {
        SeasonPager(
            seasons = PreviewData.seasons,
            onSeasonClick = {},
        )
    }
}
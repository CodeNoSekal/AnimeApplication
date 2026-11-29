package com.dmitry.yume.presentation.screens.profile.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.UserStats
import com.dmitry.yume.presentation.preview.PreviewImages
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.screens.profile.main.components.cards.MyStatusItemCard
import com.dmitry.yume.presentation.screens.profile.main.components.cards.TotalCard
import com.dmitry.yume.presentation.screens.profile.main.components.cards.WatchTimeCard
import com.dmitry.yume.presentation.ui.theme.YumeTheme

@Composable
fun StatisticsContent(
    modifier: Modifier = Modifier,
    userStats: UserStats,
){
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TotalCard(
            data = userStats.library
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            userStats.library.lists.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { item ->
                        MyStatusItemCard(
                            modifier = Modifier.weight(1f),
                            item = item
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        WatchTimeCard(
            data = userStats.watch
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14131A)
@Composable
private fun StatisticsContentPreview() {
    YumeTheme {
        PreviewImages {
            StatisticsContent(
                userStats = ProfilePreviewData.userStats,
            )
        }
    }
}
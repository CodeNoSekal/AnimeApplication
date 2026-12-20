package com.dmitry.yume.presentation.screens.detail.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.components.list.ListItemCard
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
internal fun RelationItem(item: Anime, currentTitleId: Int, onItemClick: (Int) -> Unit) {
    ListItemCard(
        anime = item,
        onItemClick = onItemClick,
        compact = true,
        current = item.id == currentTitleId,
    )
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun RelationCardPreview() {
    YumePreview {
        RelationItem(PreviewData.listCards.first(), PreviewData.detail.id, onItemClick = {})
    }
}

package com.dmitry.yume.presentation.components.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.dmitry.yume.presentation.components.episodeCount
import com.dmitry.yume.presentation.components.genreLine
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.AnimeKind
import com.dmitry.yume.presentation.screens.catalog.ReleaseStatus
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun ListItemCard(
    anime: Anime,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = YumeTheme.colors
    val cardShape = RoundedCornerShape(12.dp)
    val innerShape = RoundedCornerShape(7.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable { onItemClick(anime.id) }
            .padding(vertical = 8.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(108.dp)
                .aspectRatio(2f / 3f)
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(1.dp)
                    .clip(innerShape)
            ) {
                AsyncImage(
                    model = anime.posterUrl,
                    contentDescription = anime.title,
                    modifier = Modifier
                        .fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0xFF06070E).copy(alpha = 0.55f),
                                0.5f to Color.Transparent
                            )
                        )
                )

                anime.rating?.let { rating ->
                    RatingBadge(rating, Modifier.align(Alignment.TopEnd))
                }

                StatusBadge(
                    status = anime.watchStatus,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            val title = anime.title?.takeIf { it.isNotBlank() } ?: anime.titleEn
            title?.let {
                Text(
                    text = it,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = YumeType.bodyMedium,
                    color = colors.textPrimary,
                )
            }
//            anime.titleEn?.takeIf { it.isNotBlank() && it != title }?.let { englishTitle ->
//                Text(
//                    text = englishTitle,
//                    style = YumeType.xs,
//                    color = colors.textMuted,
//                    maxLines = 1,
//                    overflow = TextOverflow.Ellipsis,
//                    modifier = Modifier.padding(top = 2.dp)
//                )
//            }


            val kind = AnimeKind.entries.firstOrNull { it.raw == anime.kind }?.title
            val status = ReleaseStatus.entries.firstOrNull { it.raw == anime.status }?.title
            val year = anime.year?.takeIf { it > 0 }
                ?: anime.airedOn?.trim()?.take(4)?.toIntOrNull()?.takeIf { it in 1000..9999 }
            val facts = listOfNotNull(status, anime.episodeCount() ?: kind, year)
            if (facts.isNotEmpty()) {
                Text(
                    text = facts.joinToString(" · "),
                    style = YumeType.sm,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            val genres = anime.genreLine()
            if (genres.isNotEmpty()) {
                Text(
                    text = genres, style = YumeType.xs,
                    color = colors.textMuted,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        action?.invoke()
    }
}

@Preview(name = "Карточки списка", widthDp = 360, group = "Компоненты", locale = "ru", heightDp = 920)
@Preview(name = "Узкий экран", group = "Компоненты", locale = "ru", widthDp = 320, heightDp = 920, fontScale = 1.15f)
@Composable
private fun ListItemCardPreview() {
    YumePreview {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PreviewData.listCards, key = { it.id }) { anime ->
                ListItemCard(anime = anime, onItemClick = {})
            }
        }
    }
}

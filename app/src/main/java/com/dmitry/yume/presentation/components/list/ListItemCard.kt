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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.components.cardMetadata
import com.dmitry.yume.presentation.components.genreLine
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun ListItemCard(
    anime: Anime,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    current: Boolean = false,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = YumeTheme.colors
    val cardShape = RoundedCornerShape(12.dp)
    val innerShape = RoundedCornerShape(7.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(enabled = !current) { onItemClick(anime.id) }
            .padding(if (compact) 4.dp else 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(if (compact) 76.dp else 108.dp)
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
                    compact = compact,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        Spacer(Modifier.width(if (compact) 10.dp else 12.dp))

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
                    style = if (compact) YumeType.sm.copy(fontSize = 14.sp) else YumeType.bodyMedium,
                    color = colors.textPrimary,
                )
            }
            val facts = anime.cardMetadata()
            if (facts.isNotEmpty()) {
                Text(
                    text = facts,
                    style = if (compact) YumeType.xs else YumeType.sm,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = if (compact) 4.dp else 8.dp)
                )
            }
            val genres = if (compact) "" else anime.genreLine()
            if (genres.isNotEmpty()) {
                Text(
                    text = genres, style = YumeType.xs,
                    color = colors.textMuted,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        if (current) {
            Column(
                modifier = Modifier.width(54.dp).align(Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_small_left_24),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp)
                )
                Text("Вы тут", style = YumeType.xs, color = colors.accent)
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

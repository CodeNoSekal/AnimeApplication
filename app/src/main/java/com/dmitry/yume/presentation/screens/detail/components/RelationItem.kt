package com.dmitry.yume.presentation.screens.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.AnimeKind
import com.dmitry.yume.presentation.screens.catalog.ReleaseStatus
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import com.dmitry.yume.presentation.ui.theme.statusColor

@Composable
internal fun RelationItem(item: Anime, currentTitleId: Int, onItemClick: (Int) -> Unit) {
    val cardShape = RoundedCornerShape(12.dp)
    val outerShape = RoundedCornerShape(8.dp)
    val innerShape = RoundedCornerShape(7.dp)
    val glowStrength =
        when (item.watchStatus) {
            WatchStatus.Watching -> 0.34f
            WatchStatus.Planned -> 0.44f
            WatchStatus.Completed -> 0.46f
            WatchStatus.Dropped -> 0.36f
            else -> null
        }

    val statusGlow = glowStrength?.let { colors.statusColor(item.watchStatus) to it }
    val statusGlowModifier = statusGlow
        ?.let { (glowColor, peakAlpha) ->
            Modifier.drawWithCache {
                val glow = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to glowColor.copy(alpha = peakAlpha),
                        0.30f to glowColor.copy(alpha = peakAlpha * 0.52f),
                        0.66f to glowColor.copy(alpha = peakAlpha * 0.16f),
                        1f to Color.Transparent,
                    ),
                    center = Offset(
                        x = 136.dp.toPx(),
                        y = size.height * 0.36f,
                    ),
                    radius = size.width * 0.58f,
                )

                onDrawBehind {
                    drawRect(glow)
                }
            }
        }
        ?: Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(117.dp)
            .clip(cardShape)
            .then(statusGlowModifier)
            .clickable(
                enabled = item.id != currentTitleId,
                onClick = {
                    onItemClick(item.id)
                }
            )
            .padding(6.dp)
        ,
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(70.dp)
                .aspectRatio(2f / 3f)
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .border(
                        width = 1.dp,
                        color = statusGlow?.first?.copy(alpha = 0.92f) ?: colors.line,
                        shape = outerShape
                    )
                    .padding(1.dp)
                    .clip(innerShape)
            ) {
                AsyncImage(
                    model = item.posterUrl,
                    contentDescription = item.title,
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
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1.0f)
        ) {
            item.title?.let {
                Text(
                    text = it,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = YumeType.bodyMedium,
                    color = colors.textPrimary,
                )
            }

            val meta = listOfNotNull(
                item.year?.toString(),
                AnimeKind.entries
                    .firstOrNull { it.raw == item.kind }
                    ?.title,
                ReleaseStatus.entries
                    .firstOrNull { it.raw == item.status }
                    ?.title
            ).joinToString(" · ")

            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = YumeType.xs,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        if (item.id == currentTitleId) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(56.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_small_left_24),
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier
                            .size(16.dp)
                    )

                    Text(
                        text = "Вы тут",
                        style = YumeType.sm,
                        color = colors.textMuted
                    )
                }
            }
        }
    }
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun RelationCardPreview() {
    YumePreview {
        RelationItem(PreviewData.listCards.first(), PreviewData.detail.id, onItemClick = {})
    }
}

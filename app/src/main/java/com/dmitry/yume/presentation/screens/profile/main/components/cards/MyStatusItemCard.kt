package com.dmitry.yume.presentation.screens.profile.main.components.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.LibraryStatusItem
import com.dmitry.yume.presentation.preview.PreviewImages
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import com.dmitry.yume.presentation.ui.theme.statusColor

@Composable
fun MyStatusItemCard(
    modifier: Modifier = Modifier,
    item: LibraryStatusItem,
    isActive: Boolean = true,
) {

    val color = colors.statusColor(item.key)
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier
            .height(92.dp)
            .clip(shape)
            .background(
                color = if (isActive)
                    colors.surfaceCard
                else
                    colors.surfaceCard.copy(alpha = 0.5f),
            )
            .border(1.dp, colors.line, shape)
            .padding(14.dp)
        ,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = item.title,
            style = YumeType.h3.copy(
                fontWeight = FontWeight.ExtraBold
            ),
            color = if (isActive)
                colors.statusColor(item.key).copy(alpha = 0.75f)
            else
                colors.statusColor(item.key).copy(alpha = 0.5f),
        )

        if (isActive) {
            Text(
                text = item.count.toString(),
                style = YumeType.h1.copy(
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.textPrimary,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14131A)
@Composable
private fun MyStatusItemCardPreview() {
    YumeTheme {
        PreviewImages {
            MyStatusItemCard(
                item = ProfilePreviewData.userStats.library.lists[0],
                isActive = false
            )
        }
    }
}
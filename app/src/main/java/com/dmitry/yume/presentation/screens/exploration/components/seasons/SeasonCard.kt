package com.dmitry.yume.presentation.screens.exploration.components.seasons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.Season
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.AnimeSeason
import com.dmitry.yume.presentation.ui.theme.colors
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun SeasonCard(
    season: Season,
    onClick: () -> Unit,
) {
    val colors = YumeTheme.colors
    val key = season.key.substringBefore('_').lowercase()
    val palette = AnimeSeason.entries.firstOrNull {
        it.apiKey == key || season.label.startsWith(it.title, ignoreCase = true)
    }?.colors
    val fill = palette?.fill ?: colors.surfaceCard
    val ink = palette?.onFill ?: colors.textPrimary

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = fill,
        border = BorderStroke(1.dp, palette?.line ?: colors.lineStrong),
    ) {
        Box{
            SeasonPosters(
                modifier = Modifier.matchParentSize(),
                posters = season.posters
            )

            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                0f to fill, 0.40f to fill, 0.64f to fill.copy(alpha = 0f)
            )))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = season.label.replaceFirst(' ', '\n'),
                    style = YumeType.displayLg.copy(
                        lineHeight = 32.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    ),
                    color = ink
                )

                val digitIcons = listOf(
                    R.drawable.ic_digit_0, R.drawable.ic_digit_1, R.drawable.ic_digit_2,
                    R.drawable.ic_digit_3, R.drawable.ic_digit_4, R.drawable.ic_digit_5,
                    R.drawable.ic_digit_6, R.drawable.ic_digit_7, R.drawable.ic_digit_8,
                    R.drawable.ic_digit_9,
                )

                Row(Modifier.height(84.dp), verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                    for (digit in season.total.coerceAtLeast(0).toString()){
                        Icon(
                            painter = painterResource(digitIcons[digit.digitToInt()]),
                            contentDescription = null,
                            modifier = Modifier
                                .height(if (season.total >= 100) 56.dp else 80.dp),
                            tint = ink
                        )
                    }
                }
            }
        }

    }
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360)
@Composable
private fun SeasonCardPreview() {
    YumePreview {
        SeasonCard(
            season = PreviewData.seasons[0],
            onClick = {}
        )
    }
}

// Season without posters: the card must still look fine
@Preview(group = "Подборки", locale = "ru", widthDp = 360)
@Composable
private fun SeasonCardEmptyPreview() {
    YumePreview {
        SeasonCard(
            season = PreviewData.seasons[1],
            onClick = {}
        )
    }
}
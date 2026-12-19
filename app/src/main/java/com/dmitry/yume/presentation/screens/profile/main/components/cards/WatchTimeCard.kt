package com.dmitry.yume.presentation.screens.profile.main.components.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.ProfileWatch
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun WatchTimeCard(
    modifier: Modifier = Modifier,
    data: ProfileWatch
) {
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                colors.surfaceCard
            )
            .border(1.dp, colors.line, shape)
            .padding(14.dp)
        ,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "ВРЕМЯ ПРОСМОТРА",
            style = YumeType.xs.copy(
                fontWeight = FontWeight.ExtraBold
            ),
            color = colors.accent
        )

        val digitIcons = listOf(
            R.drawable.ic_digit_0, R.drawable.ic_digit_1, R.drawable.ic_digit_2,
            R.drawable.ic_digit_3, R.drawable.ic_digit_4, R.drawable.ic_digit_5,
            R.drawable.ic_digit_6, R.drawable.ic_digit_7, R.drawable.ic_digit_8,
            R.drawable.ic_digit_9,
        )

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ){
            Row {
                for (digit in data.watchedHours.coerceAtLeast(0).toString()) {
                    Icon(
                        painter = painterResource(digitIcons[digit.digitToInt()]),
                        contentDescription = null,
                        modifier = Modifier
                            .height(if (data.watchedHours >= 1000) 58.dp else 80.dp),
                        tint = colors.textPrimary
                    )
                }
            }

            Text(
                text = pluralStringResource(
                    R.plurals.total_watched,
                    data.watchedHours,
                    data.watchedHours
                ),
                style = YumeType.body.copy(
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.textPrimary,
            )
        }

        Text(
            text = if (data.lastWatchedText.isBlank() || data.lastWatchedText == "ещё не смотрели")
                "Вы ещё ничего не смотрели" else "Последний просмотр — ${data.lastWatchedText}",
            style = YumeType.body.copy(
                fontWeight = FontWeight.Bold
            ),
            color = colors.textMuted,
        )
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360)
@Composable
private fun WatchTimeCardPreview() {
    YumePreview {
        WatchTimeCard(
            data = ProfilePreviewData.userStats.watch
        )
    }
}
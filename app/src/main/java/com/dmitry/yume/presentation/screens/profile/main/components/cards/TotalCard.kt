package com.dmitry.yume.presentation.screens.profile.main.components.cards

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.ProfileLibrary
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import com.dmitry.yume.presentation.ui.theme.statusColor

@Composable
fun TotalCard(
    modifier: Modifier = Modifier,
    data: ProfileLibrary
){
    Surface(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.line)
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = data.total.toString(),
                    style = YumeType.h1.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    modifier = Modifier.alignByBaseline()
                )

                Text(
                    text = pluralStringResource(R.plurals.total_titles, data.total, data.total),
                    style = YumeType.sm.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textMuted,
                    modifier = Modifier.alignByBaseline()
                )
            }

            if (data.total > 0) {

                val nonEmptyLists = data.lists.filter { it.count > 0 }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    nonEmptyLists.forEach {
                        Box(
                            modifier = Modifier
                                .weight(it.count.toFloat())
                                .height(6.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(colors.statusColor(it.watchStatus).copy(alpha = 0.75f)),
                        )
                    }
                }
            }
        }
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360)
@Composable
private fun TotalCardPreview() {
    YumePreview {
        TotalCard(
            data = ProfilePreviewData.userStats.library,
        )
    }
}

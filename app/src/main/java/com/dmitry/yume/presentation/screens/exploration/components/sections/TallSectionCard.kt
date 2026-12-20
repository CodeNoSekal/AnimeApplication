package com.dmitry.yume.presentation.screens.exploration.components.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.Section
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun TallSectionCard(
    section: Section,
    modifier: Modifier = Modifier,
    onSectionClick: (Section) -> Unit
) {
    Surface(
        modifier = modifier
            .clickable(
                onClick = {
                    onSectionClick(section)
                }
            ),
        color = colors.surfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.line)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                SectionPoster(
                    url = section.posters.getOrNull(1),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = (30).dp, y = 0.dp)
                        .rotate(8f),
                    width = 80.dp
                )

                SectionPoster(
                    url = section.posters.getOrNull(0),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = (-30).dp, y = 10.dp)
                        .rotate(-8f),
                    width = 80.dp
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ){
                Row{
                    for (digit in section.total.coerceAtLeast(0).toString()){
                        Icon(
                            painter = painterResource(digitIcons[digit.digitToInt()]),
                            contentDescription = null,
                            modifier = Modifier
                                .height(60.dp),
                            tint = colors.sectionCountColor(section.key)
                        )
                    }
                }

                Text(
                    text = section.title,
                    style = YumeType.h2.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360)
@Composable
private fun TallSectionCardPreview() {
    YumePreview {
        TallSectionCard(PreviewData.sections.first(), onSectionClick = {})
    }
}

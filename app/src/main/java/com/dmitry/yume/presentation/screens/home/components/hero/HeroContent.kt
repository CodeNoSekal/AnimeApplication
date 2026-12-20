package com.dmitry.yume.presentation.screens.home.components.hero

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun HeroContent(
    modifier: Modifier = Modifier,
    pageData: Anime,
) {
    Row(
        modifier = modifier
            .fillMaxWidth().heightIn(min = 180.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeroPoster(
            modifier = Modifier,
            poster = pageData.posterUrl
        )

        HeroInformation(
            data = pageData,
        )
    }
}

@Preview(group = "Главная", locale = "ru", widthDp = 360)
@Composable
private fun HeroContentPreview() {
    YumePreview {
        HeroContent(pageData = PreviewData.heroes.first())
    }
}

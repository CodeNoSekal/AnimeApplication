package com.dmitry.yume.presentation.screens.exploration.components.seasons

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun SeasonPoster(
    modifier: Modifier = Modifier,
    url: String,
) {
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .width(90.dp)
            .aspectRatio(2f / 3f)
            .shadow(8.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
        ,
    )
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360)
@Composable
private fun SeasonPosterPreview() {
    YumePreview {
        SeasonPoster(Modifier.size(100.dp, 150.dp), PreviewData.seasons.first().posters.first())
    }
}

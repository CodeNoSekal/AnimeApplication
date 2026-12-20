package com.dmitry.yume.presentation.screens.home.components.hero

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun HeroPoster(
    modifier: Modifier = Modifier,
    poster: String?,
){
    AsyncImage(
        model = poster,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .width(120.dp)
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(14.dp))
    )
}

@Preview(group = "Главная", locale = "ru", widthDp = 360)
@Composable
private fun HeroPosterPreview() {
    YumePreview {
        HeroPoster(Modifier.size(110.dp, 165.dp), PreviewData.heroes.first().posterUrl)
    }
}

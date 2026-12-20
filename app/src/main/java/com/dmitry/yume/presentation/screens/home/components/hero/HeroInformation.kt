package com.dmitry.yume.presentation.screens.home.components.hero

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.components.episodeCount
import com.dmitry.yume.presentation.components.genreLine
import com.dmitry.yume.presentation.components.premiere
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.ReleaseStatus
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun HeroInformation(
    data: Anime
) {
    val ongoing = data.status == ReleaseStatus.Ongoing.raw
    val status = ReleaseStatus.entries.firstOrNull { it.raw == data.status }?.title
    val date = if (data.status == ReleaseStatus.Anons.raw) data.premiere() else data.year?.toString()
    val genres = data.genreLine()
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        val headline = listOfNotNull(status, date).joinToString(" · ")
        if (headline.isNotEmpty()) {
            Text(headline, style = YumeType.sm.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.accentHover)
        }
        Text(
            text = data.title?.takeIf { it.isNotBlank() } ?: data.titleEn.orEmpty(),
            style = YumeType.h2, color = colors.textPrimary,
            maxLines = 3, overflow = TextOverflow.Ellipsis
        )
        if (ongoing) data.episodeCount()?.let {
            Text("Вышло $it", style = YumeType.bodyMedium, color = colors.textPrimary)
        }
        if (genres.isNotEmpty()) {
            Text(genres, style = YumeType.sm, color = colors.textSecondary,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Preview(group = "Главная", locale = "ru", widthDp = 360)
@Composable
private fun HeroInformationPreview() {
    YumePreview {
        HeroInformation(PreviewData.heroes.first())
    }
}

package com.dmitry.yume.presentation.screens.exploration.components.sections

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.dmitry.yume.presentation.ui.theme.YumeColors
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.Section
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.exploration.ExplorationContent

enum class SectionCardSize { Tall, Small, Wide}
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    section: Section,
    size: SectionCardSize = SectionCardSize.Small,
    onSectionClick: (Section) -> Unit
) {
    when (size) {
        SectionCardSize.Tall -> {
            TallSectionCard(
                section = section,
                modifier = modifier,
                onSectionClick = onSectionClick
            )
        }

        SectionCardSize.Small -> {
            SmallSectionCard(
                section = section,
                modifier = modifier,
                onSectionClick = onSectionClick
            )
        }

        SectionCardSize.Wide -> {
            WideSectionCard(
                section = section,
                modifier = modifier,
                onSectionClick = onSectionClick
            )
        }
    }
}

internal val digitIcons = listOf(
    R.drawable.ic_digit_0, R.drawable.ic_digit_1, R.drawable.ic_digit_2,
    R.drawable.ic_digit_3, R.drawable.ic_digit_4, R.drawable.ic_digit_5,
    R.drawable.ic_digit_6, R.drawable.ic_digit_7, R.drawable.ic_digit_8,
    R.drawable.ic_digit_9,
)

@Preview(group = "Подборки", locale = "ru", widthDp = 360)
@Composable
private fun SectionCardPreview() {
    YumePreview {
        ExplorationContent(
            exploreData = PreviewData.explore,
            modifier = Modifier,
            onSeasonClick = {},
            onSectionClick = {},
        )
    }
}

internal fun YumeColors.sectionCountColor(key: String): Color = when (key) {
    "anons" -> violet
    "ongoing" -> statusWatching
    "recently_finished" -> info
    "top_past" -> rating
    else -> when (Math.floorMod(key.hashCode(), 4)) {
        0 -> accent
        1 -> info
        2 -> rating
        else -> violet
    }
}

package com.dmitry.yume.presentation.screens.exploration.components.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.Section
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun PairBlock(
    sections: List<Section>,
    onSectionClick: (Section) -> Unit
) {
    Row(
        modifier = Modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        sections.forEach { section ->
            SectionCard(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                section = section,
                size = SectionCardSize.Small,
                onSectionClick = onSectionClick
            )
        }
    }
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360)
@Composable
private fun PairBlockPreview() {
    YumePreview {
        PairBlock(PreviewData.sections.take(2), {})
    }
}

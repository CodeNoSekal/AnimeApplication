package com.dmitry.yume.presentation.screens.exploration

import androidx.compose.runtime.Composable
import com.dmitry.yume.presentation.components.BackTopBar
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun ExplorationBackTopBar(
    title: String,
    onBackClick: () -> Unit,
) {
    BackTopBar(title, onBackClick)
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360)
@Composable
private fun ExplorationBackTopBarPreview() {
    YumePreview {
        ExplorationBackTopBar(
            title = PreviewData.seasons[0].label,
            onBackClick = {}
        )
    }
}

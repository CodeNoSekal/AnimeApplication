package com.dmitry.yume.presentation.screens.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.presentation.components.BackTopBar
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun RelationsTopBar(onBackClick: () -> Unit) {
    BackTopBar("Связанное", onBackClick)
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun RelationsTopBarPreview() {
    YumePreview {
        RelationsTopBar({})
    }
}

package com.dmitry.yume.presentation.screens.catalog.filters.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.components.BackTopBar
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun GenresTopBar(
    onBackClick: () -> Unit,
    onClearClick: () -> Unit,
    title: String = "Жанры",
) {
    BackTopBar(title, onBackClick) {
        GenresClearButton(Modifier.width(108.dp), onClearClick)
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun GenresTopBarPreview() {
    YumePreview {
        GenresTopBar({}, {})
    }
}

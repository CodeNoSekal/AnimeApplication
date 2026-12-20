package com.dmitry.yume.presentation.screens.catalog.filters.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.presentation.components.BackTopBar
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun FiltersTopBar(
    onBackClick: () -> Unit, onDropClick: () -> Unit, canReset: Boolean
) {
    BackTopBar("Фильтры", onBackClick) { FiltersClearButton(onDropClick, canReset) }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun FiltersTopBarPreview() {
    YumePreview {
        FiltersTopBar({}, {}, true)
    }
}

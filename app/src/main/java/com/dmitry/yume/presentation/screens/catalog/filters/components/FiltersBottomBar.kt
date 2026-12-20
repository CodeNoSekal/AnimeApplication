package com.dmitry.yume.presentation.screens.catalog.filters.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun FiltersBottomBar(onApplyClick: () -> Unit, count: Int?, enabled: Boolean) {
    Surface(color = MaterialTheme.colorScheme.background) {
        FiltersApplyButton(onApplyClick, count, enabled, Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun FiltersBottomBarPreview() {
    YumePreview { FiltersBottomBar({}, 128, true) }
}

package com.dmitry.yume.presentation.screens.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.components.BaseButton
import com.dmitry.yume.presentation.components.SearchButton
import com.dmitry.yume.presentation.preview.YumePreview

val CatalogTopBarContentHeight = 116.dp

@Composable
fun CatalogTopBar(
    onSearchClick: () -> Unit,
    modifier: Modifier,
    onSortClick: () -> Unit,
    onFiltersClick: () -> Unit,
    labelCount: Int = 0,
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SearchButton(onSearchClick)

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BaseButton(
                    onClick = onSortClick,
                    modifier = Modifier
                        .weight(0.5f),
                    text = "Сортировка",
                    icon = R.drawable.bars_sort_24
                )

                BaseButton(
                    onClick = { onFiltersClick() },
                    modifier = Modifier
                        .weight(0.5f),
                    text = if (labelCount > 0) "Фильтры · $labelCount" else "Фильтры",
                    icon = R.drawable.filter_24
                )
            }
        }
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun CatalogTopBarPreview() {
    YumePreview {
        CatalogTopBar({}, Modifier, {}, {})
    }
}

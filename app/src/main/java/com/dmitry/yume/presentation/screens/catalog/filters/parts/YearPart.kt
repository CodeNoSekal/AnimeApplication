package com.dmitry.yume.presentation.screens.catalog.filters.parts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.FilterOptions
import com.dmitry.yume.presentation.screens.catalog.filters.components.YearField
import com.dmitry.yume.presentation.screens.catalog.yearError
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun YearPart(filters: FilterOptions, onYears: (Int?, Int?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Год выхода", style = YumeType.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            YearField("От", filters.yearFrom, { onYears(it, filters.yearTo) }, Modifier.weight(1f))
            YearField("До", filters.yearTo, { onYears(filters.yearFrom, it) }, Modifier.weight(1f))
        }
        filters.yearError?.let { Text(it, color = colors.danger, style = YumeType.sm) }
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun YearPartPreview() {
    YumePreview { YearPart(FilterOptions()) { _, _ -> } }
}

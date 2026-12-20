package com.dmitry.yume.presentation.screens.catalog.filters.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun FiltersClearButton(onClick: () -> Unit, enabled: Boolean) {
    TextButton(onClick, enabled = enabled, modifier = Modifier.padding(end = 8.dp)) {
        Text("Сбросить", style = YumeType.sm, color = if (enabled) colors.violet else colors.textMuted)
    }
}

@Preview(group = "Каталог", locale = "ru")
@Composable
private fun FiltersClearButtonPreview() {
    YumePreview { FiltersClearButton({}, true) }
}

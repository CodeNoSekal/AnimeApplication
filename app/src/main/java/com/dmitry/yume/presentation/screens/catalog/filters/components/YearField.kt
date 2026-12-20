package com.dmitry.yume.presentation.screens.catalog.filters.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun YearField(label: String, year: Int?, onChange: (Int?) -> Unit, modifier: Modifier = Modifier) {
    BasicTextField(
        value = year?.toString().orEmpty(),
        onValueChange = { input ->
            if (input.length <= 4 && input.all { it in '0'..'9' }) onChange(input.toIntOrNull())
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = YumeType.bodyMedium.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(colors.accent),
        modifier = modifier.border(1.dp, colors.lineStrong, RoundedCornerShape(12.dp)),
        decorationBox = { field ->
            Row(Modifier.heightIn(min = 44.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = YumeType.sm, color = colors.textSecondary)
                Box(Modifier.weight(1f)) { field() }
            }
        }
    )
}

@Preview(group = "Каталог", locale = "ru", widthDp = 160)
@Composable
private fun YearFieldPreview() {
    YumePreview { YearField("От", 2024, {}) }
}

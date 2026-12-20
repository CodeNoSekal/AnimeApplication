package com.dmitry.yume.presentation.screens.catalog.filters.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun FiltersApplyButton(
    onClick: () -> Unit,
    count: Int? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        enabled = enabled,
        color = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 1f else 0.45f),
        modifier = modifier.fillMaxWidth().height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (count) {
                    null -> "Применить фильтры"
                    0 -> "Нет совпадений"
                    else -> "Показать $count аниме"
                },
                style = YumeType.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}


@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun FiltersApplyButtonPreview() {
    YumePreview {
        FiltersApplyButton({})
    }
}

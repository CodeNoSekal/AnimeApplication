package com.dmitry.yume.presentation.screens.catalog.filters.parts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> FilterChips(
    title: String,
    items: List<T>,
    included: Set<T>,
    label: @Composable (T) -> String,
    onClick: (T) -> Unit,
    excluded: Set<T> = emptySet(),
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = YumeType.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item ->
                val rejected = item in excluded
                val active = item in included || rejected
                val accent = if (rejected) colors.danger else colors.violet
                val state = when {
                    rejected -> "Исключено"
                    active -> "Выбрано"
                    else -> "Не выбрано"
                }
                Surface(
                    modifier = Modifier.clickable { onClick(item) }.semantics { stateDescription = state },
                    color = if (active) accent.copy(alpha = 0.13f) else colors.surfaceBg,
                    border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.55f) else colors.lineStrong),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(Modifier.heightIn(min = 36.dp).padding(horizontal = 9.dp), contentAlignment = Alignment.Center) {
                        Text(label(item), style = YumeType.sm,
                            color = if (active) accent else colors.textSecondary,
                            textDecoration = if (rejected) TextDecoration.LineThrough else null)
                    }
                }
            }
        }
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun FilterChipsPreview() {
    YumePreview { FilterChips("Тип", listOf("Сериал", "Фильм"), setOf("Сериал"), { it }, {}) }
}

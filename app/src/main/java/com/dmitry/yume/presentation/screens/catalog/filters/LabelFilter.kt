package com.dmitry.yume.presentation.screens.catalog.filters

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.FilterOptions
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
internal fun LabelFilter(tag: Boolean, filters: FilterOptions, onOpen: () -> Unit) {
    val included = if (tag) filters.tags else filters.genres
    val excluded = if (tag) filters.excludeTags else filters.excludeGenres
    val summary = buildList {
        if (included.isNotEmpty()) add("Выбрано: ${included.size}")
        if (excluded.isNotEmpty()) add("Исключено: ${excluded.size}")
    }.joinToString(" · ")
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpen).heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(if (tag) "Теги" else "Жанры", style = YumeType.bodyMedium, color = colors.textPrimary)
        Text(summary.ifBlank { "Выбрать" }, Modifier.weight(1f), textAlign = TextAlign.End,
            style = YumeType.sm, color = if (summary.isEmpty()) colors.textSecondary else colors.violet)
        Icon(painterResource(R.drawable.angle_small_right), null, Modifier.size(16.dp), tint = colors.textSecondary)
    }
}

@Composable
internal fun MatchMode(any: Boolean, onMode: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup().background(colors.surfaceCard, RoundedCornerShape(12.dp)).padding(4.dp)) {
        listOf(false, true).forEach { option ->
            val selected = option == any
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                    .background(if (selected) colors.accent else colors.surfaceCard)
                    .selectable(selected, role = Role.RadioButton) { onMode(option) }
                    .heightIn(min = 38.dp).padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(if (option) "Хотя бы один" else "Все выбранные", style = YumeType.sm,
                    color = if (selected) colors.textPrimary else colors.textSecondary, textAlign = TextAlign.Center)
            }
        }
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun LabelFilterPreview() {
    YumePreview { LabelFilter(true, FilterOptions(tags = setOf(1, 2)), {}) }
}

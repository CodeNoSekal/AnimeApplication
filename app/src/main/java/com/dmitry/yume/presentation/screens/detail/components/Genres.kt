package com.dmitry.yume.presentation.screens.detail.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun Genres(
    genres: List<String>?,
    tags: List<String> = emptyList(),
    onLabelClick: (String, Boolean) -> Unit = { _, _ -> },
) {
    val labels = remember(genres, tags) {
        (genres.orEmpty().map { it.trim() to false } + tags.map { it.trim() to true })
            .filter { it.first.isNotEmpty() }.distinct()
    }
    if (labels.isEmpty()) return
    var expanded by rememberSaveable(labels) { mutableStateOf(false) }
    SubcomposeLayout(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { constraints ->
        val gap = 6.dp.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val chips = subcompose("labels") {
            labels.forEach { (name, tag) -> GenreButton(name, tag) { onLabelClick(name, tag) } }
        }.map { it.measure(loose) }

        fun measureToggle(hidden: Int) = subcompose(hidden) {
            GenreButton(if (expanded) "Свернуть" else "ещё $hidden") { expanded = !expanded }
        }.single().measure(loose)

        val positions = mutableListOf<Pair<Int, Int>>()
        var x = 0
        var y = 0
        var rowHeight = 0
        var row = 1
        fun nextRow() {
            y += rowHeight + gap
            x = 0
            rowHeight = 0
            row++
        }
        for (chip in chips) {
            if (x > 0 && x + chip.width > constraints.maxWidth) {
                if (!expanded && row == 2) break
                nextRow()
            }
            positions.add(x to y)
            x += chip.width + gap
            rowHeight = maxOf(rowHeight, chip.height)
        }
        val toggle = if (expanded || positions.size < labels.size) {
            var button = measureToggle(labels.size - positions.size)
            if (expanded && x + button.width > constraints.maxWidth) nextRow()
            // Removing a chip can change the number of digits in the counter.
            while (!expanded && positions.lastOrNull()?.second == y && x + button.width > constraints.maxWidth) {
                x = positions.removeAt(positions.lastIndex).first
                button = measureToggle(labels.size - positions.size)
            }
            rowHeight = maxOf(rowHeight, button.height)
            button
        } else null
        layout(constraints.maxWidth, y + rowHeight) {
            positions.forEachIndexed { index, (left, top) -> chips[index].placeRelative(left, top) }
            toggle?.placeRelative(x, y)
        }
    }
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun GenresPreview() {
    YumePreview {
        Genres(listOf("Фэнтези", "Драма", "Сёнен"), listOf("Магия", "Военное", "Взросление", "Дружба", "Алхимия"))
    }
}

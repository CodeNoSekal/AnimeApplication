package com.dmitry.yume.presentation.screens.catalog.filters.parts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.FilterOptions
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatingPart(filters: FilterOptions, onRating: (Double?, Double?) -> Unit) {
    val low = filters.minRating ?: 0.0
    val high = filters.maxRating ?: 10.0
    fun format(value: Double) = value.toString().removeSuffix(".0").replace('.', ',')
    val thumb = @Composable {
        Box(Modifier.size(20.dp).background(colors.accent, CircleShape))
    }
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Рейтинг", style = YumeType.bodyMedium)
            Text("${format(low)} — ${format(high)}", style = YumeType.bodyMedium, color = colors.violet)
        }
        RangeSlider(
            value = low.toFloat()..high.toFloat(),
            valueRange = 0f..10f,
            steps = 99,
            onValueChange = { range ->
                val from = (range.start * 10).roundToInt() / 10.0
                val to = (range.endInclusive * 10).roundToInt() / 10.0
                onRating(from.takeIf { it > 0 }, to.takeIf { it < 10 })
            },
            startThumb = { thumb() },
            endThumb = { thumb() },
            track = { state ->
                val start = state.activeRangeStart / 10f
                val end = state.activeRangeEnd / 10f
                BoxWithConstraints(Modifier.fillMaxWidth().height(6.dp).background(colors.surfaceElevated, CircleShape)) {
                    Box(Modifier.offset(x = maxWidth * start).fillMaxHeight()
                        .fillMaxWidth((end - start).coerceIn(0f, 1f)).background(colors.accent, CircleShape))
                }
            }
        )
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun RatingPartPreview() {
    YumePreview { RatingPart(FilterOptions(minRating = 6.5)) { _, _ -> } }
}

package com.dmitry.yume.presentation.screens.collections

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeType
import com.dmitry.yume.presentation.ui.theme.label
import com.dmitry.yume.presentation.ui.theme.statusColor
import kotlin.time.Duration.Companion.milliseconds


@Composable
fun CollectionsTabRow(
    tabs: List<CollectionTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YumeTheme.colors
    val targetTabColor = tabs[selectedIndex].status?.let { colors.statusColor(it) } ?: colors.accent

    val currentTabColor = animateColorAsState(
        targetValue = targetTabColor,
        animationSpec = tween(durationMillis = 250),
        label = "collectionTabColor"
    ).value

    PrimaryScrollableTabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier,
        edgePadding = 0.dp,
        containerColor = MaterialTheme.colorScheme.background,
        divider = {},
        indicator = {
            TabRowDefaults.PrimaryIndicator(
                modifier = Modifier.tabIndicatorOffset(
                    selectedTabIndex = selectedIndex,
                    matchContentSize = true
                ),
                width = Dp.Unspecified,
                color = currentTabColor
            )
        }
    ) {
        tabs.forEachIndexed { index, tab ->
            Tab(
                selected = index == selectedIndex,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = tab.status?.label() ?: "Избранное",
                        style = YumeType.bodyMedium
                    )
                },
                selectedContentColor = currentTabColor,
                unselectedContentColor = YumeTheme.colors.textPrimary
            )
        }
    }
}

@Preview(group = "Коллекции", locale = "ru", widthDp = 360)
@Composable
private fun CollectionsTabRowPreview() {
    YumePreview {
        CollectionsTabRow(CollectionTab.entries, 0, {})
    }
}

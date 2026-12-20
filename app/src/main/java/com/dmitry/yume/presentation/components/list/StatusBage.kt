package com.dmitry.yume.presentation.components.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import com.dmitry.yume.presentation.ui.theme.label
import com.dmitry.yume.presentation.ui.theme.statusColor

@Composable
fun StatusBadge(
    status: WatchStatus?,
    modifier: Modifier,
    compact: Boolean = false,
){
    if (status == null)
        return

    Surface(
        color = colors.statusColor(status),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
            .padding(bottom = 5.dp)
    ) {
        Text(
            text = status.label(),
            style = YumeType.xs.copy(
                fontSize = if (compact) 9.sp else YumeType.xs.fontSize,
                lineHeight = if (compact) 13.sp else YumeType.xs.lineHeight,
                fontWeight = FontWeight.Bold,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.65f),
                    offset = Offset(0f, 1f),
                    blurRadius = 4f
                )
            ),
            color = colors.textPrimary,
            modifier = Modifier
                .padding(horizontal = if (compact) 4.dp else 5.dp, vertical = 1.dp)
        )
    }
}

@Preview(name = "Статусы просмотра", group = "Компоненты", locale = "ru", widthDp = 360)
@Composable
private fun StatusBadgePreview() {
    YumePreview {
        FlowRow(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WatchStatus.entries.forEach { StatusBadge(status = it, modifier = Modifier) }
        }
    }
}

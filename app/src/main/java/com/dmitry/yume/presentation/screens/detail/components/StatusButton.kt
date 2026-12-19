package com.dmitry.yume.presentation.screens.detail.components

import com.dmitry.yume.presentation.ui.theme.label
import com.dmitry.yume.presentation.ui.theme.statusColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.detail.StatusViewState
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun StatusButton(
    onClick: () -> Unit,
    statusState: StatusViewState,
    enabled: Boolean = true,
) {

    val mainColor =
        Color.Black.copy(alpha = 0.1f)

    val watchStatus = (statusState as? StatusViewState.Success)?.status?.watchStatus
    val contentColor = watchStatus?.let { colors.statusColor(it) } ?: colors.textMuted

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = mainColor,
        border = BorderStroke(1.dp, contentColor),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (statusState is StatusViewState.Success) {
                Text(
                    text = watchStatus?.label() ?: stringResource(R.string.status_add_to_list),
                    style = YumeType.bodyMedium,
                    color = contentColor,
                )
            }

            if (statusState is StatusViewState.Loading) {
                CircularProgressIndicator(
                    Modifier.size(20.dp), strokeWidth = 2.dp,
                    color = colors.textMuted
                )
            }

            if (statusState is StatusViewState.Error) {
                Icon(
                    painterResource(R.drawable.cross_24),
                    contentDescription = null,
                    Modifier.size(18.dp),
                    tint = colors.textMuted
                )
            }
        }
    }
}

@Preview(name = "Кнопка статуса", group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun StatusButtonPreview() {
    YumePreview {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusButton(onClick = {}, statusState = StatusViewState.Success(PreviewData.personal))
            StatusButton(
                onClick = {},
                statusState = StatusViewState.Success(PreviewData.personal.copy(watchStatus = null)),
            )
            StatusButton(onClick = {}, statusState = StatusViewState.Loading)
        }
    }
}

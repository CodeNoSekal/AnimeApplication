package com.dmitry.yume.presentation.screens.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.Status
import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import com.dmitry.yume.presentation.ui.theme.label

@Composable
fun StatusPickerContent(
    status: Status,
    onStatusSelected: (WatchStatus?) -> Unit,
    enabled: Boolean = true,
) {

    val options = listOf(null) + WatchStatus.entries

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Статус просмотра",
            style = YumeType.h2,
            color = colors.textPrimary,
            modifier = Modifier
                .padding(bottom = 8.dp)
        )

        options.forEach { value ->
            StatusOption(
                text = value?.label() ?: stringResource(R.string.status_none),
                status = value,
                selected = status.watchStatus == value,
                onClick = { onStatusSelected(value) },
                enabled = enabled
            )
        }
    }

}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun StatusPickerPreview() {
    YumePreview {
        StatusPickerContent(PreviewData.personal, onStatusSelected = {})
    }
}

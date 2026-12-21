package com.dmitry.yume.presentation.screens.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.AnimeDetailed
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.detail.detailPlaybackLabel
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun PlayButton(
    onPlayClick: (Int) -> Unit,
    animeData: AnimeDetailed
){
    Button(
        onClick = { onPlayClick(animeData.id) },
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accent,
            disabledContainerColor = colors.surfaceRaised,
            disabledContentColor = colors.textSecondary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .heightIn(min = 48.dp),
        enabled = animeData.canWatch || animeData.showWatchOptions
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (animeData.canWatch) {
                Icon(
                    painterResource(
                        id = R.drawable.play_24
                    ),
                    contentDescription = null,
                    Modifier.size(15.dp)
                )
            }
            Text(
                text = detailPlaybackLabel(animeData),
                style = YumeType.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
    if (animeData.licensed) {
        Text(
            "Данный материал лицензирован на территории вашей страны",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp),
            style = YumeType.sm,
            color = colors.textSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun PlayButtonPreview() {
    YumePreview {
        PlayButton({}, PreviewData.detail)
    }
}

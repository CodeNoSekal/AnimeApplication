package com.dmitry.yume.presentation.screens.detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun GenreButton(
    genre: String,
    tag: Boolean = false,
    onClick: () -> Unit = {},
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (tag) colors.violet.copy(alpha = 0.1f) else colors.surfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = colors.lineStrong.copy(alpha = 0.2f)
        ),
        modifier = Modifier
            .wrapContentSize()
            .clickable(onClick = onClick)
    ) {
        Text(
            text = genre,
            style = YumeType.sm,
            color = if (tag) colors.violet else colors.textPrimary,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun GenreButtonPreview() {
    YumePreview {
        GenreButton("Фэнтези")
    }
}

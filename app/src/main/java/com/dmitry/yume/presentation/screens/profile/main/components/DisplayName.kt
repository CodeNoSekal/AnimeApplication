package com.dmitry.yume.presentation.screens.profile.main.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun DisplayName(
    displayName: String?
){
    Text(
        text = displayName ?: "",
        style = YumeType.display,
        color = colors.textPrimary
    )
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360)
@Composable
private fun DisplayNamePreview() {
    YumePreview {
        DisplayName("Дмитрий")
    }
}

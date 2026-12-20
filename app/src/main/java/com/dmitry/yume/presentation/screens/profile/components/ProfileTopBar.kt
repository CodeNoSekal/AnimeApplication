package com.dmitry.yume.presentation.screens.profile.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.presentation.components.BackTopBar
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun ProfileTopBar(title: String, onBackClick: () -> Unit) {
    BackTopBar(title, onBackClick)
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360)
@Composable
private fun ProfileTopBarPreview() {
    YumePreview {
        ProfileTopBar("Редактирование профиля", {})
    }
}

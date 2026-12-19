package com.dmitry.yume.presentation.screens.profile.main.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.screens.profile.main.ProfileContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileActionsTopBar(
    onEditClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TopBarIconButton(
            onClick = onEditClick,
            icon = R.drawable.pencil,
        )

        TopBarIconButton(
            onClick = onSettingsClick,
            icon = R.drawable.settings_24,
        )
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360)
@Composable
private fun ProfileActionsTopBarPreview() {
    YumePreview {
        ProfileContent(
            userStats = ProfilePreviewData.userStats,
            onEditClick = {},
            onSettingsClick = {},
            onRefresh = { },
            isRefreshing = false,
            user = ProfilePreviewData.user,
        )
    }
}
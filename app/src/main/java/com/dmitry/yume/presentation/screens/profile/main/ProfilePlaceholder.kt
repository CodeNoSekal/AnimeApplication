package com.dmitry.yume.presentation.screens.profile.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.components.SkeletonBlock
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
internal fun ProfilePlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 32.dp)
            .clearAndSetSemantics { contentDescription = "Загрузка профиля" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(70.dp))

        SkeletonBlock(Modifier.size(120.dp), cornerRadius = 28.dp)

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SkeletonBlock(Modifier.width(150.dp).height(22.dp))
            SkeletonBlock(Modifier.width(190.dp).height(12.dp), subdued = true)
        }
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileLoadingPreview() {
    YumePreview {
        ProfilePlaceholder()
    }
}

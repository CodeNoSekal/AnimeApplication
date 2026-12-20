package com.dmitry.yume.presentation.screens.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview

@Composable
fun Glowing() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(360.dp)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.34f),
                        Color.Transparent,
                    ),
                    center = Offset(x = Float.POSITIVE_INFINITY, y = 0f),
                    radius = with(androidx.compose.ui.platform.LocalDensity.current) { 360.dp.toPx() },
                )
            )
    )
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360)
@Composable
private fun GlowingPreview() {
    YumePreview {
        Glowing()
    }
}

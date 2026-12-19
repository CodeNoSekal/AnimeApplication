package com.dmitry.yume.presentation.screens.profile.main.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors

@Composable
fun TopBarIconButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: Int,
) {
    Surface(
        modifier = modifier
            .size(45.dp)
        ,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceCard.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, colors.line),

    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = if (icon == R.drawable.pencil) "Редактировать профиль" else "Настройки",
                modifier = Modifier
                    .size(16.dp),
                tint = colors.textPrimary.copy(alpha = 0.8f)
            )
        }

    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360)
@Composable
private fun TopBarIconButtonPreview() {
    YumePreview {
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            repeat(5){
                TopBarIconButton(
                    onClick = {},
                    icon = R.drawable.pencil
                )
            }
        }
    }
}
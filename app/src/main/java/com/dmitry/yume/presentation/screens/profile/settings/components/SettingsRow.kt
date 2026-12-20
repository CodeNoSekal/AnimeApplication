package com.dmitry.yume.presentation.screens.profile.settings.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun SettingsRow(
    title: String,
    subTitle: String,
    icon: Int,
    arrow: Boolean = true,
    onClick: () -> Unit,
    iconTint: Color,
    titleColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.15f))
                .padding(10.dp)
                .size(16.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            Text(
                text = title,
                style = YumeType.body.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = titleColor,
            )

            Text(
                text = subTitle,
                style = YumeType.xs,
                color = colors.textMuted,
            )
        }

        if (arrow) {
            Icon(
                painterResource(R.drawable.angle_small_right),
                contentDescription = null,
                tint = colors.textMuted.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360)
@Composable
private fun SettingsRowPreview() {
    YumePreview {
        SettingsRow("Почта", "user@example.org", R.drawable.envelope_24, onClick = {}, iconTint = Color.White, titleColor = Color.White)
    }
}

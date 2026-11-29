package com.dmitry.yume.presentation.screens.profile.main.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.PreviewImages
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun PlusBadge() {
    Icon(
        painter = painterResource(R.drawable.bolt),
        contentDescription = null,
        tint = colors.accent,
        modifier = Modifier
            .padding(vertical = 4.dp)
            .size(14.dp)
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF14131A)
@Composable
private fun PlusBadgePreview() {
    YumeTheme {
        PreviewImages {
            PlusBadge()
        }
    }
}


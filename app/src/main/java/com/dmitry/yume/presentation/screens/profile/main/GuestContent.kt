package com.dmitry.yume.presentation.screens.profile.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.components.BaseButton
import com.dmitry.yume.presentation.preview.PreviewImages
import com.dmitry.yume.presentation.screens.profile.components.Glowing
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun GuestContent(

){
    Box(
        modifier = Modifier
            .fillMaxSize()
    ){
        Glowing()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(top = 80.dp, ),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.user_24),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.accent.copy(alpha = 0.1f))
                        .border(1.dp, colors.accent.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                        .padding(20.dp)

                )

                Text(
                    text = "Ваш профиль \nв Yume",
                    style = YumeType.h1.copy(
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = colors.textPrimary
                )

                Text(
                    text = "Войдите, чтобы ничего не потерялось - списки и прогресс сохраняются на всех устройствах.",
                    style = YumeType.body,
                    color = colors.textMuted
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.accent)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Создать аккаунт",
                        color = colors.textPrimary,
                        style = YumeType.body.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, colors.line, RoundedCornerShape(14.dp))
                        .background(colors.surfaceCard)
                        .padding(14.dp)

                ) {
                    Text(
                        text = "У меня уже есть аккаунт",
                        color = colors.textPrimary,
                        style = YumeType.body.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14131A)
@Composable
private fun ContentPreviewContent() {
    YumeTheme {
        PreviewImages {
            GuestContent(
            )
        }
    }
}
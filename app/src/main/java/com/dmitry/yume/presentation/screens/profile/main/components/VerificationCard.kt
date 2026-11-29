package com.dmitry.yume.presentation.screens.profile.main.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.dmitry.yume.presentation.preview.PreviewImages
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun VerificationCard(
    email: String,
    onVerificationClick: () -> Unit
){
    Column(
        modifier = Modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val shape = RoundedCornerShape(20.dp)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    colors.surfaceCard
                )
                .border(1.dp, colors.line, shape)
                .padding(14.dp)
            ,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {

                Icon(
                    painter = painterResource(R.drawable.envelope_24),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.accent.copy(alpha = 0.2f))
                        .padding(10.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxHeight(),
                ) {
                    Text(
                        text = "Подтвердите почту",
                        style = YumeType.body.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.textPrimary
                    )

                    Text(
                        text = "Код придёт на $email",
                        style = YumeType.sm.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textMuted
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.accent)
                    .clickable(
                        onClick = onVerificationClick
                    ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    text = "Получить код",
                    style = YumeType.body.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textPrimary
                )
            }
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFF14131A)
@Composable
private fun ProfileCardPreview() {
    YumeTheme {
        PreviewImages {
            VerificationCard(
                email = ProfilePreviewData.user.email,
                onVerificationClick = {},
            )
        }
    }
}
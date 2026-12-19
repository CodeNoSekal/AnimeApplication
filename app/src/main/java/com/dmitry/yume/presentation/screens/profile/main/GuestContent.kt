package com.dmitry.yume.presentation.screens.profile.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.profile.components.Glowing
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun GuestContent(
    onLoginClick: () -> Unit,
    onRegistrationClick: () -> Unit,
    lists: Boolean = false,
) {
    Box(Modifier.fillMaxSize()) {
        Glowing()
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painterResource(if (lists) R.drawable.heart_24 else R.drawable.user_24),
                contentDescription = null, tint = colors.accentHover,
                modifier = Modifier.background(colors.accentSoft, RoundedCornerShape(24.dp))
                    .padding(22.dp).size(36.dp)
            )
            Spacer(Modifier.height(24.dp))
            Text(if (lists) "Войдите, чтобы открыть списки" else "Ваш профиль в Yume",
                style = YumeType.display, textAlign = TextAlign.Center, color = colors.textPrimary)
            Spacer(Modifier.height(12.dp))
            Text(
                if (lists) "Добавляйте аниме в избранное и отмечайте, что смотрите сейчас и что хотите посмотреть позже."
                else "Сохраняйте списки, ставьте оценки и продолжайте просмотр на любом устройстве.",
                style = YumeType.body, color = colors.textSecondary, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))
            Button(onClick = onLoginClick, shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                Text("Войти", style = YumeType.bodyMedium)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onRegistrationClick, shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.lineStrong),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                Text("Создать аккаунт", style = YumeType.bodyMedium, color = colors.textPrimary)
            }
        }
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360, heightDp = 700)
@Composable
private fun GuestProfilePreview() {
    YumePreview { GuestContent({}, {}) }
}

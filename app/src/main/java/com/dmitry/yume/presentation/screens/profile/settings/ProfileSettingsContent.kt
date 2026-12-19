package com.dmitry.yume.presentation.screens.profile.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.User
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.screens.profile.components.ProfileTopBar
import com.dmitry.yume.presentation.screens.profile.settings.components.SettingsRow
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun ProfileSettingsContent(
    modifier: Modifier = Modifier,
    user: User,
    error: String? = null,
    onEmailClick: () -> Unit,
    onPasswordClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onLogoutAllClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    var confirmLogoutAll by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = { ProfileTopBar("Настройки", onBackClick) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            error?.let { Text(it, color = colors.danger) }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "ВХОД И БЕЗОПАСНОСТЬ",
                    style = YumeType.xs.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textMuted,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceCard)
                        .border(1.dp, colors.line, RoundedCornerShape(14.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SettingsRow(
                        title = "Почта",
                        subTitle = user.email,
                        icon = R.drawable.envelope_24,
                        onClick = onEmailClick,
                        iconTint = colors.violet,
                        titleColor = colors.textPrimary
                    )

                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth(0.9f),
                        color = colors.line
                    )

                    SettingsRow(
                        title = "Пароль",
                        subTitle = "Сменить пароль",
                        icon = R.drawable.key_24,
                        onClick = onPasswordClick,
                        iconTint = colors.violet,
                        titleColor = colors.textPrimary
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "СЕАНСЫ",
                    style = YumeType.xs.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textMuted,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceCard)
                        .border(1.dp, colors.line, RoundedCornerShape(14.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SettingsRow(
                        title = "Выйти из аккаунта",
                        subTitle = "На этом устройстве",
                        icon = R.drawable.exit_24,
                        onClick = onLogoutClick,
                        iconTint = colors.violet,
                        titleColor = colors.textPrimary
                    )

                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth(0.9f),
                        color = colors.line
                    )

                    SettingsRow(
                        title = "Выйти на всех устройствах",
                        subTitle = "Потребуется войти заново везде",
                        icon = R.drawable.exit_24,
                        onClick = {
                            confirmLogoutAll = true
                        },
                        iconTint = colors.danger,
                        titleColor = colors.danger
                    )
                }
            }
        }
    }

    if (confirmLogoutAll) {
        AlertDialog(
            onDismissRequest = { confirmLogoutAll = false },
            title = { Text("Завершить все сеансы?") },
            text = { Text("Потребуется повторно войти на этом и остальных устройствах.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogoutAll = false
                    onLogoutAllClick()
                }) { Text("Выйти везде", color = YumeTheme.colors.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogoutAll = false }) { Text("Отмена") }
            },
        )
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileSettingsContentPreview() {
    YumePreview {
        ProfileSettingsContent(
            user = ProfilePreviewData.user,
            onEmailClick = {},
            onPasswordClick = {},
            onLogoutAllClick = { },
            onBackClick = { },
            onLogoutClick = {},
        )
    }
}

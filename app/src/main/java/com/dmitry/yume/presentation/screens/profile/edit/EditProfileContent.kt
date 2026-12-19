package com.dmitry.yume.presentation.screens.profile.edit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.components.BaseButton
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.auth.components.YumeTextField
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.screens.profile.components.Avatar
import com.dmitry.yume.presentation.screens.profile.components.ProfileTopBar
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileContent(
    onBackClick: () -> Unit,
    form: EditProfileForm,
    onDisplayNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    suggestUsername: () -> Unit,
    save: () -> Unit,
    onChangePhoto: () -> Unit,
    onDeletePhoto: () -> Unit,
){
    Scaffold(
        topBar = { ProfileTopBar("Редактирование профиля", onBackClick) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Avatar(form.user.avatarUrl)

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(horizontal = 20.dp)
            ) {
                BaseButton(
                    onClick = onChangePhoto,
                    modifier = Modifier
                        .weight(1f),
                    text = "Сменить фото",
                    disabled = form.saveStatus == SaveStatus.Saving,
                )

                TextButton(
                    onClick = onDeletePhoto,
                    enabled = !form.user.avatarUrl.isNullOrBlank() && form.saveStatus != SaveStatus.Saving,
                    modifier = Modifier
                        .weight(1f),
                ) {
                    Text(
                        text = "Удалить",
                        color = if (form.user.avatarUrl.isNullOrBlank()) colors.textMuted else colors.danger,
                        style = YumeType.body.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            when (val status = form.saveStatus) {
                is SaveStatus.Failed -> Text(status.message, color = colors.danger, style = YumeType.sm)
                SaveStatus.Saved -> Text("Изменения сохранены", color = colors.success, style = YumeType.sm)
                SaveStatus.Saving -> CircularProgressIndicator(Modifier.size(20.dp))
                SaveStatus.Idle -> Unit
            }
            val focusManager = LocalFocusManager.current
            val imeVisible = WindowInsets.isImeVisible

            var wasImeVisible by remember {
                mutableStateOf(imeVisible)
            }

            LaunchedEffect(imeVisible) {
                if (wasImeVisible && !imeVisible) {
                    focusManager.clearFocus()
                }

                wasImeVisible = imeVisible
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Отображаемое имя",
                        style = YumeType.sm.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Text(
                        text = "${form.displayName.length}/32",
                        color = colors.textMuted,
                        style = YumeType.xs
                    )
                }


                YumeTextField(
                    value = form.displayName,
                    onValueChange = onDisplayNameChange,
                    placeholder = "Отображаемое имя",
                    leadingIcon = R.drawable.user_24,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Имя пользователя",
                        style = YumeType.sm.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = suggestUsername)
                            .padding(5.dp)
                    ) {
                        Text(
                            text = "Предложить",
                            color = colors.accent,
                            style = YumeType.sm.copy(
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }

                YumeTextField(
                    value = form.username,
                    onValueChange = onUsernameChange,
                    placeholder = "Логин",
                    leadingIcon = R.drawable.user_24,
                    modifier = Modifier.fillMaxWidth(),
                    isError = form.usernameCheck == UsernameStatus.Taken,
                    errorText = if (form.usernameCheck == UsernameStatus.Taken) "Логин уже занят" else null,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when (form.usernameCheck) {
                            UsernameStatus.Checking -> "Проверяем логин…"
                            UsernameStatus.Available -> "Логин доступен"
                            UsernameStatus.Taken -> "Логин занят"
                            is UsernameStatus.Failed -> form.usernameCheck.message
                            is UsernameStatus.Invalid -> form.usernameCheck.message
                            UsernameStatus.Unchanged -> "Латиница, цифры и подчёркивание"
                        },
                        style = YumeType.xs,
                        color = if (form.usernameCheck == UsernameStatus.Available)
                            colors.success else colors.textMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (
                form.displayName.trim() != form.user.displayName.trim() ||
                form.username != form.user.username
            ) {
                Surface(
                    onClick = save,
                    enabled = (form.saveStatus != SaveStatus.Saving) && form.usernameCheck != UsernameStatus.Checking && form.usernameCheck != UsernameStatus.Taken,
                    shape = RoundedCornerShape(14.dp),
                    color = colors.accent,
                    border = BorderStroke(1.dp, colors.lineStrong),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (form.saveStatus == SaveStatus.Saving) "Сохраняем…" else "Сохранить",
                            style = YumeType.bodyMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun EditProfilePreview() {
    YumePreview {
        EditProfileContent(
            onBackClick = { },
            form = ProfilePreviewData.editState.form,
            onDisplayNameChange = {  },
            onUsernameChange = {  },
            suggestUsername = {},
            onChangePhoto = {}, onDeletePhoto = {}, save = {}
        )
    }
}
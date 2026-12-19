package com.dmitry.yume.presentation.screens.profile.settings.password

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.auth.components.YumeTextField
import com.dmitry.yume.presentation.screens.profile.components.ProfileTopBar
import com.dmitry.yume.presentation.screens.profile.edit.SaveStatus
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun ChangePasswordScreen(
    onBackClick: () -> Unit,
    viewModel: ChangePasswordViewModel = hiltViewModel(),
    onPasswordChanged: () -> Boolean,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val passwordStatus =
        (state as? ChangePasswordViewState.Editing)?.passwordStatus

    LaunchedEffect(passwordStatus) {
        if (passwordStatus == SaveStatus.Saved) {
            onPasswordChanged()
        }
    }

    when (state) {
        ChangePasswordViewState.Closed ->
            LaunchedEffect(Unit) { onBackClick() }

        is ChangePasswordViewState.Editing -> {
            ChangePasswordContent(
                state = state as ChangePasswordViewState.Editing,
                onBackClick = onBackClick,
                onOldPasswordChange = viewModel::oldPasswordChange,
                onNewPasswordChange = viewModel::newPasswordChange,
                onNewPasswordCopyChange = viewModel::newPasswordCopyChange,
                onSavePassword = viewModel::savePassword,
            )
        }
    }
}

@Composable
fun ChangePasswordContent(
    state: ChangePasswordViewState.Editing,
    onBackClick: () -> Unit,
    onOldPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onNewPasswordCopyChange: (String) -> Unit,
    onSavePassword: () -> Unit,
) {
    Scaffold(
        topBar = { ProfileTopBar("Изменить пароль", onBackClick) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding).imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
            ,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PasswordField(
                label = "Введите текущий пароль",
                value = state.oldPassword,
                onChange = onOldPasswordChange,
                isError = false,
            )

            PasswordField(
                label = "Введите новый пароль",
                value = state.newPassword,
                onChange = onNewPasswordChange,
                isError = false,
            )

            PasswordField(
                label = "Повторите новый пароль",
                value = state.newPasswordCopy,
                onChange = onNewPasswordCopyChange,
                isError = (state.newPassword != state.newPasswordCopy),
                errorText = "Пароли не совпадают"
            )

            (state.passwordStatus as? SaveStatus.Failed)?.let {
                Text(it.message, color = colors.danger, style = YumeType.sm)
            }
            Spacer(
                modifier = Modifier.weight(1f)
            )

            Surface(
                onClick = onSavePassword,
                enabled = (state.passwordStatus != SaveStatus.Saving),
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
                        text = if (state.passwordStatus == SaveStatus.Saving) "Сохраняем…" else "Сохранить",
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

@Composable
private fun PasswordField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    isError: Boolean,
    errorText: String? = null,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    YumeTextField(
        value = value,
        onValueChange = onChange,
        placeholder = label,
        leadingIcon = R.drawable.key_24,
        isPassword = true,
        passwordVisible = visible,
        onTogglePassword = { visible = !visible },
        isError = isError,
        errorText = errorText,
    )
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun ChangePasswordPreview() {
    YumePreview {
        ChangePasswordContent(
            state = ChangePasswordViewState.Editing(),
            onBackClick = { },
            onOldPasswordChange = {},
            onNewPasswordChange = {},
            onNewPasswordCopyChange = {},
            onSavePassword = {},
        )
    }
}

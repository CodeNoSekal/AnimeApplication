package com.dmitry.yume.presentation.screens.profile.settings.email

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
fun ChangeEmailScreen(
    onBackClick: () -> Unit,
    onVerificationRequired: () -> Unit,
    viewModel: ChangeEmailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (state) {
        ChangeEmailViewState.Closed ->
            LaunchedEffect(Unit) { onBackClick() }

        is ChangeEmailViewState.Editing -> {
            ChangeEmailContent(
                state = state as ChangeEmailViewState.Editing,
                onBackClick = onBackClick,
                onVerificationRequired = onVerificationRequired,
                onPasswordChange = viewModel::passwordChange,
                onNewEmailChange = viewModel::newEmailChange,
                onSaveEmail = viewModel::saveEmail,
            )
        }
    }
}

@Composable
fun ChangeEmailContent(
    state: ChangeEmailViewState.Editing,
    onBackClick: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onNewEmailChange: (String) -> Unit,
    onSaveEmail: () -> Unit,
    onVerificationRequired: () -> Unit
) {
    LaunchedEffect(state.saveStatus) {
        if (state.saveStatus == SaveStatus.Saved){
            onVerificationRequired()
        }
    }

    Scaffold(
        topBar = { ProfileTopBar("Изменить почту", onBackClick) },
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
                label = "Введите пароль",
                value = state.password,
                onChange = onPasswordChange,
                isError = false,
            )

            YumeTextField(
                value = state.newEmail,
                onValueChange = onNewEmailChange,
                placeholder = "Введите новую почту",
                leadingIcon = R.drawable.envelope_24,
                isPassword = false,
            )

            (state.saveStatus as? SaveStatus.Failed)?.let {
                Text(it.message, color = colors.danger, style = YumeType.sm)
            }
            Spacer(
                modifier = Modifier.weight(1f)
            )

            Surface(
                onClick = onSaveEmail,
                enabled = (state.saveStatus != SaveStatus.Saving),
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
                        text = if (state.saveStatus == SaveStatus.Saving) "Сохраняем…" else "Сохранить",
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
private fun ChangeEmailPreview() {
    YumePreview {
        ChangeEmailContent(
            state = ChangeEmailViewState.Editing(),
            onBackClick = { },
            onPasswordChange = {},
            onNewEmailChange = {},
            onVerificationRequired = {},
            onSaveEmail = {},
        )
    }
}

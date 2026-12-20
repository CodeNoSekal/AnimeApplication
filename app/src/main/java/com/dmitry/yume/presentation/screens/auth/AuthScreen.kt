package com.dmitry.yume.presentation.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Checkbox
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.style.TextDecoration
import com.dmitry.yume.domain.repository.DocumentVersions
import com.dmitry.yume.presentation.ui.theme.YumeType
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.auth.components.YumeTextField

@Composable
fun AuthScreen(
    onAuthorized: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                AuthEvent.NavigateToHome -> onAuthorized()
            }
        }
    }

    AuthContent(
        state = state,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        togglePasswordVisibility = viewModel::togglePasswordVisibility,
        submit = viewModel::submit,
        onConfirm = viewModel::toggleConfirmation,
        onRetry = viewModel::loadDocuments,
        toggleMode = viewModel::toggleMode,
    )
}

@Composable
internal fun AuthContent(
    state: AuthViewState,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    togglePasswordVisibility: () -> Unit,
    submit: () -> Unit,
    toggleMode: () -> Unit,
    onConfirm: (Confirmation) -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val login = state.mode == AuthMode.Login

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.34f),
                            Color.Transparent,
                        ),
                        center = Offset(x = Float.POSITIVE_INFINITY * 0.7f, y = 0f),
                        radius = with(androidx.compose.ui.platform.LocalDensity.current) { 360.dp.toPx() }
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 26.dp)
                .padding(top = if (login) 64.dp else 36.dp, bottom = 28.dp)
        ) {
            Image(painterResource(R.drawable.ic_yume_logo), contentDescription = "Yume",
                modifier = Modifier.size(60.dp))
            Spacer(Modifier.height(if (login) 30.dp else 14.dp))

            Text(if (login) "С возвращением" else "Регистрация",
                style = MaterialTheme.typography.displaySmall, color = colors.textPrimary)
            Spacer(Modifier.height(10.dp))
            Text(
                if (login) "Войдите, чтобы продолжить смотреть и вести списки."
                else if (state.documentsError != null) "Документы Yume доступны для ознакомления."
                else "Создайте аккаунт Yume, чтобы вести списки и сохранять прогресс.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(max = 300.dp)
            )
            Spacer(Modifier.height(if (login) 32.dp else 20.dp))

            if (!login && state.documents == null) {
                if (state.documentsError == null) {
                    CircularProgressIndicator(Modifier.size(24.dp))
                } else {
                    Text(state.documentsError, style = YumeType.bodyMedium, color = colors.textPrimary)
                    Spacer(Modifier.height(12.dp))
                    RegistrationDocuments(state, onConfirm)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onRetry, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Text("Проверить снова")
                    }
                }
            } else {

                if (!login) {
                    YumeTextField(
                        value = state.displayName, onValueChange = onDisplayNameChange,
                        placeholder = "Имя", leadingIcon = R.drawable.user_24,
                        isError = state.displayNameError != null, errorText = state.displayNameError
                    )
                    Spacer(Modifier.height(12.dp))
                }

                YumeTextField(
                    value = state.email, onValueChange = onEmailChange,
                    placeholder = "Эл. почта", leadingIcon = R.drawable.envelope_24,
                    keyboardType = KeyboardType.Email,
                    isError = state.emailError != null, errorText = state.emailError,
                )
                Spacer(Modifier.height(12.dp))
                YumeTextField(
                    value = state.password, onValueChange = onPasswordChange,
                    placeholder = "Пароль", leadingIcon = R.drawable.key_24,
                    isPassword = true, passwordVisible = state.showPassword,
                    onTogglePassword = togglePasswordVisibility,
                    isError = state.passwordError != null, errorText = state.passwordError,
                )

                if (!login) {
                    Spacer(Modifier.height(8.dp))
                    RegistrationDocuments(state, onConfirm)
                }
                state.formError?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium)
                    if (!login && state.offerDocumentRefresh) {
                        TextButton(onClick = onRetry) { Text("Обновить документы") }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = submit,
                    enabled = state.submitEnabled,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (state.isLoading)
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary)
                    else
                        Text(if (login) "Войти" else "Создать аккаунт")
                }

            }
            Spacer(Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(horizontal = 0.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    if (login) "Нет аккаунта? " else "Уже есть аккаунт? ",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    if (login) "Регистрация" else "Войти",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { toggleMode() }
                )
            }

        }
    }
}

@Preview(group = "Авторизация", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun AuthLoginPreview() {
    YumePreview {
        AuthContent(
            state = AuthViewState(email = "mira@example.com"),
            onDisplayNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            togglePasswordVisibility = {},
            submit = {},
            toggleMode = {},
        )
    }
}

@Preview(group = "Авторизация", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun AuthRegistrationPreview() {
    YumePreview {
        AuthContent(
            state = AuthViewState(mode = AuthMode.Register, displayName = "Мира",
                documents = DocumentVersions("terms-1", "privacy-1", "consent-1")),
            onDisplayNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            togglePasswordVisibility = {},
            submit = {},
            toggleMode = {},
        )
    }
}

@Composable
private fun RegistrationDocuments(state: AuthViewState, onConfirm: (Confirmation) -> Unit) {
    val handler = LocalUriHandler.current
    val context = LocalContext.current
    val versions = state.documents
    val styles = TextLinkStyles(SpanStyle(color = colors.violet, textDecoration = TextDecoration.Underline))
    fun link(url: String) = LinkAnnotation.Url(url, styles) {
        try {
            handler.openUri(url)
        } catch (_: IllegalArgumentException) {
            android.widget.Toast.makeText(context, "Не удалось открыть документ", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    if (versions == null) {
        listOf(
            "terms" to "Пользовательское соглашение",
            "privacy" to "Политика конфиденциальности",
            "consent" to "Согласие на обработку персональных данных",
        ).forEach { (path, title) ->
            Text(
                buildAnnotatedString { withLink(link("https://yumeanime.space/$path/")) { append(title) } },
                style = YumeType.sm, modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        return
    }

    Confirmation.entries.forEach { item ->
        val label = buildAnnotatedString {
            when (item) {
                Confirmation.Age -> append("Мне исполнилось 18 лет")
                Confirmation.TermsAndPrivacy -> {
                    append("Принимаю ")
                    withLink(link(versions.termsUrl)) { append("пользовательское соглашение") }
                    append(" и ")
                    withLink(link(versions.privacyUrl)) { append("политику конфиденциальности") }
                }
                Confirmation.Consent -> {
                    append("Даю ")
                    withLink(link(versions.consentUrl)) { append("согласие на обработку персональных данных") }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = item in state.confirmations,
                onCheckedChange = { onConfirm(item) },
                modifier = Modifier.semantics { contentDescription = label.text },
                enabled = !state.isLoading,
            )
            Text(
                label, style = YumeType.sm, color = colors.textPrimary,
                modifier = Modifier.clickable(enabled = !state.isLoading) { onConfirm(item) }
                    .padding(vertical = 6.dp)
            )
        }
    }
}

@Preview(group = "Авторизация", locale = "ru", widthDp = 360)
@Composable
private fun RegistrationDocumentsPreview() {
    YumePreview {
        Column {
            RegistrationDocuments(AuthViewState(documents = DocumentVersions("terms-1", "privacy-1", "consent-1")), {})
        }
    }
}

package com.dmitry.yume.presentation.screens.profile.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.presentation.preview.PreviewImages
import com.dmitry.yume.presentation.screens.ErrorScreen
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.screens.profile.components.ProfileTopBar
import com.dmitry.yume.presentation.screens.profile.main.ProfilePlaceholder
import com.dmitry.yume.presentation.ui.theme.YumeTheme

@Composable
fun ProfileSettingsScreen(
    onBackClick: () -> Unit,
    onEmailClick: () -> Unit,
    onPasswordClick: () -> Unit,
    viewModel: ProfileSettingsViewModel = hiltViewModel(),
    onLoggedOut: () -> Boolean,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = state,
        contentKey = { it::class },
        transitionSpec = { fadeIn() togetherWith fadeOut() using null  },
        label = "profile"
    ) { state ->
        when (state) {
            ProfileSettingsViewState.Loading -> {
                ProfilePlaceholder()
            }

            ProfileSettingsViewState.Guest -> {
                onLoggedOut()
            }

            is ProfileSettingsViewState.Success -> {
                ProfileSettingsContent(
                    user = state.user,
                    onEmailClick = onEmailClick,
                    onPasswordClick = onPasswordClick,
                    onLogoutClick = viewModel::logout,
                    onLogoutAllClick = viewModel::logoutAll,
                    onBackClick = onBackClick,
                )
            }

            is ProfileSettingsViewState.Error -> {
                val (title, message) = when (state.error) {
                    AppError.NoConnection -> "Нет подключения" to "Проверьте интернет и попробуйте ещё раз"
                    AppError.NotFound -> "Страница не найдена" to null
                    AppError.Server -> "Сервер недоступен" to "Попробуйте немного позже"
                    AppError.Unknown -> "Не удалось загрузить домашний экран" to null
                }

                ErrorScreen(
                    title = title,
                    message = message,
                    modifier = Modifier.systemBarsPadding()
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14131A)
@Composable
private fun ProfileSettingsScreenPreview() {
    YumeTheme {
        PreviewImages {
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
}

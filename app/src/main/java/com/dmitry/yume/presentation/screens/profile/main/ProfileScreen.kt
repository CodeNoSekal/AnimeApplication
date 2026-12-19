package com.dmitry.yume.presentation.screens.profile.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.ErrorScreen
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.screens.profile.ProfileViewModel
import com.dmitry.yume.presentation.screens.profile.ProfileViewState

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onVerificationClick: () -> Unit,
    onLoginClick: () -> Unit,
    onRegistrationClick: () -> Unit,
    onEditClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val profileState by viewModel.state.collectAsStateWithLifecycle()

    val refreshError = when (val state = profileState) {
        is ProfileViewState.Content -> state.refreshError
        is ProfileViewState.Unverified -> state.refreshError
        else -> null
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(refreshError) {
        if (refreshError != null) {
            android.widget.Toast.makeText(context, "Не удалось обновить профиль", android.widget.Toast.LENGTH_SHORT).show()
            viewModel.dismissRefreshError()
        }
    }

    AnimatedContent(
        targetState = profileState,
        contentKey = { it::class },
        transitionSpec = { fadeIn() togetherWith fadeOut() using null  },
        label = "profile"
    ) { state ->
        when (state) {
            ProfileViewState.Loading -> {
                ProfilePlaceholder()
            }

            ProfileViewState.Guest -> {
                GuestContent(onLoginClick, onRegistrationClick)
            }

            is ProfileViewState.Unverified -> {
                UnverifiedProfileContent(
                    user = state.user,
                    onEditClick = onEditClick,
                    onSettingsClick = onSettingsClick,
                    onVerificationClick = onVerificationClick,
                    isRefreshing = state.isRefreshing,
                    onRefresh = viewModel::refresh
                )
            }

            is ProfileViewState.Content -> {
                ProfileContent(
                    user = state.user,
                    userStats = state.userStats,
                    onEditClick = onEditClick,
                    onSettingsClick = onSettingsClick,
                    isRefreshing = state.isRefreshing,
                    onRefresh = viewModel::refresh
                )
            }

            is ProfileViewState.Error -> {
                val (title, message) = when (state.error) {
                    AppError.NoConnection -> "Нет подключения" to "Проверьте интернет и попробуйте ещё раз"
                    AppError.NotFound -> "Страница не найдена" to null
                    AppError.Server -> "Сервер недоступен" to "Попробуйте немного позже"
                    AppError.Unknown -> "Не удалось загрузить профиль" to null
                }

                androidx.compose.foundation.layout.Box {
                    ErrorScreen(
                        title = title, message = message, onRetry = viewModel::refresh,
                        modifier = Modifier.systemBarsPadding()
                    )
                    if (viewModel.hasAccount) {
                        com.dmitry.yume.presentation.screens.profile.main.components.ProfileActionsTopBar(
                            onEditClick, onSettingsClick
                        )
                    }
                }
            }
        }
    }
}

@Preview(group = "Профиль", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileScreenPreview() {
    YumePreview {
        ProfileContent(
            userStats = ProfilePreviewData.userStats,
            onEditClick = {},
            onSettingsClick = {},
            onRefresh = { },
            isRefreshing = false,
            user = ProfilePreviewData.user,
        )
    }
}

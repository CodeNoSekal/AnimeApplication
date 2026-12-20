package com.dmitry.yume.presentation.screens.home

import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.ErrorScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenContent(
    homeData: HomeViewState,
    progressData: ProgressViewState,
    onItemClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onPlayClick: (Int) -> Unit,
    progressActionState: ProgressActionState = ProgressActionState(),
    onRemoveProgress: (Int) -> Unit = {},
    onClearAllProgress: () -> Unit = {},
    onProgressErrorDismiss: () -> Unit = {},
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(progressActionState.error) {
        if (progressActionState.error != null) {
            Toast.makeText(context, "Не удалось удалить историю просмотра", Toast.LENGTH_SHORT).show()
            onProgressErrorDismiss()
        }
    }
    AnimatedContent(
        targetState = homeData,
        contentKey = { it::class },
        transitionSpec = { fadeIn() togetherWith fadeOut() using null  },
        label = "home"
    ) { state ->
        when (state) {
            is HomeViewState.Success -> {
                Scaffold(
                    topBar = { HomeTopBar(onSearchClick) },
                ) { innerPadding ->
                    HomeContent(
                        contentPadding = innerPadding,
                        homeData = state.homeData,
                        onItemClick = onItemClick,
                        progressData = progressData,
                        onPlayClick = onPlayClick,
                        progressActionState = progressActionState,
                        onRemoveProgress = onRemoveProgress,
                        onClearAllProgress = onClearAllProgress,
                    )
                }
            }

            is HomeViewState.Loading -> {
                Scaffold(
                    topBar = { HomeTopBar(onSearchClick) },
                ) { innerPadding ->

                    HomePlaceholder(
                        contentPadding = innerPadding,
                        showProgress = progressData is ProgressViewState.Loading ||
                            (progressData is ProgressViewState.Success && progressData.progress.items.isNotEmpty())
                    )
                }
            }

            is HomeViewState.Error -> {
                val (title, message) = when (state.error) {
                    AppError.NoConnection -> "Нет подключения" to "Проверьте интернет и попробуйте ещё раз"
                    AppError.NotFound -> "Страница не найдена" to null
                    AppError.Server -> "Сервер недоступен" to "Попробуйте немного позже"
                    AppError.Unknown -> "Не удалось загрузить домашний экран" to null
                }

                ErrorScreen(
                    title = title,
                    message = message,
                    onRetry = if (state.error == AppError.NotFound) null else onRetry,
                    modifier = Modifier.systemBarsPadding()
                )
            }
        }
    }
}

@Preview(group = "Главная", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenContentPreview() {
    YumePreview {
        HomeScreenContent(
            onItemClick = {},
            onSearchClick = { },
            onPlayClick = { },
            homeData = HomeViewState.Success(PreviewData.homeData),
            progressData = ProgressViewState.Success(PreviewData.progress),
            progressActionState = ProgressActionState(),
            onRemoveProgress = {},
            onClearAllProgress = {},
            onProgressErrorDismiss = {},
            onRetry = {}
        )
    }
}

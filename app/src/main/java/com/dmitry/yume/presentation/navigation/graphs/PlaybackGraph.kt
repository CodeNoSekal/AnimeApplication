package com.dmitry.yume.presentation.navigation.graphs

import com.dmitry.yume.presentation.screens.WatchAccessScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.presentation.navigation.PlaybackDestination
import com.dmitry.yume.presentation.navigation.Destinations
import com.dmitry.yume.presentation.navigation.Details
import com.dmitry.yume.presentation.screens.PageStatus
import com.dmitry.yume.presentation.screens.player.PlaybackCatalogState
import com.dmitry.yume.presentation.screens.player.PlaybackViewModel
import com.dmitry.yume.presentation.screens.player.screen.PlaybackScreen

fun NavGraphBuilder.playbackGraph(navController: NavController) {
    navigation(route = PlaybackDestination.routePattern(), startDestination = PlaybackDestination.SCREEN,
        arguments = listOf(navArgument(PlaybackDestination.ANIME_ID) { type = NavType.IntType })) {

        composable(
            route = PlaybackDestination.SCREEN
        ) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PlaybackDestination.routePattern())
            }

            val viewModel: PlaybackViewModel = hiltViewModel(parentEntry)
            val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
            val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
            val animeDetails by viewModel.animeDetails.collectAsStateWithLifecycle()

            when (val state = catalogState) {
                is PlaybackCatalogState.Loading -> PageStatus(
                    page = "Плеер", onBack = { navController.popBackStack() }
                )
                is PlaybackCatalogState.Success -> {
                    PlaybackScreen(
                        playbackCatalog = (catalogState as PlaybackCatalogState.Success).playbackCatalog,
                        playbackState = playbackState,
                        animeDetails = animeDetails,
                        onSaveProgress = viewModel::saveProgress,
                        onEpisodeSelected = viewModel::selectEpisode,
                        onVoiceoverSelected = viewModel::selectVoiceover,
                        onProviderSelected = viewModel::selectSource,
                        onPreviousEpisodeClick = viewModel::previousEpisode,
                        onNextEpisodeClick = viewModel::nextEpisode,
                        onRefreshStream = viewModel::resolveSelectedPlayback,
                        onBackClick = { navController.popBackStack() },
                        onRelatedTitleClick = { animeId ->
                            navController.navigate(Details.build(Destinations.HOME, animeId))
                        },
                    )
                }

                is PlaybackCatalogState.Restricted -> WatchAccessScreen(state.access) { navController.popBackStack() }
                is PlaybackCatalogState.Error -> {
                    val (title, message) = when (state.error) {
                        AppError.NoConnection -> "Нет подключения" to "Проверьте интернет и попробуйте ещё раз"
                        AppError.NotFound     -> (state.reason ?: "Нет доступных серий") to null
                        AppError.Server       -> "Сервер недоступен" to "Попробуйте немного позже"
                        AppError.Unknown      -> "Не удалось загрузить плеер" to null
                    }

                    PageStatus(
                        page = "Плеер", onBack = { navController.popBackStack() },
                        title = title,
                        message = message,
                        onRetry = if (state.error == AppError.NotFound) null else viewModel::load
                    )
                }
            }
        }
    }
}

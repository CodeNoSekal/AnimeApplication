package com.dmitry.yume.presentation.screens.player

import com.dmitry.yume.domain.models.WatchRestriction
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.PlaybackCatalog

sealed class PlaybackCatalogState {
    data class Restricted(val access: WatchRestriction) : PlaybackCatalogState()
    data object Loading: PlaybackCatalogState()
    data class Success(val playbackCatalog: PlaybackCatalog): PlaybackCatalogState()
    data class Error(val error: AppError, val reason: String? = null): PlaybackCatalogState()
}

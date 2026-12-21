package com.dmitry.yume.domain.repository

import com.dmitry.yume.domain.models.WatchRestriction
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.ResolvedPlayback
import com.dmitry.yume.domain.models.PlaybackCatalog
import com.dmitry.yume.domain.models.PlaybackSelection

interface PlaybackRepository {
    suspend fun getPlaybackCatalog(animeId: Int): PlaybackCatalogResult
    suspend fun resolvePlayback(
        selection: PlaybackSelection
    ): ResolvedPlaybackResult
}
sealed interface PlaybackCatalogResult {
    data class Restricted(val access: WatchRestriction) : PlaybackCatalogResult
    data class Success(
        val playbackCatalog: PlaybackCatalog
    ) : PlaybackCatalogResult
    data class Error(
        val error: AppError
    ) : PlaybackCatalogResult
}

sealed interface ResolvedPlaybackResult {
    data class Restricted(val access: WatchRestriction) : ResolvedPlaybackResult
    data class Success(
        val resolvedPlayback: ResolvedPlayback
    ) : ResolvedPlaybackResult
    data class Error(
        val message: String?
    ) : ResolvedPlaybackResult
}

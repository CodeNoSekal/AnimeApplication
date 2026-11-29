package com.dmitry.yume.data.repository

import android.util.Log
import com.dmitry.yume.data.api.PlaybackApi
import com.dmitry.yume.data.request.ResolvePlaybackRequest
import com.dmitry.yume.data.response.toDomain
import com.dmitry.yume.data.toAppError
import com.dmitry.yume.domain.models.PlaybackSelection
import com.dmitry.yume.domain.repository.PlaybackRepository
import com.dmitry.yume.domain.repository.PlaybackCatalogResult
import com.dmitry.yume.domain.repository.ResolvedPlaybackResult
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class PlaybackRepositoryImpl @Inject constructor(
    private val api: PlaybackApi
) : PlaybackRepository {
    override suspend fun getPlaybackCatalog(animeId: Int): PlaybackCatalogResult {
        try {
            val response = api.getPlaybackCatalog(animeId)
            return PlaybackCatalogResult.Success(response.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception){
            return PlaybackCatalogResult.Error(e.toAppError())
        }
    }

    override suspend fun resolvePlayback(
        selection: PlaybackSelection
    ): ResolvedPlaybackResult {
        try {
            val request = ResolvePlaybackRequest(
                animeId = selection.animeId,
                episodeNumber = selection.episodeNumber,
                sourceProvider = selection.sourceProvider.toRaw(),
                voiceoverId = selection.voiceoverId
            )

            val response = api.resolvePlayback(request)
            return ResolvedPlaybackResult.Success(response.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception){
            Log.e("PlaybackRepository", "resolvePlayback failed", e)
            return ResolvedPlaybackResult.Error(e.message ?: "Не удалось загрузить плеер")
        }
    }
}

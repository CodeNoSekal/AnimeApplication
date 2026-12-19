package com.dmitry.yume.data.repository

import com.dmitry.yume.domain.models.WatchStatus
import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.dmitry.yume.data.api.MeApi
import com.dmitry.yume.data.request.FavoriteRequest
import com.dmitry.yume.data.request.ProgressRequest
import com.dmitry.yume.data.request.StatusRequest
import com.dmitry.yume.data.request.ScoreRequest
import com.dmitry.yume.data.response.toDomain
import com.dmitry.yume.data.toAppError
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.domain.models.UserStats
import com.dmitry.yume.domain.models.Progress
import com.dmitry.yume.domain.models.Status
import com.dmitry.yume.domain.repository.CurrentProgressResult
import com.dmitry.yume.domain.repository.MeRepository
import com.dmitry.yume.domain.repository.OperationResult
import com.dmitry.yume.domain.repository.ProgressResult
import com.dmitry.yume.domain.repository.UserStatsResult
import com.dmitry.yume.domain.repository.StatusResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import com.dmitry.yume.data.authorization.AuthSessionManager
import com.dmitry.yume.domain.models.SessionState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import retrofit2.HttpException
import java.util.concurrent.CopyOnWriteArraySet
import javax.inject.Inject

class MeRepositoryImpl internal constructor(
    private val meApi: MeApi,
    private val sessions: StateFlow<SessionState>,
) : MeRepository {
    @Inject constructor(api: MeApi, manager: AuthSessionManager) : this(api, manager.sessionState)

    private data class LibraryCache(
        val generation: Long? = null,
        val items: Map<Int, Status> = emptyMap()
    )

    private val cache = MutableStateFlow(LibraryCache())
    private val SessionState.generationId get() = (this as? SessionState.Authenticated)?.generation

    override val libraryUpdates = combine(sessions, cache) { session, data ->
        if (data.generation != null && data.generation == session.generationId) data.items
        else emptyMap()
    }

    private fun publish(generation: Long?, status: Status) {
        cache.update { current ->
            // A request can finish after logout or a switch to another account.
            if (generation == null || generation != sessions.value.generationId) return@update current
            val items = if (current.generation == generation) current.items else emptyMap()
            LibraryCache(generation, items + (status.animeId to status))
        }
    }

    private val librarySources = CopyOnWriteArraySet<AnimePagingSource>()

    override suspend fun getStats(): UserStatsResult {
        return try {
            UserStatsResult.Success(meApi.getStats().toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception){
            UserStatsResult.Error(e.toAppError())
        }
    }

    override suspend fun putProgress(progress: Progress): OperationResult =
        try {
            meApi.putProgress(ProgressRequest.from(progress))
            OperationResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            OperationResult.Error(e.safeMessage("Не удалось сохранить прогресс"))
        }

    override suspend fun getProgress(): ProgressResult {
        try {
            val result = meApi.getProgress()

            return ProgressResult.Success(result.toDomain())

        } catch (e: HttpException) {
            return ProgressResult.Error(e.safeMessage("Не удалось загрузить прогресс"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return ProgressResult.Error(e.safeMessage("Не удалось загрузить прогресс"))
        }
    }

    override suspend fun getProgressById(id: Int): CurrentProgressResult {
        try {
            val result = meApi.getProgressById(id)

            return CurrentProgressResult.Success(result.toDomain())

        } catch (e: HttpException) {
            return CurrentProgressResult.Error(e.safeMessage("Не удалось загрузить прогресс"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return CurrentProgressResult.Error(e.safeMessage("Не удалось загрузить прогресс"))
        }
    }

    override suspend fun clearProgress(id: Int): OperationResult =
        try {
            meApi.deleteFromContinue(id)
            OperationResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            OperationResult.Error(e.safeMessage("Не удалось удалить тайтл из продолжения просмотра"))
        }

    override suspend fun clearAllProgress(): OperationResult =
        try {
            meApi.getProgress().items.forEach { item ->
                meApi.deleteFromContinue(item.id)
            }
            OperationResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            OperationResult.Error(e.safeMessage("Не удалось очистить продолжение просмотра"))
        }

    override suspend fun getStatus(id: Int): StatusResult {
        val generation = sessions.value.generationId
        try {
            val result = meApi.getStatus(id)

            val updated = result.toDomain()

            publish(generation, updated)

            return StatusResult.Success(updated)

        } catch (e: HttpException) {
            return StatusResult.Error(e.safeMessage("Не удалось загрузить статус"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return StatusResult.Error(e.safeMessage("Не удалось загрузить статус"))
        }
    }

    override suspend fun putStatus(id: Int, status: WatchStatus?): StatusResult {
        val generation = sessions.value.generationId
        try {
            val result = meApi.putStatus(id, StatusRequest(status?.raw))

            val updated = result.toDomain()

            publish(generation, updated)
            invalidateLibrarySources()

            return StatusResult.Success(updated)

        } catch (e: HttpException) {
            return StatusResult.Error(e.safeMessage("Не удалось изменить статус"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return StatusResult.Error(e.safeMessage("Не удалось изменить статус"))
        }
    }

    override suspend fun putFavorite(id: Int, favorite: Boolean): StatusResult {
        val generation = sessions.value.generationId
        try {
            val result = meApi.putFavorite(id, FavoriteRequest(favorite))

            val updated = result.toDomain()

            publish(generation, updated)
            invalidateLibrarySources()

            return StatusResult.Success(updated)

        } catch (e: HttpException) {
            return StatusResult.Error(e.safeMessage("Не удалось изменить избранное"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return StatusResult.Error(e.safeMessage("Не удалось изменить избранное"))
        }
    }

    override suspend fun putScore(id: Int, score: Int?): StatusResult {
        val generation = sessions.value.generationId
        return try {
            val updated = meApi.putScore(id, ScoreRequest(score)).toDomain()
            publish(generation, updated)
            invalidateLibrarySources()
            StatusResult.Success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            StatusResult.Error(e.safeMessage("Не удалось сохранить оценку"))
        }
    }

    override fun getAnimeListByStatus(
        status: WatchStatus,
        q: String?
    ): Flow<PagingData<Anime>> {
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                track(AnimePagingSource(loadPage = { page ->
                    meApi.getAnimeListByStatus(
                        page = page,
                        status = status.raw,
                        q = q
                    )
                }))
            }
        ).flow
    }

    override fun getAnimeListByFavorite(q: String?): Flow<PagingData<Anime>> {
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                track(AnimePagingSource(loadPage = { page ->
                    meApi.getAnimeListByFavorite(
                        page = page,
                        q = q
                    )
                }))
            }
        ).flow
    }

    private fun track(source: AnimePagingSource): AnimePagingSource {
        librarySources += source
        source.registerInvalidatedCallback { librarySources -= source }
        return source
    }

    private fun invalidateLibrarySources() {
        librarySources.forEach { it.invalidate() }
    }

    private fun Exception.safeMessage(fallback: String): String {
        Log.e("MeRepository", fallback, this)
        return when (this) {
            is HttpException -> "$fallback (HTTP ${code()})"
            else -> message?.takeIf { it.isNotBlank() } ?: fallback
        }
    }
}

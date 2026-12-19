package com.dmitry.yume.domain.repository

import com.dmitry.yume.domain.models.WatchStatus
import androidx.paging.PagingData
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.Progress
import com.dmitry.yume.domain.models.ProgressData
import com.dmitry.yume.domain.models.ProgressItemData
import com.dmitry.yume.domain.models.Status
import com.dmitry.yume.domain.models.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MeRepository {
    val libraryUpdates: Flow<Map<Int, Status>>
    suspend fun getStats(): UserStatsResult
    suspend fun putProgress(progress: Progress): OperationResult
    suspend fun getProgress(): ProgressResult
    suspend fun getProgressById(id: Int): CurrentProgressResult
    suspend fun clearProgress(id: Int): OperationResult
    suspend fun clearAllProgress(): OperationResult
    suspend fun getStatus(id: Int): StatusResult
    suspend fun putStatus(id: Int, status: WatchStatus?): StatusResult
    suspend fun putFavorite(id: Int, favorite: Boolean): StatusResult
    suspend fun putScore(id: Int, score: Int?): StatusResult

    fun getAnimeListByStatus(status: WatchStatus, q: String?): Flow<PagingData<Anime>>
    fun getAnimeListByFavorite(q: String?): Flow<PagingData<Anime>>
}

sealed interface ProgressResult {
    data class Success(
        val progress: ProgressData
    ) : ProgressResult
    data class Error(
        val message: String?
    ) : ProgressResult
}

sealed interface CurrentProgressResult {
    data class Success(
        val progress: ProgressItemData
    ) : CurrentProgressResult
    data class Error(
        val message: String?
    ) : CurrentProgressResult
}

sealed interface StatusResult {
    data class Success(
        val status: Status
    ) : StatusResult
    data class Error(
        val message: String?
    ) : StatusResult
}


sealed interface UserStatsResult {
    data class Success(val userStats: UserStats) : UserStatsResult
    data class Error(val error: AppError) : UserStatsResult
}

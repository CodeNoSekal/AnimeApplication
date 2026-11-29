package com.dmitry.yume.domain.usecase

import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.User
import com.dmitry.yume.domain.models.UserStats
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.MeRepository
import com.dmitry.yume.domain.repository.SessionRefreshResult
import com.dmitry.yume.domain.repository.UserStatsResult
import javax.inject.Inject

class LoadProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val meRepository: MeRepository,
) {
    suspend operator fun invoke(): LoadProfileResult {
        return when (val result = authRepository.refreshCurrentUser()) {
            SessionRefreshResult.SessionChanged ->
                LoadProfileResult.SessionChanged

            is SessionRefreshResult.Success -> {
                val user = result.user

                if (user.emailVerified){
                    when (val statsResult = meRepository.getStats()) {
                        is UserStatsResult.Success ->
                            LoadProfileResult.Ready(
                                user = user,
                                userStats = statsResult.userStats
                            )

                        is UserStatsResult.Error ->
                            LoadProfileResult.Error(statsResult.error)
                    }
                } else {
                    LoadProfileResult.Unverified(user)
                }
            }

            is SessionRefreshResult.Error ->
                LoadProfileResult.Error(result.error)
        }
    }
}

sealed interface LoadProfileResult {
    data class Ready(
        val user: User,
        val userStats: UserStats,
    ): LoadProfileResult

    data class Unverified(
        val user: User
    ): LoadProfileResult

    data object SessionChanged : LoadProfileResult

    data class Error(
        val error: AppError
    ) : LoadProfileResult
}
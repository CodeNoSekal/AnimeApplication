package com.dmitry.yume.presentation.screens.profile

import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.User
import com.dmitry.yume.domain.models.UserStats

sealed interface ProfileViewState {
    data object Loading : ProfileViewState
    data object Guest : ProfileViewState

    data class Unverified(
        val user: User,
        val isRefreshing: Boolean = false,
        val refreshError: AppError? = null
    ) : ProfileViewState

    data class Content(
        val user: User,
        val userStats: UserStats,
        val isRefreshing: Boolean = false,
        val refreshError: AppError? = null
    ) : ProfileViewState

    data class Error(val error: AppError) : ProfileViewState
}

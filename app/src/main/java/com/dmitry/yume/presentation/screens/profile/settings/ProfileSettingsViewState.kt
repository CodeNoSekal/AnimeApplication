package com.dmitry.yume.presentation.screens.profile.settings

import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.User
import com.dmitry.yume.domain.models.UserStats


sealed interface ProfileSettingsViewState {
    data object Loading : ProfileSettingsViewState
    data object Guest : ProfileSettingsViewState

    data class Success(
        val user: User,
    ) : ProfileSettingsViewState

    data class Error(val error: AppError) : ProfileSettingsViewState
}

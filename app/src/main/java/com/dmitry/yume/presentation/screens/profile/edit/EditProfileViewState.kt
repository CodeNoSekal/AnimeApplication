package com.dmitry.yume.presentation.screens.profile.edit

import com.dmitry.yume.domain.models.User

sealed interface UsernameStatus {
    data object Unchanged : UsernameStatus
    data object Checking : UsernameStatus
    data object Available : UsernameStatus
    data object Taken : UsernameStatus

    data class Invalid(val message: String) : UsernameStatus
    data class Failed(val message: String) : UsernameStatus
}

sealed interface SaveStatus {
    data object Idle : SaveStatus
    data object Saving : SaveStatus
    data object Saved : SaveStatus
    data class Failed(val message: String) : SaveStatus
}


sealed interface EditProfileViewState {
    data class Editing(
        val form: EditProfileForm,
    ) : EditProfileViewState

    data object Closed: EditProfileViewState
}

data class EditProfileForm(
    val user: User,

    val displayName: String,
    val username: String,

    val usernameCheck: UsernameStatus = UsernameStatus.Unchanged,
    val saveStatus: SaveStatus = SaveStatus.Idle,
)

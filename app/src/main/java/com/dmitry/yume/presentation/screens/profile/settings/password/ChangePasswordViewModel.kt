package com.dmitry.yume.presentation.screens.profile.settings.password

import androidx.lifecycle.ViewModel
import com.dmitry.yume.domain.validation.AuthValidation
import com.dmitry.yume.domain.validation.FieldResult
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.OperationResult
import com.dmitry.yume.presentation.screens.profile.edit.SaveStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        authRepository.sessionState.value.let { session ->
            when (session) {
                is SessionState.Authenticated -> {
                    ChangePasswordViewState.Editing()
                }

                else -> ChangePasswordViewState.Closed
            }
        }
    )

    val state = _state.asStateFlow()

    fun oldPasswordChange(value: String) {
        val current = _state.value as? ChangePasswordViewState.Editing ?: return

        if (current.passwordStatus == SaveStatus.Idle ||
            current.passwordStatus is SaveStatus.Failed
            ) {
            _state.update {
                current.copy(
                    passwordStatus = SaveStatus.Idle,
                    oldPassword = value
                )
            }
        }
    }

    fun newPasswordChange(value: String) {
        val current = _state.value as? ChangePasswordViewState.Editing ?: return

        if (current.passwordStatus == SaveStatus.Idle ||
            current.passwordStatus is SaveStatus.Failed
        ) {
            _state.update {
                current.copy(
                    passwordStatus = SaveStatus.Idle,
                    newPassword = value
                )
            }
        }
    }

    fun newPasswordCopyChange(value: String) {
        val current = _state.value as? ChangePasswordViewState.Editing ?: return

        if (current.passwordStatus == SaveStatus.Idle ||
            current.passwordStatus is SaveStatus.Failed
        ) {
            _state.update {
                current.copy(
                    passwordStatus = SaveStatus.Idle,
                    newPasswordCopy = value
                )
            }
        }
    }

    var saveJob: Job? = null

    fun savePassword(){
        val current = _state.value as? ChangePasswordViewState.Editing ?: return

        if (current.newPassword != current.newPasswordCopy) {
            _state.update { current.copy(
                passwordStatus = SaveStatus.Failed("Пароли не совпадают")
            ) }
            return
        }

        if (saveJob?.isActive == true) return
        val invalid = AuthValidation.password(current.newPassword) as? FieldResult.Invalid
        if (invalid != null || current.oldPassword.isBlank()) {
            _state.value = current.copy(passwordStatus = SaveStatus.Failed(invalid?.message ?: "Введите текущий пароль"))
            return
        }
        saveJob = viewModelScope.launch {
            _state.update { current.copy(
                passwordStatus = SaveStatus.Saving
            ) }

            when(val result = authRepository.changePassword(
                current.oldPassword,
                current.newPassword)
            ) {
                is OperationResult.Error -> {
                    _state.update { current.copy(
                        passwordStatus = SaveStatus.Failed(result.message)
                    ) }
                }
                OperationResult.Success -> {
                    _state.update { current.copy(
                        passwordStatus = SaveStatus.Saved
                    ) }
                }
            }
        }
    }
}

sealed interface ChangePasswordViewState{
    data object Closed : ChangePasswordViewState

    data class Editing(
        val oldPassword: String = "",
        val newPassword: String = "",
        val newPasswordCopy: String = "",
        val passwordStatus: SaveStatus = SaveStatus.Idle
    ) : ChangePasswordViewState
}
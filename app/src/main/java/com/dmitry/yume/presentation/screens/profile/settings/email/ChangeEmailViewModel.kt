package com.dmitry.yume.presentation.screens.profile.settings.email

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
class ChangeEmailViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        authRepository.sessionState.value.let { session ->
            when(session){
                is SessionState.Authenticated -> {
                    ChangeEmailViewState.Editing()
                }

                else -> ChangeEmailViewState.Closed
            }
        }
    )

    val state = _state.asStateFlow()

    fun passwordChange(value: String) {
        val current = _state.value as? ChangeEmailViewState.Editing ?: return

        if (current.saveStatus == SaveStatus.Idle ||
            current.saveStatus is SaveStatus.Failed
            ) {
            _state.update {
                current.copy(
                    saveStatus = SaveStatus.Idle,
                    password = value
                )
            }
        }
    }

    fun newEmailChange(value: String) {
        val current = _state.value as? ChangeEmailViewState.Editing ?: return

        if (current.saveStatus == SaveStatus.Idle ||
            current.saveStatus is SaveStatus.Failed
            ) {
            _state.update {
                current.copy(
                    saveStatus = SaveStatus.Idle,
                    newEmail = value
                )
            }
        }
    }

    var saveJob: Job? = null

    fun saveEmail(){
        val current = _state.value as? ChangeEmailViewState.Editing ?: return

        if (saveJob?.isActive == true) return
        val invalid = AuthValidation.email(current.newEmail.trim()) as? FieldResult.Invalid
        if (invalid != null || current.password.isBlank()) {
            _state.value = current.copy(saveStatus = SaveStatus.Failed(invalid?.message ?: "Введите пароль"))
            return
        }
        saveJob = viewModelScope.launch {
            _state.update { current.copy(
                saveStatus = SaveStatus.Saving
            ) }

            when(val result = authRepository.changeEmail(
                current.newEmail.trim(),
                current.password)
            ) {
                is OperationResult.Error -> {
                    _state.update { current.copy(
                        saveStatus = SaveStatus.Failed(result.message)
                    ) }
                }
                OperationResult.Success -> {
                    _state.update { current.copy(
                        saveStatus = SaveStatus.Saved
                    ) }
                }
            }
        }
    }
}

sealed interface ChangeEmailViewState{
    data object Closed : ChangeEmailViewState

    data class Editing(
        val password: String = "",
        val newEmail: String = "",
        val saveStatus: SaveStatus = SaveStatus.Idle,
    )
}
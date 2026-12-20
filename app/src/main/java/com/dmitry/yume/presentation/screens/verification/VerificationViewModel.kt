package com.dmitry.yume.presentation.screens.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.repository.AuthResult
import com.dmitry.yume.domain.repository.OperationResult
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.validation.AuthValidation
import com.dmitry.yume.domain.validation.FieldResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.dmitry.yume.domain.models.SessionState
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(
    private val repository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(VerificationViewState(
        email = (repository.sessionState.value as? SessionState.Authenticated)?.user?.email.orEmpty()
    ))
    val state: StateFlow<VerificationViewState> = _state.asStateFlow()

    private val _events = Channel<VerificationEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    init { requestCode() }


    fun onCodeChange(v: String) = _state.update {
        it.copy(
            code = v.filter { digit -> digit in '0'..'9' }.take(6),
            codeError = null,
            formError = null
        )
    }

    fun requestCode() {
        if (_state.value.sending || _state.value.isLoading) return
        _state.update { it.copy(sending = true, formError = null, codeError = null) }
        viewModelScope.launch {
            when (val result = repository.sendCode()) {
                is OperationResult.Success -> {
                    val session = repository.sessionState.value as? SessionState.Authenticated
                    if (session?.user?.emailVerified == true) {
                        _state.update { it.copy(sending = false) }
                        _events.send(VerificationEvent.NavigateToHome)
                    } else {
                        _state.update { it.copy(sending = false, sent = true) }
                    }
                }
                is OperationResult.Error -> _state.update {
                    it.copy(sending = false, formError = result.message)
                }
            }
        }
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading || current.sending) return

        val codeRes = AuthValidation.code(current.code)
        if (codeRes is FieldResult.Invalid) {
            _state.update { it.copy(
                codeError = codeRes.message
            ) }
            return
        }

        _state.value = current.copy(isLoading = true, formError = null)

        viewModelScope.launch {
            when (val result = repository.verifyEmail(current.code)) {
                is AuthResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(VerificationEvent.NavigateToHome)
                }
                is AuthResult.Error -> _state.update {
                    it.copy(isLoading = false, formError = result.message)
                }

                AuthResult.EmailNotVerified -> _state.update {
                    it.copy(isLoading = false, formError = "Почта не подтверждена. Проверьте код или запросите новый.")
                }
            }
        }
    }
}

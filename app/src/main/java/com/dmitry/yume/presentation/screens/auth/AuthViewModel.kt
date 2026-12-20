package com.dmitry.yume.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.repository.AuthResult
import com.dmitry.yume.domain.usecase.LoginUseCase
import com.dmitry.yume.domain.repository.ProfileDataResult
import kotlinx.coroutines.Job
import com.dmitry.yume.domain.repository.AuthErrorReason
import com.dmitry.yume.domain.usecase.RegisterUseCase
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
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val login: LoginUseCase,
    private val register: RegisterUseCase,
    savedStateHandle: androidx.lifecycle.SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthViewState(
        mode = if (savedStateHandle.get<Boolean>("register") == true) AuthMode.Register else AuthMode.Login
    ))
    val state: StateFlow<AuthViewState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(v: String) = _state.update {
        it.copy(
            email = v,
            emailError = null,
            formError = null
        )
    }

    fun onPasswordChange(v: String) = _state.update {
        it.copy(
            password = v,
            passwordError = null,
            formError = null
        )
    }

    fun onDisplayNameChange(v: String) = _state.update {
        it.copy(
            displayName = v,
            displayNameError = null,
            formError = null
        )
    }

    fun togglePasswordVisibility() = _state.update {
        it.copy(
            showPassword = !it.showPassword
        )
    }

    private var documentsJob: Job? = null

    init { loadDocuments() }

    fun loadDocuments() {
        if (_state.value.mode != AuthMode.Register || _state.value.isLoading) return
        documentsJob?.cancel()
        _state.update { it.copy(documents = null, offerDocumentRefresh = false, documentsError = null, confirmations = emptySet(), formError = null) }
        documentsJob = viewModelScope.launch {
            when (val result = register.documents()) {
                is ProfileDataResult.Success -> _state.update { it.copy(documents = result.data) }
                is ProfileDataResult.Error -> _state.update { it.copy(documentsError = result.message) }
            }
        }
    }

    fun toggleConfirmation(item: Confirmation) = _state.update {
        if (it.documents == null || it.isLoading) it
        else it.copy(confirmations = if (item in it.confirmations) it.confirmations - item else it.confirmations + item)
    }

    fun toggleMode() {
        if (_state.value.isLoading) return
        documentsJob?.cancel()
        _state.value = AuthViewState(
            mode = if (_state.value.mode == AuthMode.Login) AuthMode.Register else AuthMode.Login
        )
        loadDocuments()
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return

        when (current.mode) {
            AuthMode.Login -> {
                val emailRes = AuthValidation.email(current.email)
                val passRes = AuthValidation.password(current.password)
                if (emailRes is FieldResult.Invalid || passRes is FieldResult.Invalid) {
                    _state.update { it.copy(
                        emailError = (emailRes as? FieldResult.Invalid)?.message,
                        passwordError = (passRes as? FieldResult.Invalid)?.message,
                    ) }
                    return
                }
            }

            AuthMode.Register -> {
                if (!current.submitEnabled) return
                val emailRes = AuthValidation.email(current.email)
                val passRes = AuthValidation.password(current.password)
                val userRes = AuthValidation.displayName(current.displayName)
                if (emailRes is FieldResult.Invalid || passRes is FieldResult.Invalid || userRes is FieldResult.Invalid) {
                    _state.update { it.copy(
                        emailError = (emailRes as? FieldResult.Invalid)?.message,
                        passwordError = (passRes as? FieldResult.Invalid)?.message,
                        displayNameError = (userRes as? FieldResult.Invalid)?.message
                    ) }
                    return
                }
            }
        }

        _state.value = current.copy(isLoading = true, formError = null)

        viewModelScope.launch {
            val result = when (current.mode) {
                AuthMode.Login -> login(current.email, current.password)
                AuthMode.Register -> register(
                    current.email, current.password, current.displayName,
                    checkNotNull(current.documents), Confirmation.Age in current.confirmations
                )
            }

            when (result) {
                is AuthResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(AuthEvent.NavigateToHome)
                }
                is AuthResult.EmailNotVerified -> {
                    _state.update { it.copy(isLoading = false) }
                    // RootScreen opens verification after the registration session takes over.
                }
                is AuthResult.Error -> _state.update {
                    it.copy(
                        isLoading = false,
                        formError = result.message,
                        offerDocumentRefresh = result.reason == AuthErrorReason.Validation,
                    )
                }
            }
        }
    }
}

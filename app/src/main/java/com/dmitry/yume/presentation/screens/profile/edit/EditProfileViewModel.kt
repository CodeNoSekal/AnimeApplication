package com.dmitry.yume.presentation.screens.profile.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.OperationResult
import com.dmitry.yume.domain.repository.ProfileDataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        authRepository.sessionState.value.let { session ->
            if (session is SessionState.Authenticated) {
                EditProfileViewState.Editing(
                    EditProfileForm(
                        user = session.user,
                        displayName = session.user.displayName,
                        username = session.user.username,
                    )
                )
            } else {
                EditProfileViewState.Closed
            }
        }
    )

    val state = _state.asStateFlow()

    private val account = (authRepository.sessionState.value as? SessionState.Authenticated)?.generation
    private var usernameJob: Job? = null

    init {
        viewModelScope.launch {
            authRepository.sessionState.collect { session ->
                if (session is SessionState.Authenticated && session.generation == account) {
                    _state.update { current ->
                        when (current) {
                            is EditProfileViewState.Editing ->
                                current.copy(
                                    form = current.form.copy(
                                        user = session.user
                                    )
                                )

                            EditProfileViewState.Closed ->
                                current
                        }
                    }
                } else {
                    _state.value = EditProfileViewState.Closed
                }
            }
        }
    }

    private val form get() = (_state.value as? EditProfileViewState.Editing)?.form
    private var suggestion: Job? = null

    private fun change(transform: (EditProfileForm) -> EditProfileForm) {
        _state.update { state ->
            if (state is EditProfileViewState.Editing) state.copy(form = transform(state.form)) else state
        }
    }

    fun onDisplayNameChange(value: String) {
        if (form?.saveStatus == SaveStatus.Saving) return
        suggestion?.cancel()
        change { it.copy(displayName = value.take(32), saveStatus = SaveStatus.Idle) }
    }

    fun onUsernameChange(value: String) {
        val current = form ?: return
        if (current.saveStatus == SaveStatus.Saving) return
        suggestion?.cancel()
        usernameJob?.cancel()
        val name = value.filter { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '_' }
        val check = when {
            name == current.user.username -> UsernameStatus.Unchanged
            name.length < 3 -> UsernameStatus.Invalid("Минимум 3 символа")
            else -> UsernameStatus.Checking
        }
        change { it.copy(username = name, usernameCheck = check, saveStatus = SaveStatus.Idle) }
        if (check != UsernameStatus.Checking) return
        usernameJob = viewModelScope.launch {
            kotlinx.coroutines.delay(300)
            val status = when (val result = authRepository.checkUsername(name)) {
                is ProfileDataResult.Success -> if (result.data) UsernameStatus.Available else UsernameStatus.Taken
                is ProfileDataResult.Error -> UsernameStatus.Failed(result.message)
            }
            change { if (it.username == name) it.copy(usernameCheck = status) else it }
        }
    }

    fun suggestUsername() {
        val current = form ?: return
        if (current.saveStatus == SaveStatus.Saving) return
        val name = current.displayName.trim()
        if (name.isEmpty()) return reportError("Введите отображаемое имя")
        suggestion?.cancel()
        suggestion = viewModelScope.launch {
            when (val result = authRepository.suggestUsername(name)) {
                is ProfileDataResult.Success -> onUsernameChange(result.data)
                is ProfileDataResult.Error -> reportError(result.message)
            }
        }
    }

    fun reportError(message: String) = change { it.copy(saveStatus = SaveStatus.Failed(message)) }

    fun save() {
        val current = form ?: return
        if (current.displayName.isBlank()) return reportError("Введите отображаемое имя")
        if (current.username.length < 3) return reportError("Минимум 3 символа в логине")
        if (current.usernameCheck == UsernameStatus.Checking || current.usernameCheck == UsernameStatus.Taken) return
        mutate(profile = true) { authRepository.updateProfile(current.username, current.displayName.trim()) }
    }

    fun uploadAvatar(bytes: ByteArray) {
        if (bytes.isEmpty() || bytes.size > 5 * 1024 * 1024) return reportError("Выберите фото до 5 МБ")
        mutate { authRepository.uploadAvatar(bytes, "image/jpeg") }
    }

    fun removeAvatar() = mutate { authRepository.removeAvatar() }

    private fun mutate(profile: Boolean = false, action: suspend () -> OperationResult) {
        val current = form ?: return
        if (current.saveStatus == SaveStatus.Saving) return
        suggestion?.cancel()
        change { it.copy(saveStatus = SaveStatus.Saving) }
        viewModelScope.launch {
            when (val result = action()) {
                OperationResult.Success -> {
                    val session = authRepository.sessionState.value as? SessionState.Authenticated ?: return@launch
                    change {
                        if (profile) EditProfileForm(session.user, session.user.displayName,
                            session.user.username, saveStatus = SaveStatus.Saved)
                        else it.copy(user = session.user, saveStatus = SaveStatus.Saved)
                    }
                }
                is OperationResult.Error -> reportError(result.message)
            }
        }
    }
}

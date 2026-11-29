package com.dmitry.yume.presentation.screens.profile.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.OperationResult
import com.dmitry.yume.domain.repository.ProfileDataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

    private var usernameJob: Job? = null

    init {
        viewModelScope.launch {
            authRepository.sessionState.collect { session ->
                if (session is SessionState.Authenticated){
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

    fun onDisplayNameChange(value: String) {
        val current =
            _state.value as? EditProfileViewState.Editing ?: return


        _state.value = current.copy(
            form = current.form.copy(
                displayName = value,
                saveStatus = SaveStatus.Idle
            )
        )
    }

    fun onUsernameChange(value: String) {
        val current =
            _state.value as? EditProfileViewState.Editing ?: return

        val normalized = value.filter { it in 'A'..'z' || it.isDigit() || it == '_' }

        _state.value = current.copy(
            form = current.form.copy(
                username = normalized,
                saveStatus = SaveStatus.Idle
            )
        )

        usernameJob?.cancel()
        if (normalized == current.form.user.username) {
            _state.value = current.copy(
                form = current.form.copy(
                    usernameCheck = UsernameStatus.Unchanged,
                )
            )
        } else if (normalized.length >= 3) {
            usernameJob = viewModelScope.launch {
                _state.value = current.copy(
                    form = current.form.copy(
                        usernameCheck = UsernameStatus.Checking,
                    )
                )

                when (val result = authRepository.checkUsername(normalized)) {
                    is ProfileDataResult.Success -> {
                        _state.value = current.copy(
                            form = current.form.copy(
                                usernameCheck = if (result.data) UsernameStatus.Available else UsernameStatus.Taken
                            )
                        )
                    }
                    is ProfileDataResult.Error -> {
                        _state.value = current.copy(
                            form = current.form.copy(
                                usernameCheck = UsernameStatus.Failed(result.message)
                            )
                        )
                    }
                }
            }
        }
    }

    fun suggestUsername() {
        val current =
            _state.value as? EditProfileViewState.Editing ?: return

        val name = current.form.displayName.trim()
        if (name.isBlank()) return
        viewModelScope.launch {
            when (val result = authRepository.suggestUsername(name)) {
                is ProfileDataResult.Success -> onUsernameChange(result.data)
                is ProfileDataResult.Error -> Unit
            }
        }
    }

    fun save() {
        val current =
            _state.value as? EditProfileViewState.Editing ?: return

        when {
            current.form.displayName.isBlank() -> {
                _state.value = current.copy(
                    form = current.form.copy(
                        saveStatus = SaveStatus.Failed("Введите отображаемое имя")
                    )
                )
                return
            }
            current.form.username.length < 3 -> {
                _state.value = current.copy(
                    form = current.form.copy(
                        saveStatus = SaveStatus.Failed("Имя пользователя должно содержать минимум 3 символа")
                    )
                )
                return
            }
            current.form.usernameCheck == UsernameStatus.Taken -> {
                _state.value = current.copy(
                    form = current.form.copy(
                        saveStatus = SaveStatus.Failed("Это имя пользователя уже занято")
                    )
                )
                return
            }
        }

        viewModelScope.launch {
            _state.value = current.copy(
                form = current.form.copy(
                    saveStatus = SaveStatus.Saving
                )
            )
            when (val result = authRepository.updateProfile(current.form.username, current.form.displayName)) {
                OperationResult.Success -> {
                    val session = authRepository.sessionState.value
                        as? SessionState.Authenticated
                        ?: return@launch

                    _state.update { latest ->
                        when (latest) {
                            is EditProfileViewState.Editing -> latest.copy(
                                form = latest.form.copy(
                                    user = session.user,
                                    saveStatus = SaveStatus.Saved
                                )
                            )

                            else -> latest
                        }
                    }
                }
                is OperationResult.Error -> {
                    _state.value = current.copy(
                        form = current.form.copy(
                            saveStatus = SaveStatus.Failed(result.message)
                        )
                    )
                }
            }
        }
    }

//    fun uploadAvatar(bytes: ByteArray, mimeType: String) {
//        if (mimeType !in setOf("image/jpeg", "image/png", "image/webp")) {
//            _state.update { it.copy(error = "Поддерживаются только JPG, PNG и WebP") }
//            return
//        }
//        if (bytes.size > 5 * 1024 * 1024) {
//            _state.update { it.copy(error = "Файл слишком большой. Максимум 5 МБ") }
//            return
//        }
//        viewModelScope.launch {
//            _state.update { it.copy(isAvatarSaving = true, error = null) }
//            when (val result = repository.uploadAvatar(bytes, mimeType)) {
//                OperationResult.Success -> _state.update { it.copy(isAvatarSaving = false) }
//                is OperationResult.Error -> _state.update {
//                    it.copy(isAvatarSaving = false, error = result.message)
//                }
//            }
//        }
//    }

//    fun removeAvatar() {
//        viewModelScope.launch {
//            _state.update { it.copy(isAvatarSaving = true, error = null) }
//            when (val result = repository.removeAvatar()) {
//                OperationResult.Success -> _state.update { it.copy(isAvatarSaving = false) }
//                is OperationResult.Error -> _state.update {
//                    it.copy(isAvatarSaving = false, error = result.message)
//                }
//            }
//        }
//    }

//    fun dismissError() {
//        _state.update { it.copy(error = null) }
//    }
//
//    fun reportError(message: String) {
//        _state.update { it.copy(error = message) }
//    }
}

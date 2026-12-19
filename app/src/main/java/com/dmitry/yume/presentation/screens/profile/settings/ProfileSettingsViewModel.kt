package com.dmitry.yume.presentation.screens.profile.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.OperationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileSettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<ProfileSettingsViewState>(ProfileSettingsViewState.Loading)
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.sessionState.collect { session ->
                when (session) {
                    SessionState.Loading -> {
                        _state.value = ProfileSettingsViewState.Loading
                    }

                    SessionState.Guest -> {
                        _state.value = ProfileSettingsViewState.Guest
                    }

                    is SessionState.Authenticated -> {
                        _state.value = ProfileSettingsViewState.Success(
                            user = session.user
                        )
                    }

                    SessionState.Unavailable -> {
                        _state.value = ProfileSettingsViewState.Error(AppError.NoConnection)
                    }
                }
            }
        }
    }

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private var logoutJob: kotlinx.coroutines.Job? = null

    fun logout() = signOut(all = false)
    fun logoutAll() = signOut(all = true)

    private fun signOut(all: Boolean) {
        if (logoutJob?.isActive == true) return
        logoutJob = viewModelScope.launch {
            _error.value = null
            val result = if (all) authRepository.logoutAll() else authRepository.logout()
            if (result is OperationResult.Error) _error.value = result.message
        }
    }
}

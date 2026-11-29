package com.dmitry.yume.presentation.screens.profile.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.MeRepository
import com.dmitry.yume.domain.repository.OperationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileSettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val meRepository: MeRepository,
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

    fun logout() {
        viewModelScope.launch {
            when (val result = authRepository.logout()) {
                OperationResult.Success -> Unit
                is OperationResult.Error -> {
                    // Показать result.message пользователю.
                }
            }
        }
    }

    fun logoutAll() {
        viewModelScope.launch {
            when (val result = authRepository.logoutAll()) {
                OperationResult.Success -> Unit
                is OperationResult.Error -> {
                    // Показать result.message пользователю.
                }
            }
        }
    }
}

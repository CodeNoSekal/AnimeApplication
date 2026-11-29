package com.dmitry.yume.presentation.screens.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.models.User
import com.dmitry.yume.domain.models.UserStats
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.usecase.LoadProfileResult
import com.dmitry.yume.domain.usecase.LoadProfileUseCase
import com.dmitry.yume.presentation.screens.profile.ProfileViewState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val loadProfile: LoadProfileUseCase,
) : ViewModel() {

    private data class AccountKey(
        val userId: Int,
        val generation: Long,
        val emailVerified: Boolean,
    )

    private data class ProfileData(
        val account: AccountKey? = null,
        val stats: UserStats? = null,
        val isLoading: Boolean = false,
        val error: AppError? = null,
    )

    private val refreshRequests = MutableStateFlow(0L)
    private val profileData = MutableStateFlow(ProfileData())

    private var logoutJob: Job? = null

    private fun SessionState.accountKey(): AccountKey? =
        (this as? SessionState.Authenticated)?.let {
            AccountKey(
                userId = it.user.id,
                generation = it.generation,
                emailVerified = it.user.emailVerified
            )
        }

    val state: StateFlow<ProfileViewState> =
        combine(
            authRepository.sessionState,
            profileData
        ) { session, stored ->
            when (session) {
                SessionState.Loading ->
                    ProfileViewState.Loading

                SessionState.Guest -> ProfileViewState.Guest

                SessionState.Unavailable ->
                    ProfileViewState.Error(AppError.NoConnection)

                is SessionState.Authenticated -> {
                    val key = session.accountKey()
                    val data = stored.takeIf { it.account == key }

                    when {
                        !session.user.emailVerified ->
                            ProfileViewState.Unverified(
                                user = session.user,
                                isRefreshing = data?.isLoading == true,
                                refreshError = data?.error
                            )

                        data?.stats != null ->
                            ProfileViewState.Content(
                                user = session.user,
                                userStats = data.stats,
                                isRefreshing = data.isLoading,
                                refreshError = data.error
                            )

                        data?.error != null ->
                            ProfileViewState.Error(data.error)

                        else ->
                            ProfileViewState.Loading
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ProfileViewState.Loading
        )

    init {
        viewModelScope.launch {
            combine(
                authRepository.sessionState
                    .map { it.accountKey() }
                    .distinctUntilChanged(),
                refreshRequests,
            ) {account, request ->
                account to request
            }.collectLatest { (account, _) ->
                if (account == null) {
                    profileData.value = ProfileData()
                    return@collectLatest
                }

                val previous = profileData.value
                    .takeIf { it.account == account }

                profileData.value = ProfileData(
                    account = account,
                    stats = previous?.stats,
                    isLoading = true
                )

                val result = loadProfile()

                if (authRepository.sessionState.value.accountKey() != account) {
                    return@collectLatest
                }

                profileData.value = when (result) {
                    is LoadProfileResult.Ready ->
                        ProfileData(
                            account = account,
                            stats = result.userStats
                        )

                    is LoadProfileResult.Unverified ->
                        ProfileData(account)

                    is LoadProfileResult.Error ->
                        ProfileData(
                            account = account,
                            stats = previous?.stats,
                            error = result.error
                        )

                    is LoadProfileResult.SessionChanged ->
                        ProfileData(account)
                }
            }

        }
    }

    fun refresh() {
        when (authRepository.sessionState.value) {
            is SessionState.Authenticated ->
                refreshRequests.update { it + 1 }

            SessionState.Unavailable ->
                retrySession()

            else -> Unit
        }
    }

    private fun retrySession() {
        if (sessionRetryJob?.isActive == true) return

        sessionRetryJob = viewModelScope.launch {
            authRepository.validateSession()
        }
    }

    private var sessionRetryJob: Job? = null

    fun dismissRefreshError() {
        profileData.update { it.copy(error = null) }
    }


    fun logout() {
        if (logoutJob?.isActive == true) return

        logoutJob = viewModelScope.launch {
            authRepository.logout()
        }
    }
}

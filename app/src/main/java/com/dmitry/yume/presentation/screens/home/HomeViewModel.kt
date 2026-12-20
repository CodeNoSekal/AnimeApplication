package com.dmitry.yume.presentation.screens.home

import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.repository.HomeResult
import com.dmitry.yume.domain.repository.MeRepository
import com.dmitry.yume.domain.repository.MetaRepository
import com.dmitry.yume.domain.repository.OperationResult
import com.dmitry.yume.domain.repository.ProgressResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
class HomeViewModel internal constructor(
    private val meRepository: MeRepository,
    private val metaRepository: MetaRepository,
    private val sessions: StateFlow<SessionState>,
) : ViewModel() {

    @Inject constructor(me: MeRepository, meta: MetaRepository, auth: AuthRepository) :
        this(me, meta, auth.sessionState)

    private fun generation() = (sessions.value as? SessionState.Authenticated)?.generation
    private var activeGeneration = generation()
    private var actionJob: Job? = null
    private val _progressState = MutableStateFlow<ProgressViewState>(
        if (activeGeneration == null) ProgressViewState.Hidden else ProgressViewState.Loading
    )
    val progressState: StateFlow<ProgressViewState> = _progressState.asStateFlow()
    private val _progressActionState = MutableStateFlow(ProgressActionState())
    val progressActionState = _progressActionState.asStateFlow()

    fun clearProgress(animeId: Int) {
        if (_progressActionState.value.isBusy) return

        val previousProgress =
            (_progressState.value as? ProgressViewState.Success)?.progress ?: return
        if (previousProgress.items.none { it.animeId == animeId }) return

        progressJob?.cancel()
        _progressActionState.value = ProgressActionState(removingAnimeId = animeId)
        actionJob = viewModelScope.launch {
            when (val result = meRepository.clearProgress(animeId)) {
                OperationResult.Success -> {
                    _progressActionState.value = ProgressActionState()
                    _progressState.value = ProgressViewState.Success(
                        previousProgress.copy(
                            items = previousProgress.items.filterNot { it.animeId == animeId }
                        )
                    )
                }
                is OperationResult.Error -> {
                    _progressActionState.value = ProgressActionState(error = result.message)
                }
            }
        }
    }

    fun clearAllProgress() {
        if (_progressActionState.value.isBusy) return

        val previousProgress =
            (_progressState.value as? ProgressViewState.Success)?.progress ?: return
        if (previousProgress.items.isEmpty()) return

        progressJob?.cancel()
        _progressActionState.value = ProgressActionState(isClearingAll = true)
        actionJob = viewModelScope.launch {
            when (val result = meRepository.clearAllProgress()) {
                OperationResult.Success -> {
                    _progressActionState.value = ProgressActionState()

                    _progressState.value = ProgressViewState.Success(
                        previousProgress.copy(items = emptyList())
                    )
                }
                is OperationResult.Error -> {
                    _progressActionState.value = ProgressActionState(error = result.message)
                }
            }
        }
    }

    fun dismissProgressActionError() {
        _progressActionState.value = _progressActionState.value.copy(error = null)
    }

    private val _homeState = MutableStateFlow<HomeViewState>(HomeViewState.Loading)
    val homeState: StateFlow<HomeViewState> = combine(
        _homeState, meRepository.libraryUpdates
    ) { loaded, updates ->
        if (loaded is HomeViewState.Success) {
            val updatedIndex = loaded.homeData.ranking.map { anime ->
                updates[anime.id]?.let { update ->
                    anime.copy(
                        watchStatus = update.watchStatus,
                        myScore = update.score,
                        favorite = update.favorite
                    )
                } ?: anime
            }

            val updatedHomeData = loaded.homeData.copy(ranking = updatedIndex)

            loaded.copy(homeData = updatedHomeData)
        } else loaded
    }.stateIn(viewModelScope, SharingStarted.Eagerly, HomeViewState.Loading)

    private var homeJob: Job? = null
    private var progressJob: Job? = null

    init {
        load()
        viewModelScope.launch {
            sessions.collect { session ->
                val next = (session as? SessionState.Authenticated)?.generation
                if (activeGeneration == next) return@collect
                activeGeneration = next
                progressJob?.cancel()
                actionJob?.cancel()
                homeJob?.cancel()
                _progressActionState.value = ProgressActionState()
                _progressState.value = if (next == null) ProgressViewState.Hidden else ProgressViewState.Loading
                _homeState.value = HomeViewState.Loading
                load()
            }
        }
    }

    fun load() {
        if (homeJob?.isActive != true) {
            homeJob = viewModelScope.launch {
                if (_homeState.value !is HomeViewState.Success) {
                    _homeState.value = HomeViewState.Loading
                }

                when (val result = metaRepository.getHome()) {
                    is HomeResult.Success -> {
                        _homeState.value = HomeViewState.Success(result.homeData)
                    }
                    is HomeResult.Error -> {
                        if (_homeState.value !is HomeViewState.Success) {
                            _homeState.value = HomeViewState.Error(result.error)
                        }
                    }
                }
            }
        }

        updateProgress()
    }

    fun updateProgress() {
        if (activeGeneration == null || activeGeneration != generation()) return
        if (!_progressActionState.value.isBusy && progressJob?.isActive != true) {
            progressJob = viewModelScope.launch {
                if (_progressState.value !is ProgressViewState.Success) {
                    _progressState.value = ProgressViewState.Loading
                }
                when (val result = meRepository.getProgress()) {
                    is ProgressResult.Success -> {
                        _progressState.value = ProgressViewState.Success(result.progress)
                    }
                    is ProgressResult.Error -> {
                        if (_progressState.value !is ProgressViewState.Success) {
                            _progressState.value = ProgressViewState.Error(result.message)
                        }
                    }
                }
            }
        }
    }
}

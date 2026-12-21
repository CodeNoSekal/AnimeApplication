package com.dmitry.yume.presentation.screens.detail

import com.dmitry.yume.domain.models.WatchStatus
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.repository.AnimeDetailResult
import com.dmitry.yume.domain.repository.AnimeRepository
import com.dmitry.yume.domain.repository.MeRepository
import com.dmitry.yume.domain.repository.StatusResult
import com.dmitry.yume.domain.usecase.PutScoreUseCase
import com.dmitry.yume.presentation.navigation.Details
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class DetailViewModel internal constructor(
    private val animeRepository: AnimeRepository,
    private val meRepository: MeRepository,
    private val putScore: PutScoreUseCase,
    savedStateHandle: SavedStateHandle,
    sessions: Flow<Long?>,
) : ViewModel() {
    @Inject constructor(
        animeRepository: AnimeRepository,
        meRepository: MeRepository,
        putScore: PutScoreUseCase,
        savedStateHandle: SavedStateHandle,
        auth: AuthRepository,
    ) : this(animeRepository, meRepository, putScore, savedStateHandle,
        auth.sessionState.map { (it as? SessionState.Authenticated)?.generation }
    )

    private val currentId: Int = checkNotNull(savedStateHandle.get<Int>(Details.ANIME_ID))
    private val updates = meRepository.libraryUpdates
    private val _state = MutableStateFlow<DetailViewState>(DetailViewState.Loading)
    val state = combine(_state, updates) { loaded, personalStates ->
        if (loaded is DetailViewState.Success) {
            val anime = loaded.animeDetailed
            val personal = personalStates[currentId]
            loaded.copy(animeDetailed = anime.copy(
                watchStatus = if (personal != null) personal.watchStatus else anime.watchStatus,
                favorite = personal?.favorite ?: anime.favorite,
                score = if (personal != null) personal.score else anime.score,
                relations = anime.relations.map { related ->
                    personalStates[related.id]?.let {
                        related.copy(watchStatus = it.watchStatus, favorite = it.favorite, myScore = it.score)
                    } ?: related
                }
            ))
        } else loaded
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailViewState.Loading)

    private val _statusState = MutableStateFlow<StatusViewState>(StatusViewState.Loading)
    val statusState = combine(_statusState, updates) { loaded, personalStates ->
        if (loaded == StatusViewState.Guest) loaded
        else personalStates[currentId]?.let { StatusViewState.Success(it) } ?: loaded
    }.stateIn(viewModelScope, SharingStarted.Eagerly, StatusViewState.Loading)

    private val _actionState = MutableStateFlow(DetailActionState())
    val actionState = _actionState.asStateFlow()
    private val _scoreEditor = MutableStateFlow(ScoreEditorState())
    val scoreEditor = _scoreEditor.asStateFlow()
    private val statusMutationMutex = Mutex()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            sessions.distinctUntilChanged().collect { generation ->
                _statusState.value = if (generation == null) StatusViewState.Guest else StatusViewState.Loading
                _scoreEditor.value = ScoreEditorState()
                load()
            }
        }
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (_state.value !is DetailViewState.Success) _state.value = DetailViewState.Loading
            when (val result = animeRepository.getAnimeById(currentId)) {
                is AnimeDetailResult.Success -> _state.value = DetailViewState.Success(result.anime)
                is AnimeDetailResult.Restricted -> {
                    _state.value = DetailViewState.Restricted(result.access)
                    return@launch
                }
                is AnimeDetailResult.Error ->
                    if (_state.value !is DetailViewState.Success) _state.value = DetailViewState.Error(result.error)
            }
            if (_statusState.value == StatusViewState.Guest) return@launch
            statusMutationMutex.withLock {
                when (val result = meRepository.getStatus(currentId)) {
                    is StatusResult.Success -> _statusState.value = StatusViewState.Success(result.status)
                    is StatusResult.Error ->
                        if (statusState.value !is StatusViewState.Success) _statusState.value = StatusViewState.Error(result.message)
                }
            }
        }
    }

    fun putFavorite() = mutate {
        val personal = statusState.value as? StatusViewState.Success
            ?: return@mutate StatusResult.Error("Не удалось загрузить личные данные")
        meRepository.putFavorite(currentId, !personal.status.favorite)
    }

    fun putStatus(status: WatchStatus?) = mutate { meRepository.putStatus(currentId, status) }

    fun openScoreEditor() {
        if (_actionState.value.isSaving) return
        val personal = statusState.value as? StatusViewState.Success ?: return
        _actionState.value = DetailActionState()
        _scoreEditor.value = ScoreEditorState(isOpen = true, initialScore = personal.status.score)
    }

    fun dismissScoreEditor() {
        if (!_actionState.value.isSaving) {
            _scoreEditor.value = ScoreEditorState()
            _actionState.value = DetailActionState()
        }
    }

    fun saveScore(score: Int?) {
        if (!_scoreEditor.value.isOpen) return
        mutate(closeScoreOnSuccess = true) { putScore(currentId, score) }
    }

    fun dismissActionError() {
        _actionState.value = _actionState.value.copy(error = null)
    }

    private fun mutate(closeScoreOnSuccess: Boolean = false, request: suspend () -> StatusResult) {
        if (_actionState.value.isSaving || _statusState.value == StatusViewState.Guest) return
        _actionState.value = DetailActionState(isSaving = true)
        viewModelScope.launch {
            try {
                statusMutationMutex.withLock {
                    when (val result = request()) {
                        is StatusResult.Success -> {
                            _statusState.value = StatusViewState.Success(result.status)
                            if (closeScoreOnSuccess) _scoreEditor.value = ScoreEditorState()
                            _actionState.value = DetailActionState()
                        }
                        is StatusResult.Error -> _actionState.value = DetailActionState(
                            error = result.message ?: "Не удалось сохранить изменения"
                        )
                    }
                }
            } finally {
                _actionState.value = _actionState.value.copy(isSaving = false)
            }
        }
    }
}

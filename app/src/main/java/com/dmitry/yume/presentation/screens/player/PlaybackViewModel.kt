package com.dmitry.yume.presentation.screens.player

import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.OperationResult
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import com.dmitry.yume.di.ApplicationScope
import com.dmitry.yume.domain.models.PlaybackCatalog
import com.dmitry.yume.domain.models.AnimeDetailed
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.PlaybackSelection
import com.dmitry.yume.domain.models.Provider
import com.dmitry.yume.domain.models.VideoQuality
import com.dmitry.yume.domain.repository.AnimeRepository
import com.dmitry.yume.domain.repository.CurrentProgressResult
import com.dmitry.yume.domain.repository.MeRepository
import com.dmitry.yume.domain.repository.PlaybackCatalogResult
import com.dmitry.yume.domain.repository.PlaybackRepository
import com.dmitry.yume.domain.repository.ResolvedPlaybackResult
import com.dmitry.yume.presentation.navigation.PlaybackDestination
import com.dmitry.yume.domain.repository.AnimeDetailResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
class PlaybackViewModel @Inject constructor(
    auth: AuthRepository,
    private val playbackRepository: PlaybackRepository,
    private val animeRepository: AnimeRepository,
    private val meRepository: MeRepository,
    @ApplicationScope applicationScope: CoroutineScope,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val currentAnimeId: Int = checkNotNull(savedStateHandle.get<Int>(PlaybackDestination.ANIME_ID))


    private val _catalogState = MutableStateFlow<PlaybackCatalogState>(PlaybackCatalogState.Loading)
    private val _playbackState = MutableStateFlow(PlaybackViewState())
    private val _animeDetails = MutableStateFlow<AnimeDetailed?>(null)
    private val sessions = auth.sessionState
    private val owner = (sessions.value as? SessionState.Authenticated)?.generation
    private fun hasOwner() = owner != null && (sessions.value as? SessionState.Authenticated)?.generation == owner
    private val progressSaveQueue = ProgressSaveQueue(applicationScope) { progress ->
        if (hasOwner()) meRepository.putProgress(progress) else OperationResult.Error("Сеанс завершён")
    }
    private var loadJob: Job? = null
    private var resolveJob: Job? = null

    val catalogState: StateFlow<PlaybackCatalogState> = _catalogState.asStateFlow()
    val playbackState: StateFlow<PlaybackViewState> = _playbackState.asStateFlow()
    val animeDetails: StateFlow<AnimeDetailed?> = _animeDetails.asStateFlow()


    init {
        load()
        loadAnimeDetails()
    }

    private fun loadAnimeDetails() {
        viewModelScope.launch {
            _animeDetails.value = when (val result = animeRepository.getAnimeById(currentAnimeId)) {
                is AnimeDetailResult.Success -> result.anime
                is AnimeDetailResult.Restricted -> {
                    loadJob?.cancel()
                    resolveJob?.cancel()
                    _catalogState.value = PlaybackCatalogState.Restricted(result.access)
                    null
                }
                is AnimeDetailResult.Error -> null
            }
        }
    }

    fun load(){
        loadJob?.cancel()
        resolveJob?.cancel()
        loadJob = viewModelScope.launch {
            _catalogState.value = PlaybackCatalogState.Loading
            _playbackState.value = _playbackState.value.copy(stage = PlaybackStage.Selecting)
            when(val playbackCatalogResult = playbackRepository.getPlaybackCatalog(currentAnimeId)){
                is PlaybackCatalogResult.Success -> {
                    val playbackPreference = if (!hasOwner()) null else when (val progressResult = meRepository.getProgressById(currentAnimeId)) {
                        is CurrentProgressResult.Success -> {
                            progressResult.progress.toPlaybackPreference()
                        }
                        is CurrentProgressResult.Error -> {
                            null
                        }
                    }

                    applyPlayback(
                        playbackCatalog = playbackCatalogResult.playbackCatalog,
                        playbackPreference = playbackPreference
                    )
                }
                is PlaybackCatalogResult.Restricted ->
                    _catalogState.value = PlaybackCatalogState.Restricted(playbackCatalogResult.access)
                is PlaybackCatalogResult.Error ->
                    _catalogState.value = PlaybackCatalogState.Error(playbackCatalogResult.error)
            }
        }
    }

    fun resolveSelectedPlayback(){
        val state = _playbackState.value
        val voiceoverId = state.selectedVoiceoverId ?: return

        val selection = PlaybackSelection(
            animeId = currentAnimeId,
            episodeNumber = state.selectedEpisodeNumber,
            sourceProvider = state.selectedSourceProvider,
            voiceoverId = voiceoverId
        )

        resolveJob?.cancel()
        resolveJob = viewModelScope.launch {
            _playbackState.update {
                it.copy(stage = PlaybackStage.ResolvingStream)
            }

            when(val result = playbackRepository.resolvePlayback(selection)){
                is ResolvedPlaybackResult.Success -> {
                    val playback = result.resolvedPlayback

                    val current = _playbackState.value
                    if (
                        current.selectedEpisodeNumber != selection.episodeNumber ||
                        current.selectedSourceProvider != selection.sourceProvider ||
                        current.selectedVoiceoverId != selection.voiceoverId
                    ){
                        return@launch
                    }

                    val stream = playback.streams
                        .firstOrNull { it.quality == current.selectedQuality}
                        ?: playback.streams.maxByOrNull {
                            qualityPriority(it.quality)
                        }

                    _playbackState.update {
                        if (stream == null) {
                            it.copy(
                                stage = PlaybackStage.Error(
                                    "Эпизод недоступен"
                                )
                            )
                        } else {
                            it.copy(
                                selectedQuality = stream.quality,
                                stage = PlaybackStage.Ready(
                                    resolvedPlayback = playback,
                                    selectedStream = stream
                                )
                            )
                        }
                    }
                }

                is ResolvedPlaybackResult.Restricted ->
                    _catalogState.value = PlaybackCatalogState.Restricted(result.access)
                is ResolvedPlaybackResult.Error -> {
                    _playbackState.update {
                        it.copy(
                            stage = PlaybackStage.Error(
                                result.message ?: "Эпизод недоступен"
                            )
                        )
                    }
                }
            }
        }
    }

    private fun qualityPriority(quality: VideoQuality): Int =
        when (quality) {
            VideoQuality.FHD -> 1080
            VideoQuality.HD -> 720
            VideoQuality.SD -> 480
            VideoQuality.NHD -> 360
            VideoQuality.Unknown -> 0
        }



    fun selectEpisode(targetEpisode: Int) {
        val catalog = (_catalogState.value as? PlaybackCatalogState.Success)?.playbackCatalog ?: return
        if (catalog.episodes.none { it.number == targetEpisode && it.isPlayable }) return
        if (_playbackState.value.selectedEpisodeNumber != targetEpisode) {
            applyPlaybackChange(
                _playbackState.value.toPlaybackPreference().copy(
                    episodeNumber = targetEpisode,
                    positionMs = 0L
                )
            )
        }
    }


    fun selectSource(targetProvider: Provider){
        if (_playbackState.value.selectedSourceProvider != targetProvider) {
            applyPlaybackChange(
                _playbackState.value.toPlaybackPreference().copy(
                    sourceProvider = targetProvider,
                    voiceoverId = null
                )
            )
        }
    }

    fun selectVoiceover(targetVoiceoverId: Int){
        if (_playbackState.value.selectedVoiceoverId != targetVoiceoverId){
            applyPlaybackChange(
                _playbackState.value.toPlaybackPreference().copy(
                    voiceoverId = targetVoiceoverId
                )
            )
        }
    }

    fun selectQuality(targetQuality: VideoQuality){
        _playbackState.update { state ->
            val ready = state.stage as? PlaybackStage.Ready
                ?: return@update state

            val stream = ready.resolvedPlayback.streams
                .firstOrNull { it.quality == targetQuality }
                ?: return@update state

            state.copy(
                selectedQuality = stream.quality,
                stage = ready.copy(selectedStream = stream)
            )
        }
    }

    private fun applyPlaybackChange(playbackPreference: PlaybackPreference) {
        val playbackCatalog =
            (_catalogState.value as? PlaybackCatalogState.Success)?.playbackCatalog ?: return

        applyPlayback(
            playbackCatalog = playbackCatalog,
            playbackPreference = playbackPreference
        )
    }

    private fun applyPlayback(
        playbackCatalog: PlaybackCatalog,
        playbackPreference: PlaybackPreference?
    ) {
        when (val playback = selectPlayback(playbackCatalog, playbackPreference)) {
            is PlaybackResolution.Success -> {
                _catalogState.value =
                    PlaybackCatalogState.Success(playbackCatalog)

                _playbackState.value =
                    playback.toPlaybackViewState().copy(
                        selectedQuality = playbackPreference?.quality ?: _playbackState.value.selectedQuality,
                        stage = PlaybackStage.ResolvingStream
                    )

                resolveSelectedPlayback()
            }
            is PlaybackResolution.Error -> {
                _catalogState.value = PlaybackCatalogState.Error(AppError.NotFound, playback.message)
            }
        }
    }

    fun nextEpisode() = moveEpisode(forward = true)

    fun previousEpisode() = moveEpisode(forward = false)

    private fun moveEpisode(forward: Boolean) {
        val playbackCatalog =
            (_catalogState.value as? PlaybackCatalogState.Success)?.playbackCatalog ?: return

        val navigation = playbackCatalog.navigationFor(_playbackState.value.selectedEpisodeNumber)
        val target = if (forward) navigation.nextEpisodeId else navigation.previousEpisodeId
        target?.let(::selectEpisode)
    }

    fun saveProgress(playbackContext: PlaybackContext, positionMs: Long, durationMs: Long) {

        if (durationMs == C.TIME_UNSET || durationMs <= 0) return

        val safePosition = positionMs.coerceIn(0, durationMs)

        _playbackState.update { state ->
            val isCurrentPlayback =
                state.selectedEpisodeNumber == playbackContext.episodeNumber &&
                        state.selectedSourceProvider == playbackContext.sourceProvider &&
                        state.selectedVoiceoverId == playbackContext.voiceoverId

            if (isCurrentPlayback) {
                state.copy(currentPositionMs = safePosition)
            } else {
                state
            }
        }

        if (!hasOwner()) return
        val progress = playbackContext.toProgress(
            positionMs = safePosition,
            durationMs = durationMs
        )

        progressSaveQueue.enqueue(progress)
    }

    override fun onCleared() {
        progressSaveQueue.close()
    }
}

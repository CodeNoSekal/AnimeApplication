package com.dmitry.yume.presentation.screens.catalog

import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.models.WatchStatus
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import com.dmitry.yume.domain.repository.AnimeRepository
import com.dmitry.yume.domain.repository.GenresResult
import com.dmitry.yume.domain.repository.MeRepository
import com.dmitry.yume.domain.repository.MetaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogViewModel internal constructor(
    private val animeRepository: AnimeRepository,
    private val metaRepository: MetaRepository,
    meRepository: MeRepository,
    val session: StateFlow<SessionState>,
) : ViewModel() {
    @Inject constructor(anime: AnimeRepository, meta: MetaRepository, me: MeRepository, auth: AuthRepository) :
        this(anime, meta, me, auth.sessionState)

    private val _genresState = MutableStateFlow<GenresViewState>(GenresViewState.Loading)
    private val _draftFilters = MutableStateFlow(FilterOptions())
    private val libraryUpdates = meRepository.libraryUpdates
    private var pagingJob: Job? = null
    private val _catalog = MutableStateFlow(createCatalog(CatalogOptions(), generation = 0))
    val catalog: StateFlow<CatalogSession> = _catalog.asStateFlow()

    val draftFilters: StateFlow<FilterOptions> = _draftFilters.asStateFlow()
    val genresState: StateFlow<GenresViewState> = _genresState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _genresState.value = GenresViewState.Loading

            when (val result = metaRepository.getGenres()) {
                is GenresResult.Success ->
                    _genresState.value = GenresViewState.Success(result.meta)
                is GenresResult.Error ->
                    _genresState.value = GenresViewState.Error(result.error)
            }
        }
    }

    private fun createCatalog(options: CatalogOptions, generation: Int): CatalogSession {
        // Keep pages across navigation, but release the old cache when the query changes.
        pagingJob?.cancel()
        val job = SupervisorJob(viewModelScope.coroutineContext[Job])
        pagingJob = job
        val scope = CoroutineScope(viewModelScope.coroutineContext + job)
        val anime = animeRepository.getAnime(options.toDomain())
            // combine can submit the same generation more than once for library updates.
            .cachedIn(scope)
            .combine(libraryUpdates) { pagingData, updates ->
                pagingData.map { anime ->
                    updates[anime.id]?.let { update ->
                        anime.copy(
                            watchStatus = update.watchStatus,
                            myScore = update.score,
                            favorite = update.favorite
                        )
                    } ?: anime
                }
            }
            // Expose the cached snapshot directly to collectAsLazyPagingItems on re-entry.
            .cachedIn(scope)
        return CatalogSession(generation, options, anime)
    }

    private fun setCatalogOptions(options: CatalogOptions) {
        val current = _catalog.value
        if (options != current.options) {
            _catalog.value = createCatalog(options, current.generation + 1)
        }
    }

    fun setSorting(value: SortingOptions){
        setCatalogOptions(_catalog.value.options.copy(sorting = value))
    }

    fun assignGenre(id: Int) = assignLabel(id, false)

    fun assignLabel(id: Int, tag: Boolean) {
        _draftFilters.update { filters ->
            val included = if (tag) filters.tags else filters.genres
            val excluded = if (tag) filters.excludeTags else filters.excludeGenres
            val nextIncluded = if (id in included || id in excluded) included - id else included + id
            val nextExcluded = if (id in included) excluded + id else excluded - id
            if (tag) filters.copy(tags = nextIncluded, excludeTags = nextExcluded)
            else filters.copy(genres = nextIncluded, excludeGenres = nextExcluded)
        }
    }

    fun setMatchMode(tag: Boolean, any: Boolean) {
        _draftFilters.update {
            if (tag) it.copy(anyTag = any) else it.copy(anyGenre = any)
        }
    }

    fun selectLabel(id: Int, tag: Boolean) {
        _draftFilters.value = if (tag) FilterOptions(tags = setOf(id)) else FilterOptions(genres = setOf(id))
        applyFilters()
    }

    fun assignType(kind: AnimeKind) {
        _draftFilters.update { options ->
            when(kind) {
                in options.kinds -> options.copy(
                    kinds = options.kinds - kind
                )
                else -> options.copy(
                    kinds = options.kinds + kind
                )
            }
        }
    }

    fun assignStatus(status: ReleaseStatus) {
        _draftFilters.update { options ->
            when(status) {
                in options.statuses -> options.copy(
                    statuses = options.statuses - status
                )
                else -> options.copy(
                    statuses = options.statuses + status
                )
            }
        }
    }

    fun assignCollection(collection: WatchStatus) {
        if (session.value !is SessionState.Authenticated) return
        _draftFilters.update { options ->
            when(collection) {
                in options.collections -> options.copy(
                    collections = options.collections - collection,
                    excludeCollections = options.excludeCollections + collection
                )
                in options.excludeCollections -> options.copy(
                    collections = options.collections - collection,
                    excludeCollections = options.excludeCollections - collection
                )
                else -> options.copy(
                    collections = options.collections + collection,
                    excludeCollections = options.excludeCollections - collection
                )
            }
        }
    }

    fun beginEditing() {
        _draftFilters.value = catalog.value.options.filters
    }

    fun setYears(from: Int?, to: Int?) {
        _draftFilters.update { it.copy(yearFrom = from, yearTo = to) }
    }

    fun setRating(min: Double?, max: Double?) {
        _draftFilters.update { it.copy(minRating = min, maxRating = max) }
    }

    suspend fun countMatches(filters: FilterOptions): Int? =
        animeRepository.getAnimeCount(catalog.value.options.copy(filters = filters).toDomain())

    fun applyFilters() {
        if (_draftFilters.value.yearError != null) return
        setCatalogOptions(_catalog.value.options.copy(filters = _draftFilters.value))
    }

    fun dropFilters() {
        _draftFilters.value = FilterOptions()
    }

    fun clearLabels(tag: Boolean) {
        _draftFilters.update {
            if (tag) it.copy(tags = emptySet(), excludeTags = emptySet(), anyTag = false)
            else it.copy(genres = emptySet(), excludeGenres = emptySet(), anyGenre = false)
        }
    }
}

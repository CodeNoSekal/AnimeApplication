package com.dmitry.yume.presentation.screens.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.MeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val repository: MeRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    val session = auth.sessionState

    fun retry() {
        viewModelScope.launch { auth.validateSession() }
    }

    fun createLists() = CollectionTab.entries.associateWith { tab ->
        when (tab) {
            CollectionTab.FAVORITES -> repository.getAnimeListByFavorite(null)
            else -> repository.getAnimeListByStatus(requireNotNull(tab.status), null)
        }

    }
}
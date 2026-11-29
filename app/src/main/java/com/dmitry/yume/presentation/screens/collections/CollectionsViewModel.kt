package com.dmitry.yume.presentation.screens.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.dmitry.yume.domain.repository.MeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val repository: MeRepository,
) : ViewModel() {

    val animeByTab = CollectionTab.entries.associateWith { tab ->
        val flow = when(tab) {
            CollectionTab.FAVORITES -> repository.getAnimeListByFavorite(null)
            else -> repository.getAnimeListByStatus(requireNotNull(tab.status), null)
        }

        flow.cachedIn(viewModelScope)
    }
}
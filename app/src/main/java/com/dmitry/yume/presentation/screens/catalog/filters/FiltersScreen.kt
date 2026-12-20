package com.dmitry.yume.presentation.screens.catalog.filters

import com.dmitry.yume.domain.models.SessionState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import com.dmitry.yume.presentation.screens.catalog.yearError
import kotlinx.coroutines.delay
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.presentation.screens.catalog.CatalogViewModel

@Composable
fun FiltersScreen(
    onBackClick: () -> Unit,
    onGenresClick: () -> Unit,
    onTagsClick: () -> Unit,
    catalogViewModel: CatalogViewModel = hiltViewModel(),
) {
    val session by catalogViewModel.session.collectAsStateWithLifecycle()
    val draftFilters by catalogViewModel.draftFilters.collectAsStateWithLifecycle()

    val count = key(draftFilters) {
        produceState<Int?>(initialValue = null) {
            if (draftFilters.yearError == null) {
                delay(400)
                value = catalogViewModel.countMatches(draftFilters)
            }
        }
    }

    FiltersContent(
        showCollections = session is SessionState.Authenticated,
        count = count.value,
        onYears = catalogViewModel::setYears,
        onRating = catalogViewModel::setRating,
        filters = draftFilters,
        onBackClick = onBackClick,
        onGenresClick = onGenresClick,
        onTagsClick = onTagsClick,
        onKindClick = catalogViewModel::assignType,
        onStatusClick = catalogViewModel::assignStatus,
        onCollectionClick = catalogViewModel::assignCollection,
        onDropClick = catalogViewModel::dropFilters,
        onApplyClick = {
            catalogViewModel.applyFilters()
            onBackClick()
        },
    )
}
package com.dmitry.yume.presentation.navigation.graphs

import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.presentation.screens.catalog.GenresViewState
import com.dmitry.yume.presentation.screens.ErrorScreen
import com.dmitry.yume.presentation.screens.catalog.filters.LabelLoading
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.dmitry.yume.presentation.navigation.Destinations
import com.dmitry.yume.presentation.navigation.Details
import com.dmitry.yume.presentation.navigation.Search
import com.dmitry.yume.presentation.navigation.screens.detailsComposable
import com.dmitry.yume.presentation.navigation.screens.filtersComposable
import com.dmitry.yume.presentation.navigation.screens.genresComposable
import com.dmitry.yume.presentation.navigation.screens.searchComposable
import com.dmitry.yume.presentation.screens.catalog.CatalogScreen
import com.dmitry.yume.presentation.screens.catalog.CatalogViewModel

fun NavGraphBuilder.catalogGraph(navController: NavController) {
    navigation(route = Destinations.CATALOG_GRAPH, startDestination = Destinations.CATALOG) {
        composable(Destinations.CATALOG) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Destinations.CATALOG_GRAPH)
            }

            val catalogViewModel: CatalogViewModel = hiltViewModel(parentEntry)

            val handle = backStackEntry.savedStateHandle
            val label by handle.getStateFlow<String?>(Destinations.LABEL_NAME, null).collectAsStateWithLifecycle()
            val name = label
            if (name != null) {
                val tag = handle.get<Boolean>(Destinations.LABEL_TAG) == true
                val state by catalogViewModel.genresState.collectAsStateWithLifecycle()
                val meta = (state as? GenresViewState.Success)?.meta
                val entry = (if (tag) meta?.tags else meta?.genres)
                    ?.firstOrNull { it.name.trim().equals(name, ignoreCase = true) }
                if (entry != null) {
                    LaunchedEffect(name, tag, entry.id) {
                        catalogViewModel.selectLabel(entry.id, tag)
                        handle.set<String?>(Destinations.LABEL_NAME, null)
                    }
                }
                if (state is GenresViewState.Loading || entry != null) LabelLoading()
                else ErrorScreen(title = "Не удалось применить фильтр «$name»", onRetry = catalogViewModel::load)
                return@composable
            }

            CatalogScreen(
                catalogViewModel = catalogViewModel,
                onItemClick = { id ->
                    navController.navigate(Details.build(Destinations.CATALOG, id))
                },
                onSearchClick = {
                    navController.navigate(Search.route(Destinations.CATALOG))
                },
                onFiltersClick = {
                    catalogViewModel.beginEditing()
                    navController.navigate(Destinations.FILTERS)
                }
            )
        }
        detailsComposable(Destinations.CATALOG, navController)
        searchComposable(Destinations.CATALOG, navController)
        filtersComposable(navController)
        genresComposable(navController)
    }
}
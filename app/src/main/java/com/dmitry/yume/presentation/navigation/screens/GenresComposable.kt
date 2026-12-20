package com.dmitry.yume.presentation.navigation.screens

import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.dmitry.yume.presentation.navigation.Destinations
import com.dmitry.yume.presentation.screens.catalog.CatalogViewModel
import com.dmitry.yume.presentation.screens.catalog.filters.GenresScreen

fun NavGraphBuilder.genresComposable(navController: NavController){
    for (route in listOf(Destinations.GENRES, Destinations.TAGS)) {
        composable(route) { entry ->
            val parent = remember(entry) { navController.getBackStackEntry(Destinations.CATALOG_GRAPH) }
            val model: CatalogViewModel = hiltViewModel(parent)
            GenresScreen(
                tag = route == Destinations.TAGS,
                catalogViewModel = model,
                onBackClick = { navController.popBackStack() },
                navigateToCatalog = { navController.popBackStack(Destinations.CATALOG, false) }
            )
        }
    }
}

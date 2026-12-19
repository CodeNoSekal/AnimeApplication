package com.dmitry.yume.presentation.navigation.graphs

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.dmitry.yume.presentation.navigation.Destinations
import com.dmitry.yume.presentation.screens.auth.AuthScreen

fun NavGraphBuilder.authGraph(navController: NavController) {
    navigation(route = Destinations.AUTH_GRAPH, startDestination = Destinations.AUTH) {
        for (route in listOf(Destinations.AUTH, Destinations.REGISTER)) {
            composable(
                route,
                arguments = listOf(androidx.navigation.navArgument("register") {
                    type = androidx.navigation.NavType.BoolType
                    defaultValue = route == Destinations.REGISTER
                })
            ) {
                AuthScreen(
                    onAuthorized = {
                        navController.popBackStack(Destinations.AUTH_GRAPH, inclusive = true)
                    },
                    onCreated = {
                        navController.navigate(Destinations.VERIFICATION_GRAPH) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
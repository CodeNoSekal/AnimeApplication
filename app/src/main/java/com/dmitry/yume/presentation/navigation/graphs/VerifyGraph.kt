package com.dmitry.yume.presentation.navigation.graphs

import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.dmitry.yume.R
import com.dmitry.yume.presentation.navigation.Destinations
import com.dmitry.yume.presentation.screens.verification.VerificationScreen

fun NavGraphBuilder.verifyGraph(navController: NavController, showMessage: (Int) -> Unit) {
    navigation(route = Destinations.VERIFICATION_GRAPH, startDestination = Destinations.VERIFICATION) {
        composable(Destinations.VERIFICATION) {
            VerificationScreen(
                onVerified = {
                    val previous = navController.previousBackStackEntry?.destination
                    val fromProfile = previous?.hierarchy
                        ?.any { it.route == Destinations.PROFILE_GRAPH } == true

                    if (fromProfile) {
                        if (previous.route == Destinations.CHANGE_EMAIL) {
                            showMessage(R.string.email_changed)
                        }

                        navController.popBackStack(
                            route = Destinations.PROFILE,
                            inclusive = false,
                        )
                    } else {
                        navController.navigate(Destinations.HOME_GRAPH) {
                            popUpTo(Destinations.AUTH_GRAPH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    }
}
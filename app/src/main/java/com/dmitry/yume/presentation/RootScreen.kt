package com.dmitry.yume.presentation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.presentation.navigation.Destinations
import com.dmitry.yume.presentation.navigation.TopLevelDestination
import com.dmitry.yume.presentation.navigation.graphs.authGraph
import com.dmitry.yume.presentation.navigation.graphs.catalogGraph
import com.dmitry.yume.presentation.navigation.graphs.collectionsGraph
import com.dmitry.yume.presentation.navigation.graphs.homeGraph
import com.dmitry.yume.presentation.navigation.graphs.playbackGraph
import com.dmitry.yume.presentation.navigation.graphs.profileGraph
import com.dmitry.yume.presentation.navigation.graphs.explorationGraph
import com.dmitry.yume.presentation.navigation.graphs.verifyGraph
import kotlinx.coroutines.launch

@Composable
fun RootScreen(
    sessionState: SessionState
) {
    val navController = rememberNavController()

    val session = sessionState as? SessionState.Authenticated
    var prompted by rememberSaveable(session?.generation) { mutableStateOf(false) }
    LaunchedEffect(session?.generation) {
        if (session?.fromRegistration == true && !session.user.emailVerified && !prompted) {
            if (navController.currentDestination?.route != Destinations.VERIFICATION) {
                val fromAuth = navController.currentDestination?.hierarchy?.any {
                    it.route == Destinations.AUTH_GRAPH
                } == true
                navController.navigate(Destinations.VERIFICATION_GRAPH) {
                    if (fromAuth) popUpTo(Destinations.AUTH_GRAPH) { inclusive = true }
                    launchSingleTop = true
                }
            }
            prompted = true
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val inTopLevelDestination = backStackEntry?.destination?.hierarchy?.any { dest ->
        TopLevelDestination.entries.any { it.graph == dest.route }
    } == true

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    val showMessage: (Int) -> Unit = {messageRes ->
        val message = resources.getString(messageRes)
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        bottomBar = {
            if(
                inTopLevelDestination &&
                currentRoute != Destinations.FILTERS &&
                currentRoute != Destinations.GENRES &&
                currentRoute != Destinations.TAGS &&
                currentRoute != Destinations.EDIT_PROFILE &&
                currentRoute != Destinations.PROFILE_SETTINGS &&
                currentRoute != Destinations.CHANGE_EMAIL &&
                currentRoute != Destinations.CHANGE_PASSWORD
            ){
                BottomBar(navController)
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            route = Destinations.ROOT,
            startDestination = Destinations.HOME_GRAPH,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            authGraph(navController)

            verifyGraph(navController, showMessage = showMessage)

            homeGraph(navController)

            catalogGraph(navController)

            collectionsGraph(navController)

            explorationGraph(navController)

            profileGraph(navController, showMessage = showMessage)

            playbackGraph(navController)
        }
    }
}

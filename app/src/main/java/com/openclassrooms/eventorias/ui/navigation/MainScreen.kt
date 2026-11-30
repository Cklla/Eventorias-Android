package com.openclassrooms.eventorias.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.openclassrooms.eventorias.ui.eventdetail.EventDetailRoute
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.openclassrooms.eventorias.ui.eventlist.EventListRoute
import com.openclassrooms.eventorias.ui.profile.ProfileScreen
import com.openclassrooms.eventorias.ui.createevent.CreateEventRoute
import com.openclassrooms.eventorias.ui.profile.ProfileRoute

/** Écran principal une fois connecté : barre du bas et navigation entre les écrans. */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Onglet correspondant à l'écran affiché, ou null si l'écran n'appartient à aucun onglet
    val selectedTab = BottomBarTab.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.destination::class) } == true
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            // Le détail est un écran plein format : pas de barre du bas
            if (selectedTab != null) {
                BottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        navController.navigate(tab.destination) {
                            // Revient à l'écran de départ en gardant l'état de l'onglet quitté
                            popUpTo<EventsDestination> { saveState = true }
                            // Évite d'empiler une deuxième copie si on touche l'onglet déjà affiché
                            launchSingleTop = true
                            // Restaure l'état sauvegardé de l'onglet visé (défilement, etc.)
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = EventsDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable<EventsDestination> {
                EventListRoute(
                    onEventClick = { eventId ->
                        navController.navigate(EventDetailDestination(eventId))
                    },
                    onAddEventClick = {
                        navController.navigate(CreateEventDestination)
                    }
                )
            }
            composable<ProfileDestination> {
                ProfileRoute()
            }
            composable<EventDetailDestination> {
                EventDetailRoute(onBackClick = { navController.popBackStack() })
            }
            composable<CreateEventDestination> {
                CreateEventRoute(
                    onBackClick = { navController.popBackStack() },
                    onCreated = { navController.popBackStack() }
                )
            }
        }
    }
}

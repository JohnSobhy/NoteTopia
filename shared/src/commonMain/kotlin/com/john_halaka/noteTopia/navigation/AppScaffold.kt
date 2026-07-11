package com.john_halaka.noteTopia.navigation

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import kotlinx.coroutines.launch

@Composable
fun AppScaffold() {
    val navController: NavHostController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val isCompact = windowSizeClass.minWidthDp < WIDTH_DP_MEDIUM_LOWER_BOUND

    val closeDrawer: () -> Unit = {
        scope.launch { drawerState.close() }
    }
    val openDrawer: () -> Unit = {
        scope.launch { drawerState.open() }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination

    val onNavigate: (DrawerDestination) -> Unit = { dest ->
        navigateToDrawerDestination(navController, dest)
        closeDrawer()
    }

    val drawerContent: @Composable () -> Unit = {
        AppDrawerContent(
            currentDestination = currentDestination,
            onNavigate = onNavigate,
        )
    }

    val navHost: @Composable () -> Unit = {
        AppNavHost(
            navController = navController,
            onMenuClick = openDrawer,
        )
    }

    if (isCompact) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = drawerContent,
            content = navHost,
        )
    } else {
        PermanentNavigationDrawer(
            drawerContent = drawerContent,
            content = navHost,
        )
    }
}

private fun navigateToDrawerDestination(
    navController: NavHostController,
    destination: DrawerDestination,
) {
    val route = when (destination) {
        DrawerDestination.Notes -> NoteListRoute
        DrawerDestination.TodoList -> TodoListRoute
        DrawerDestination.Favorites -> FavNotesRoute
        DrawerDestination.Deleted -> DeletedNotesRoute
        DrawerDestination.Locked -> LockedNotesRoute
    }
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

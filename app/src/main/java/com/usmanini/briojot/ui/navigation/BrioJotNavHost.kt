package com.usmanini.briojot.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.usmanini.briojot.AppContainer
import com.usmanini.briojot.ui.screens.archive.ArchiveScreen
import com.usmanini.briojot.ui.screens.archive.ArchiveViewModel
import com.usmanini.briojot.ui.screens.editor.EditorScreen
import com.usmanini.briojot.ui.screens.editor.EditorViewModel
import com.usmanini.briojot.ui.screens.home.HomeScreen
import com.usmanini.briojot.ui.screens.home.HomeViewModel
import com.usmanini.briojot.ui.screens.settings.SettingsScreen
import com.usmanini.briojot.ui.screens.settings.SettingsViewModel
import com.usmanini.briojot.ui.screens.trash.TrashScreen
import com.usmanini.briojot.ui.screens.trash.TrashViewModel
import com.usmanini.briojot.ui.theme.BrioColors

@Composable
fun BrioJotNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = BottomNavDestination.entries.any { it.route == currentRoute }

    val canNavigate: () -> Boolean = {
        navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BrioColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = BrioColors.TextPrimary,
                    contentColor = Color.White,
                    actionColor = BrioColors.AccentTealLight
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = BrioColors.HairlineBorder, thickness = 1.dp)
                    NavigationBar(
                        containerColor = BrioColors.Surface,
                        tonalElevation = 0.dp
                    ) {
                        BottomNavDestination.entries.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(destination.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) {
                                            destination.selectedIcon
                                        } else {
                                            destination.unselectedIcon
                                        },
                                        contentDescription = destination.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrioColors.AccentTeal,
                                    selectedTextColor = BrioColors.AccentTeal,
                                    indicatorColor = BrioColors.AccentTealLight.copy(alpha = 0.65f),
                                    unselectedIconColor = BrioColors.TextSecondary,
                                    unselectedTextColor = BrioColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.HOME,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable(NavRoutes.HOME) {
                val viewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(
                        appContainer.noteRepository,
                        appContainer.preferencesRepository
                    )
                )
                HomeScreen(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    onOpenNote = { noteId ->
                        if (canNavigate()) {
                            navController.navigate(NavRoutes.editorRoute(noteId = noteId))
                        }
                    },
                    onCreateNote = { isChecklist ->
                        if (canNavigate()) {
                            navController.navigate(NavRoutes.editorRoute(isChecklist = isChecklist))
                        }
                    },
                    modifier = Modifier
                        .padding(innerPadding)
                        .statusBarsPadding()
                )
            }

            composable(NavRoutes.ARCHIVE) {
                val viewModel: ArchiveViewModel = viewModel(
                    factory = ArchiveViewModel.Factory(appContainer.noteRepository)
                )
                ArchiveScreen(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    onOpenNote = { noteId ->
                        if (canNavigate()) {
                            navController.navigate(NavRoutes.editorRoute(noteId = noteId))
                        }
                    },
                    modifier = Modifier
                        .padding(innerPadding)
                        .statusBarsPadding()
                )
            }

            composable(NavRoutes.TRASH) {
                val viewModel: TrashViewModel = viewModel(
                    factory = TrashViewModel.Factory(appContainer.noteRepository)
                )
                TrashScreen(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier
                        .padding(innerPadding)
                        .statusBarsPadding()
                )
            }

            composable(NavRoutes.SETTINGS) {
                val viewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(
                        appContainer.preferencesRepository,
                        appContainer.noteRepository
                    )
                )
                SettingsScreen(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier
                        .padding(innerPadding)
                        .statusBarsPadding()
                )
            }

            composable(
                route = NavRoutes.EDITOR,
                arguments = listOf(
                    navArgument("noteId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    },
                    navArgument("isChecklist") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                ),
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(260)
                    ) + fadeIn(animationSpec = tween(220))
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(220)
                    ) + fadeOut(animationSpec = tween(180))
                }
            ) { entry ->
                val noteId = entry.arguments?.getLong("noteId") ?: -1L
                val isChecklist = entry.arguments?.getBoolean("isChecklist") ?: false
                val viewModel: EditorViewModel = viewModel(
                    factory = EditorViewModel.Factory(
                        noteId = noteId,
                        isChecklist = isChecklist,
                        noteRepository = appContainer.noteRepository,
                        persistenceScope = appContainer.persistenceScope
                    )
                )
                EditorScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        if (navController.currentDestination?.route?.startsWith(NavRoutes.EDITOR_BASE) == true) {
                            navController.popBackStack()
                        }
                    }
                )
            }
        }
    }
}

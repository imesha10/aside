package app.aside.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.aside.AppContainer
import app.aside.ui.archive.ArchivedScreen
import app.aside.ui.home.HomeScreen
import app.aside.ui.home.ThreadListViewModel
import app.aside.ui.search.SearchScreen
import app.aside.ui.search.SearchViewModel
import app.aside.ui.settings.SettingsScreen
import app.aside.ui.settings.SettingsViewModel
import app.aside.ui.thread.ThreadScreen
import app.aside.ui.thread.ThreadViewModel
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data class ThreadRoute(val threadId: Long, val focusTextId: Long = 0)   // threadId 0 = New thread
@Serializable data object ArchivedRoute
@Serializable data object SearchRoute
@Serializable data object SettingsRoute

private val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** [newThreadRequests] goes up by one each time the launcher shortcut is used. */
@Composable
fun AsideNav(container: AppContainer, enterSends: Boolean, newThreadRequests: Int) {
    val nav = rememberNavController()
    val bar = remember { UndoBarState(container.appScope) }
    val shift = with(LocalDensity.current) { 30.dp.roundToPx() }

    LaunchedEffect(newThreadRequests) {
        if (newThreadRequests > 0) nav.navigate(ThreadRoute(0)) { popUpTo<HomeRoute>() }
    }

    fun enterFrom(offset: Int): EnterTransition =
        slideInHorizontally(tween(300, easing = Standard)) { offset } + fadeIn(tween(180, delayMillis = 60))

    fun leaveTo(offset: Int): ExitTransition =
        slideOutHorizontally(tween(300, easing = Standard)) { offset } + fadeOut(tween(90))

    CompositionLocalProvider(LocalUndoBar provides bar) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
            NavHost(
                navController = nav,
                startDestination = HomeRoute,
                enterTransition = { enterFrom(shift) },
                exitTransition = { leaveTo(-shift) },
                popEnterTransition = { enterFrom(-shift) },
                popExitTransition = { leaveTo(shift) },
            ) {
                composable<HomeRoute> { entry ->
                    HomeScreen(
                        viewModel = viewModel { ThreadListViewModel(container, showArchived = false) },
                        onOpen = { nav.go(entry, ThreadRoute(it)) },
                        onNew = { nav.go(entry, ThreadRoute(0)) },
                        onSearch = { nav.go(entry, SearchRoute) },
                        onArchived = { nav.go(entry, ArchivedRoute) },
                        onSettings = { nav.go(entry, SettingsRoute) },
                    )
                }
                composable<ThreadRoute> { entry ->
                    val route = entry.toRoute<ThreadRoute>()
                    ThreadScreen(
                        viewModel = viewModel { ThreadViewModel(container, createSavedStateHandle(), route.threadId) },
                        startFresh = route.threadId == 0L,
                        focusTextId = route.focusTextId,
                        enterSends = enterSends,
                        onBack = { nav.back(entry) },
                        onOpenInstead = { id ->
                            nav.navigate(ThreadRoute(id)) { popUpTo<ThreadRoute> { inclusive = true } }
                        },
                    )
                }
                composable<ArchivedRoute> { entry ->
                    ArchivedScreen(
                        viewModel = viewModel { ThreadListViewModel(container, showArchived = true) },
                        onBack = { nav.back(entry) },
                        onOpen = { nav.go(entry, ThreadRoute(it)) },
                    )
                }
                composable<SearchRoute> { entry ->
                    SearchScreen(
                        viewModel = viewModel { SearchViewModel(container) },
                        onBack = { nav.back(entry) },
                        onOpen = { threadId, textId -> nav.go(entry, ThreadRoute(threadId, textId)) },
                    )
                }
                composable<SettingsRoute> { entry ->
                    SettingsScreen(
                        viewModel = viewModel { SettingsViewModel(container) },
                        onBack = { nav.back(entry) },
                    )
                }
            }

            val current by nav.currentBackStackEntryAsState()
            val destination = current?.destination
            val clearance = when {
                destination?.hasRoute<HomeRoute>() == true -> 88.dp
                destination?.hasRoute<ThreadRoute>() == true -> 72.dp
                else -> 12.dp
            }
            UndoBar(
                bar,
                Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                    .padding(bottom = clearance),
            )
        }
    }
}

/** Ignores a second tap that lands while the first is already changing the screen. */
private fun NavHostController.go(from: NavBackStackEntry, route: Any) {
    if (from.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) && currentBackStackEntry == from) navigate(route)
}

private fun NavHostController.back(from: NavBackStackEntry) {
    if (currentBackStackEntry == from) popBackStack()
}

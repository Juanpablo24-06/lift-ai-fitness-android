package com.example.app_de_ejercicios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosProfile
import com.example.app_de_ejercicios.data.EthosRepository
import com.example.app_de_ejercicios.ui.navigation.AppRoute
import com.example.app_de_ejercicios.ui.navigation.AppTab
import com.example.app_de_ejercicios.ui.navigation.BottomNavBar
import com.example.app_de_ejercicios.ui.screens.flows.AddMeasureScreen
import com.example.app_de_ejercicios.ui.screens.flows.CreateExerciseScreen
import com.example.app_de_ejercicios.ui.screens.flows.CreateRoutineStep1Screen
import com.example.app_de_ejercicios.ui.screens.flows.CreateRoutineStep2Screen
import com.example.app_de_ejercicios.ui.screens.flows.CreateRoutineStep3Screen
import com.example.app_de_ejercicios.ui.screens.flows.ExerciseLibraryScreen
import com.example.app_de_ejercicios.ui.screens.profile.ProfileScreen
import com.example.app_de_ejercicios.ui.screens.progress.ProgressScreen
import com.example.app_de_ejercicios.ui.screens.routines.RoutinesScreen
import com.example.app_de_ejercicios.ui.screens.routines.RoutineDetailScreen
import com.example.app_de_ejercicios.ui.screens.today.TodayScreen
import com.example.app_de_ejercicios.ui.screens.train.ActiveSessionScreen
import com.example.app_de_ejercicios.ui.screens.train.TrainScreen
import com.example.app_de_ejercicios.ui.theme.EthosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repo = remember { EthosRepository(applicationContext) }
            val appState by repo.state
            EthosTheme(appState.profile.theme, dynamicColor = appState.profile.dynamicColorEnabled) {
                EthosApp(repo)
            }
        }
    }
}

@Composable
fun EthosApp(repo: EthosRepository) {
    val appState by repo.state
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
        ?: AppTab.HOY.route
    val mainTabRoutes = AppTab.entries.map { it.route }
    val mainRoutes = mainTabRoutes.toSet()
    var visibleTabRoute by remember { mutableStateOf(currentRoute.takeIf { it in mainRoutes } ?: AppTab.HOY.route) }

    LaunchedEffect(currentRoute) {
        if (currentRoute in mainRoutes) visibleTabRoute = currentRoute
    }

    fun NavOptionsBuilder.clearToRoot() {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = false
        }
        launchSingleTop = true
        restoreState = false
    }

    fun navigateMain(route: String) {
        if (route == currentRoute) return
        if (route in mainRoutes) visibleTabRoute = route
        navController.navigate(route) { clearToRoot() }
    }

    fun finishFlowToTab(route: String) {
        navController.navigate(route) { clearToRoot() }
    }

    fun backToTrain() {
        if (!navController.popBackStack()) {
            navigateMain(AppTab.ENTRENAR.route)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        NavHost(
            navController = navController,
            startDestination = AppTab.HOY.route,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            enterTransition = {
                if (initialState.destination.route in mainRoutes && targetState.destination.route in mainRoutes) {
                    EnterTransition.None
                } else {
                    fadeIn(tween(120)) + scaleIn(tween(120), initialScale = 0.985f)
                }
            },
            exitTransition = {
                if (initialState.destination.route in mainRoutes && targetState.destination.route in mainRoutes) {
                    ExitTransition.None
                } else {
                    fadeOut(tween(90)) + scaleOut(tween(90), targetScale = 1.015f)
                }
            },
            popEnterTransition = {
                if (initialState.destination.route in mainRoutes && targetState.destination.route in mainRoutes) {
                    EnterTransition.None
                } else {
                    fadeIn(tween(120)) + scaleIn(tween(120), initialScale = 0.985f)
                }
            },
            popExitTransition = {
                if (initialState.destination.route in mainRoutes && targetState.destination.route in mainRoutes) {
                    ExitTransition.None
                } else {
                    fadeOut(tween(90)) + scaleOut(tween(90), targetScale = 1.015f)
                }
            },
        ) {
            composable(AppTab.HOY.route) {
                MainTabsPager(
                    state = appState,
                    currentRoute = currentRoute,
                    onPageSettled = { route -> navigateMain(route) },
                    onVisiblePageChanged = { route -> visibleTabRoute = route },
                    onCreateRoutine = { navController.navigate(AppRoute.CREAR_RUTINA_1) },
                    onStartWorkout = { navController.navigate(AppRoute.ACTIVE_SESSION) },
                    onOpenRoutine = {
                        navController.navigate(AppRoute.routineDetail(it))
                    },
                    onToggleRoutine = repo::setRoutineEnabled,
                    onSaveProfile = repo::saveProfile,
                )
            }
            composable(AppRoute.RUTINAS) {
                RoutinesScreen(
                    state = appState,
                    onBack = { backToTrain() },
                    onCreateRoutine = { navController.navigate(AppRoute.CREAR_RUTINA_1) },
                    onOpenRoutine = {
                        navController.navigate(AppRoute.routineDetail(it))
                    },
                    onToggleRoutine = repo::setRoutineEnabled,
                )
            }
            composable(AppTab.ENTRENAR.route) {
                MainTabsPager(
                    state = appState,
                    currentRoute = currentRoute,
                    onPageSettled = { route -> navigateMain(route) },
                    onVisiblePageChanged = { route -> visibleTabRoute = route },
                    onCreateRoutine = { navController.navigate(AppRoute.CREAR_RUTINA_1) },
                    onStartWorkout = { navController.navigate(AppRoute.ACTIVE_SESSION) },
                    onOpenRoutine = {
                        navController.navigate(AppRoute.routineDetail(it))
                    },
                    onToggleRoutine = repo::setRoutineEnabled,
                    onSaveProfile = repo::saveProfile,
                )
            }
            composable(AppRoute.PROGRESO) {
                ProgressScreen(
                    state = appState,
                    onAddMeasure = { navController.navigate(AppRoute.ADD_MEASURE) },
                    onDeleteMeasure = repo::deleteMeasure,
                )
            }
            composable(AppTab.PERFIL.route) {
                MainTabsPager(
                    state = appState,
                    currentRoute = currentRoute,
                    onPageSettled = { route -> navigateMain(route) },
                    onVisiblePageChanged = { route -> visibleTabRoute = route },
                    onCreateRoutine = { navController.navigate(AppRoute.CREAR_RUTINA_1) },
                    onStartWorkout = { navController.navigate(AppRoute.ACTIVE_SESSION) },
                    onOpenRoutine = {
                        navController.navigate(AppRoute.routineDetail(it))
                    },
                    onToggleRoutine = repo::setRoutineEnabled,
                    onSaveProfile = repo::saveProfile,
                )
            }
            composable(AppRoute.CREAR_RUTINA_1) {
                CreateRoutineStep1Screen(
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(AppRoute.CREAR_RUTINA_2) },
                )
            }
            composable(AppRoute.CREAR_RUTINA_2) {
                CreateRoutineStep2Screen(
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(AppRoute.CREAR_RUTINA_3) },
                )
            }
            composable(AppRoute.CREAR_RUTINA_3) {
                CreateRoutineStep3Screen(
                    exercises = appState.customExercises,
                    onBack = { navController.popBackStack() },
                    onCreateExercise = { navController.navigate(AppRoute.CREAR_EJERCICIO) },
                    onSave = {
                        repo.saveRoutine(it)
                        finishFlowToTab(AppTab.ENTRENAR.route)
                    },
                )
            }
            composable(AppRoute.BIBLIOTECA_EJERCICIOS) {
                ExerciseLibraryScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                    onCreateExercise = { navController.navigate(AppRoute.CREAR_EJERCICIO) },
                    onDeleteExercise = repo::deleteExercise,
                )
            }
            composable(AppRoute.CREAR_EJERCICIO) {
                CreateExerciseScreen(
                    onBack = { navController.popBackStack() },
                    onSave = {
                        repo.saveExercise(it)
                        navController.popBackStack()
                    },
                )
            }
            composable(AppRoute.ADD_MEASURE) {
                AddMeasureScreen(
                    onBack = { navController.popBackStack() },
                    onSave = {
                        repo.saveMeasure(it)
                        navController.popBackStack()
                    },
                )
            }
            composable(
                route = AppRoute.ROUTINE_DETAIL,
                arguments = listOf(navArgument("routineId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val routineId = backStackEntry.arguments?.getString("routineId")
                RoutineDetailScreen(
                    state = appState,
                    routineId = routineId,
                    onBack = { navController.popBackStack() },
                    onSave = repo::saveRoutine,
                    onDelete = repo::deleteRoutine,
                    onStart = {
                        routineId?.let(repo::setActiveRoutine)
                        navController.navigate(AppRoute.ACTIVE_SESSION)
                    },
                )
            }
            composable(AppRoute.ACTIVE_SESSION) {
                ActiveSessionScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                    onFinish = {
                        repo.saveSession(it)
                        finishFlowToTab(AppTab.HOY.route)
                    },
                )
            }
        }
        if (currentRoute in mainRoutes && appState.onboardingCompleted) {
            BottomNavBar(
                currentRoute = visibleTabRoute,
                onNavigate = { route -> navigateMain(route) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MainTabsPager(
    state: EthosAppState,
    currentRoute: String,
    onPageSettled: (String) -> Unit,
    onVisiblePageChanged: (String) -> Unit,
    onCreateRoutine: () -> Unit,
    onStartWorkout: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onSaveProfile: (EthosProfile) -> Unit,
) {
    val tabs = AppTab.entries
    val currentIndex = tabs.indexOfFirst { it.route == currentRoute }.takeIf { it >= 0 } ?: 0
    val pagerState = rememberPagerState(initialPage = currentIndex, pageCount = { tabs.size })

    LaunchedEffect(currentIndex) {
        if (!pagerState.isScrollInProgress && pagerState.currentPage != currentIndex) {
            pagerState.scrollToPage(currentIndex)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            onVisiblePageChanged(tabs[page].route)
        }
    }
    LaunchedEffect(pagerState, currentRoute) {
        snapshotFlow { pagerState.isScrollInProgress }.collect { isDragging ->
            if (!isDragging) {
                val route = tabs[pagerState.currentPage].route
                if (route != currentRoute) onPageSettled(route)
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        when (tabs[page]) {
            AppTab.HOY -> TodayScreen(
                state = state,
                onCreateRoutine = onCreateRoutine,
                onStartWorkout = onStartWorkout,
            )
            AppTab.ENTRENAR -> TrainScreen(
                state = state,
                onCreateRoutine = onCreateRoutine,
                onStartWorkout = onStartWorkout,
                onOpenRoutine = onOpenRoutine,
                onToggleRoutine = onToggleRoutine,
            )
            AppTab.PERFIL -> ProfileScreen(
                state = state,
                onSaveProfile = onSaveProfile,
            )
        }
    }
}

package com.example.app_de_ejercicios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.app_de_ejercicios.data.EthosRepository
import com.example.app_de_ejercicios.ui.navigation.AppRoute
import com.example.app_de_ejercicios.ui.navigation.AppTab
import com.example.app_de_ejercicios.ui.navigation.BottomNavBar
import com.example.app_de_ejercicios.ui.navigation.MainTabsPager
import com.example.app_de_ejercicios.ui.screens.flows.AddMeasureScreen
import com.example.app_de_ejercicios.ui.screens.flows.CreateExerciseScreen
import com.example.app_de_ejercicios.ui.screens.flows.CreateRoutineAddExerciseScreen
import com.example.app_de_ejercicios.ui.screens.flows.CreateRoutineStep1Screen
import com.example.app_de_ejercicios.ui.screens.flows.CreateRoutineStep2Screen
import com.example.app_de_ejercicios.ui.screens.flows.CreateRoutineStep3Screen
import com.example.app_de_ejercicios.ui.screens.flows.ExerciseLibraryScreen
import com.example.app_de_ejercicios.ui.screens.progress.ProgressScreen
import com.example.app_de_ejercicios.ui.screens.progress.ProgressSessionsScreen
import com.example.app_de_ejercicios.ui.screens.progress.ProgressStreakScreen
import com.example.app_de_ejercicios.ui.screens.progress.ProgressTimeScreen
import com.example.app_de_ejercicios.ui.screens.progress.ProgressVolumeScreen
import com.example.app_de_ejercicios.ui.screens.routines.RoutinesScreen
import com.example.app_de_ejercicios.ui.screens.routines.RoutineDetailScreen
import com.example.app_de_ejercicios.ui.screens.today.WeekDetailScreen
import com.example.app_de_ejercicios.ui.screens.train.ActiveSessionScreen
import com.example.app_de_ejercicios.ui.theme.EthosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_APP_de_ejercicios)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureDisplayForHighRefreshRate()
        setContent {
            val repo = remember { EthosRepository(applicationContext) }
            val appState by repo.state
            EthosTheme(
                themePreference = appState.profile.theme,
                colorThemePreference = appState.profile.colorTheme,
                dynamicColor = appState.profile.dynamicColorEnabled,
            ) {
                EthosApp(repo)
            }
        }
    }
}

private fun ComponentActivity.configureDisplayForHighRefreshRate() {
    val preferredRefreshRate = display
        ?.supportedModes
        ?.map { it.refreshRate }
        ?.filter { it >= 90f }
        ?.maxOrNull()
        ?: display?.refreshRate?.takeIf { it >= 90f }
        ?: 120f

    window.attributes = window.attributes.apply {
        this.preferredRefreshRate = preferredRefreshRate
    }
    runCatching {
        window.javaClass
            .getMethod("setFrameRateBoostOnTouchEnabled", Boolean::class.javaPrimitiveType!!)
            .invoke(window, true)
    }
    runCatching {
        window.javaClass
            .getMethod("setFrameRatePowerSavingsBalanced", Boolean::class.javaPrimitiveType!!)
            .invoke(window, false)
    }
    window.decorView.post {
        runCatching {
            window.decorView.javaClass
                .getMethod("setRequestedFrameRate", Float::class.javaPrimitiveType!!)
                .invoke(window.decorView, preferredRefreshRate)
        }
    }
}

@Composable
fun EthosApp(repo: EthosRepository) {
    val appState by repo.state
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
        ?: AppTab.HOY.route
    val mainRoutes = remember { AppTab.entries.map { it.route }.toSet() }
    val initialMainRoute = currentRoute.takeIf { it in mainRoutes } ?: AppTab.HOY.route
    var pagerTargetRoute by remember { mutableStateOf(initialMainRoute) }
    var visibleTabRoute by remember { mutableStateOf(initialMainRoute) }
    var tabIndicatorPosition by remember {
        mutableFloatStateOf(AppTab.entries.indexOfFirst { it.route == initialMainRoute }.takeIf { it >= 0 }?.toFloat() ?: 0f)
    }
    var tabIndicatorTracksPager by remember { mutableStateOf(false) }
    var mainOverlayOpen by remember { mutableStateOf(false) }

    fun mainRouteIndex(route: String): Float {
        return AppTab.entries.indexOfFirst { it.route == route }.takeIf { it >= 0 }?.toFloat() ?: 0f
    }

    fun isMainRoute(route: String?): Boolean {
        return route != null && route in mainRoutes
    }

    fun openedScreenEnter(isMainTarget: Boolean): EnterTransition {
        return if (isMainTarget) {
            fadeIn(animationSpec = tween(130))
        } else {
            fadeIn(animationSpec = tween(150)) +
                slideInVertically(animationSpec = tween(190), initialOffsetY = { it / 10 })
        }
    }

    fun openedScreenExit(closingDown: Boolean): ExitTransition {
        val offset: (Int) -> Int = { height -> if (closingDown) height / 10 else -height / 18 }
        return fadeOut(animationSpec = tween(120)) +
            slideOutVertically(animationSpec = tween(170), targetOffsetY = offset)
    }

    fun NavOptionsBuilder.clearToRoot() {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = false
        }
        launchSingleTop = true
        restoreState = false
    }

    fun navigateToMainRoute(route: String) {
        if (route !in mainRoutes) return
        visibleTabRoute = route
        pagerTargetRoute = route
        mainOverlayOpen = false
        if (currentRoute !in mainRoutes) {
            tabIndicatorPosition = mainRouteIndex(route)
            tabIndicatorTracksPager = false
            navController.navigate(AppTab.HOY.route) { clearToRoot() }
        }
    }

    fun selectMainTab(route: String) {
        if (route !in mainRoutes) return
        navigateToMainRoute(route)
    }

    fun commitMainTab(route: String) {
        if (route !in mainRoutes) return
        pagerTargetRoute = route
        visibleTabRoute = route
    }

    fun finishFlowToTab(route: String) {
        navigateToMainRoute(route)
    }

    fun backToTrain() {
        if (!navController.popBackStack()) {
            navigateToMainRoute(AppTab.ENTRENAR.route)
        }
    }

    @Composable
    fun MainTabsContent() {
        MainTabsPager(
            state = appState,
            selectedRoute = pagerTargetRoute,
            onVisiblePageChanged = { route -> visibleTabRoute = route },
            onPageSettled = { route -> commitMainTab(route) },
            onTabPositionChanged = { position, tracksPager ->
                tabIndicatorPosition = position
                tabIndicatorTracksPager = tracksPager
            },
            onCreateRoutine = { navController.navigate(AppRoute.CREAR_RUTINA_1) },
            onStartWorkout = { navController.navigate(AppRoute.ACTIVE_SESSION) },
            onStartRoutine = { routineId ->
                repo.startRoutineNow(routineId)
                navController.navigate(AppRoute.ACTIVE_SESSION)
            },
            onOpenTrain = { navigateToMainRoute(AppTab.ENTRENAR.route) },
            onOpenExerciseLibrary = { navController.navigate(AppRoute.BIBLIOTECA_EJERCICIOS) },
            onOpenProgress = { navController.navigate(AppRoute.PROGRESO) },
            onOpenProgressSessions = { navController.navigate(AppRoute.PROGRESS_SESSIONS) },
            onOpenProgressTime = { navController.navigate(AppRoute.PROGRESS_TIME) },
            onOpenProgressStreak = { navController.navigate(AppRoute.PROGRESS_STREAK) },
            onOpenProgressVolume = { navController.navigate(AppRoute.PROGRESS_VOLUME) },
            onOpenWeek = { navController.navigate(AppRoute.WEEK_DETAIL) },
            onOpenRoutine = { routineId ->
                navController.navigate(AppRoute.routineDetail(routineId))
            },
            onToggleRoutine = repo::setRoutineEnabled,
            onSaveProfile = repo::saveProfile,
            onAddMeasure = { navController.navigate(AppRoute.ADD_MEASURE) },
            onDeleteMeasure = repo::deleteMeasure,
            onMainOverlayChange = { open -> mainOverlayOpen = open },
        )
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
                val initialMain = isMainRoute(initialState.destination.route)
                val targetMain = isMainRoute(targetState.destination.route)
                if (initialMain && targetMain) EnterTransition.None else openedScreenEnter(targetMain)
            },
            exitTransition = {
                val initialMain = isMainRoute(initialState.destination.route)
                val targetMain = isMainRoute(targetState.destination.route)
                when {
                    initialMain && targetMain -> ExitTransition.None
                    initialMain -> fadeOut(animationSpec = tween(90))
                    else -> openedScreenExit(closingDown = false)
                }
            },
            popEnterTransition = {
                val initialMain = isMainRoute(initialState.destination.route)
                val targetMain = isMainRoute(targetState.destination.route)
                if (initialMain && targetMain) EnterTransition.None else openedScreenEnter(targetMain)
            },
            popExitTransition = {
                val initialMain = isMainRoute(initialState.destination.route)
                val targetMain = isMainRoute(targetState.destination.route)
                if (initialMain && targetMain) ExitTransition.None else openedScreenExit(closingDown = true)
            },
        ) {
            composable(AppTab.HOY.route) {
                MainTabsContent()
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
                    onStartRoutine = { routineId ->
                        repo.startRoutineNow(routineId)
                        navController.navigate(AppRoute.ACTIVE_SESSION)
                    },
                )
            }
            composable(AppTab.ENTRENAR.route) {
                MainTabsContent()
            }
            composable(AppRoute.PROGRESO) {
                ProgressScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                    onOpenSessions = { navController.navigate(AppRoute.PROGRESS_SESSIONS) },
                    onOpenTime = { navController.navigate(AppRoute.PROGRESS_TIME) },
                    onOpenStreak = { navController.navigate(AppRoute.PROGRESS_STREAK) },
                    onOpenVolume = { navController.navigate(AppRoute.PROGRESS_VOLUME) },
                )
            }
            composable(AppRoute.PROGRESS_SESSIONS) {
                ProgressSessionsScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(AppRoute.PROGRESS_TIME) {
                ProgressTimeScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(AppRoute.PROGRESS_STREAK) {
                ProgressStreakScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(AppRoute.PROGRESS_VOLUME) {
                ProgressVolumeScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(AppRoute.WEEK_DETAIL) {
                WeekDetailScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(AppTab.PERFIL.route) {
                MainTabsContent()
            }
            composable(AppRoute.CREAR_RUTINA_1) {
                CreateRoutineStep1Screen(
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(AppRoute.CREAR_RUTINA_2) },
                )
            }
            composable(AppRoute.CREAR_RUTINA_2) {
                CreateRoutineStep2Screen(
                    exercises = appState.customExercises,
                    onBack = { navController.popBackStack() },
                    onAddExercise = { section ->
                        navController.navigate(AppRoute.createRoutineAddExercise(section.name))
                    },
                    onSave = {
                        repo.saveRoutine(it)
                        finishFlowToTab(AppTab.ENTRENAR.route)
                    },
                )
            }
            composable(AppRoute.CREAR_RUTINA_3) {
                CreateRoutineStep3Screen(
                    exercises = appState.customExercises,
                    onBack = { navController.popBackStack() },
                    onAddExercise = { section ->
                        navController.navigate(AppRoute.createRoutineAddExercise(section.name))
                    },
                    onSave = {
                        repo.saveRoutine(it)
                        finishFlowToTab(AppTab.ENTRENAR.route)
                    },
                )
            }
            composable(
                route = AppRoute.CREAR_RUTINA_ADD_EXERCISE,
                arguments = listOf(navArgument("section") { type = NavType.StringType }),
            ) { backStackEntry ->
                CreateRoutineAddExerciseScreen(
                    exercises = appState.customExercises,
                    sectionArg = backStackEntry.arguments?.getString("section"),
                    onBack = { navController.popBackStack() },
                    onAdded = {
                        navController.navigate(AppRoute.CREAR_RUTINA_2) {
                            popUpTo(AppRoute.CREAR_RUTINA_2) { inclusive = true }
                            launchSingleTop = true
                        }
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
                        routineId?.let(repo::startRoutineNow)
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
        AnimatedVisibility(
            visible = currentRoute in mainRoutes && appState.onboardingCompleted && !mainOverlayOpen,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(animationSpec = tween(140)) +
                slideInVertically(animationSpec = tween(190), initialOffsetY = { it / 2 }),
            exit = fadeOut(animationSpec = tween(110)) +
                slideOutVertically(animationSpec = tween(170), targetOffsetY = { it / 2 }),
        ) {
            BottomNavBar(
                currentRoute = visibleTabRoute,
                indicatorPosition = tabIndicatorPosition,
                indicatorTracksPager = tabIndicatorTracksPager,
                onNavigate = { route -> selectMainTab(route) },
            )
        }
    }
}

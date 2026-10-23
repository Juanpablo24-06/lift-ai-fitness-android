package com.juan.lift

import com.juan.lift.ui.components.SharedMotionPage
import com.juan.lift.ui.components.SharedMotionRoot
import com.juan.lift.ui.components.SharedMotionSource
import com.juan.lift.ui.components.LiftScreenOverlay
import com.juan.lift.ui.components.LiftExerciseDetailScreen
import com.juan.lift.ui.navigation.SessionExerciseDetailState
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import com.juan.lift.ui.components.MotionSurface
import com.juan.lift.ui.components.screenMotionProgress
import com.juan.lift.ui.components.screenMotionInputShield
import androidx.compose.ui.Alignment
import androidx.compose.ui.zIndex
import androidx.compose.runtime.saveable.rememberSaveable
import com.juan.lift.ui.navigation.RoutineSceneHost
import com.juan.lift.ui.navigation.QuickCreateControlHost
import com.juan.lift.ui.navigation.RegisterQuickCreate
import com.juan.lift.ui.components.routineSourceDeparture
import com.juan.lift.ui.navigation.LocalRoutineDockState
import com.juan.lift.ui.navigation.RoutineDockState
import com.juan.lift.ui.navigation.routeHasContextDock
import com.juan.lift.ui.navigation.BottomNavBar
import androidx.compose.runtime.CompositionLocalProvider
import com.juan.lift.ui.components.LocalRoutineTransitionState
import com.juan.lift.ui.components.RoutineTransitionState
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import com.juan.lift.ui.navigation.motionComposable
import com.juan.lift.ui.navigation.NavigationMotionState
import com.juan.lift.ui.navigation.LocalNavigationMotionState
import com.juan.lift.ui.components.ScreenMotionState
import com.juan.lift.ui.components.LocalScreenMotionState
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.core.content.ContextCompat
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.LiftRepository
import com.juan.lift.app.LiftApplication
import com.juan.lift.ui.LiftAppActions
import com.juan.lift.ui.LiftAppViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.juan.lift.data.ActiveWorkoutSessionPreview
import com.juan.lift.data.buildWorkoutSessionFromSnapshot
import com.juan.lift.data.effectiveSetPlans
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.reminders.RoutineReminderScheduler
import com.juan.lift.training.TrainingSessionNotificationService
import com.juan.lift.training.TrainingNotificationAction
import com.juan.lift.ui.navigation.AppRoute
import com.juan.lift.ui.navigation.AppTab
import com.juan.lift.ui.navigation.MainTabsPager
import com.juan.lift.ui.screens.flows.AddMeasureScreen
import com.juan.lift.ui.screens.flows.CreateExerciseScreen
import com.juan.lift.ui.screens.flows.CreateExerciseViewModel
import com.juan.lift.ui.screens.flows.ExerciseEquipmentSelectorScreen
import com.juan.lift.ui.screens.flows.ExercisePrimaryMuscleSelectorScreen
import com.juan.lift.ui.screens.flows.ExerciseSecondaryMusclesSelectorScreen
import com.juan.lift.ui.screens.flows.ExerciseTrackingTypeSelectorScreen
import com.juan.lift.ui.screens.flows.CreateRoutineAddExerciseScreen
import com.juan.lift.ui.screens.flows.CreateRoutineViewModel
import com.juan.lift.ui.screens.flows.CreateRoutineStep1Screen
import com.juan.lift.ui.screens.flows.ExerciseLibraryScreen
import com.juan.lift.ui.screens.onboarding.OnboardingScreen
import com.juan.lift.ui.screens.progress.ProgressScreen
import com.juan.lift.ui.screens.progress.ProgressSessionsScreen
import com.juan.lift.ui.screens.progress.ProgressStreakScreen
import com.juan.lift.ui.screens.progress.ProgressTimeScreen
import com.juan.lift.ui.screens.progress.ProgressVolumeScreen
import com.juan.lift.ui.screens.routines.RoutinesScreen
import com.juan.lift.ui.FeatureViewModelFactories
import com.juan.lift.ui.MainOverviewViewModel
import com.juan.lift.ui.screens.flows.ExerciseSearchViewModel
import com.juan.lift.ui.screens.progress.ProgressViewModel
import com.juan.lift.ui.screens.today.WeekViewModel
import com.juan.lift.ui.screens.profile.ProfileViewModel
import com.juan.lift.ui.screens.routines.RoutineDetailScreen
import com.juan.lift.ui.screens.routines.RoutineDetailViewModel
import com.juan.lift.ui.screens.today.WeekDetailScreen
import com.juan.lift.ui.screens.train.ActiveSessionViewModel
import com.juan.lift.ui.screens.train.ActiveSessionScreen
import com.juan.lift.ui.screens.train.FinishWorkoutDialog
import com.juan.lift.ui.theme.LiftTheme
import com.juan.lift.update.AndroidAppUpdateNavigator
import com.juan.lift.update.AppUpdateActions
import com.juan.lift.update.AppUpdateUiState
import com.juan.lift.update.AppUpdateViewModel
import com.juan.lift.update.AppUpdateViewModelFactory
import com.juan.lift.update.GitHubAppUpdateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope

class MainActivity : ComponentActivity() {
    private val openActiveSessionRequest = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Lift)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureDisplayForHighRefreshRate()
        openActiveSessionRequest.value = intent.shouldOpenActiveSession()
        // Keep the system starting window until the first real composition can draw.
        // Otherwise asynchronous local loading can expose an empty decor frame.
        var firstContentReady = false
        val contentView = findViewById<android.view.View>(android.R.id.content)
        contentView.viewTreeObserver.addOnPreDrawListener(object : android.view.ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (!firstContentReady) return false
                contentView.viewTreeObserver.removeOnPreDrawListener(this)
                return true
            }
        })
        lifecycleScope.launch {
            // Recover real local data on IO before composing or accepting edits.
            val (repo, initialSession) = withContext(Dispatchers.IO) {
                (application as LiftApplication).container.repository to (application as LiftApplication).container.activeSessions.current().snapshot
            }
            if (initialSession != null && repo.state.value.routines.any { it.id == initialSession.routineId }) {
                // A restored player/session needs this data on its first composition.
                withContext(Dispatchers.Default) {
                    exerciseCatalogSnapshot(repo.state.value.customExercises).prewarmLookupData()
                }
            }
            setContent {
                val updateFactory = remember {
                    AppUpdateViewModelFactory(
                        repository = GitHubAppUpdateRepository(applicationContext),
                        navigator = AndroidAppUpdateNavigator(applicationContext),
                        installedVersion = BuildConfig.VERSION_NAME,
                        installedVersionCode = BuildConfig.VERSION_CODE,
                    )
                }
                val updateViewModel: AppUpdateViewModel = viewModel(factory = updateFactory)
                val appUpdateState by updateViewModel.uiState.collectAsStateWithLifecycle()
                val appViewModel: LiftAppViewModel = viewModel(factory = LiftAppViewModel.Factory(repo, (application as LiftApplication).container.activeSessions))
                val appState by appViewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(
                    appState.onboardingCompleted,
                    appState.profile.notificationsEnabled,
                    appState.routines,
                ) {
                    withContext(Dispatchers.IO) {
                        RoutineReminderScheduler.sync(applicationContext, appState)
                    }
                }
                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    updateViewModel.onHostResumed()
                }
                LiftTheme(
                    themePreference = appState.profile.theme,
                    colorThemePreference = appState.profile.colorTheme,
                    dynamicColor = appState.profile.dynamicColorEnabled,
                ) {
                    LiftApp(
                        actions = appViewModel,
                        appState = appState,
                        appUpdateState = appUpdateState,
                        appUpdateActions = updateViewModel,
                        openActiveSessionRequested = openActiveSessionRequest.value,
                        onActiveSessionRequestConsumed = { openActiveSessionRequest.value = false },
                    )
                }
            }
            firstContentReady = true
        }

    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.shouldOpenActiveSession()) {
            openActiveSessionRequest.value = true
        }
    }

    companion object {
        const val EXTRA_OPEN_ACTIVE_SESSION = "com.juan.lift.extra.OPEN_ACTIVE_SESSION"
    }
}

private fun Intent?.shouldOpenActiveSession(): Boolean =
    this?.getBooleanExtra(MainActivity.EXTRA_OPEN_ACTIVE_SESSION, false) == true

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
fun LiftApp(
    actions: LiftAppActions,
    appState: LiftAppState,
    appUpdateState: AppUpdateUiState,
    appUpdateActions: AppUpdateActions,
    openActiveSessionRequested: Boolean = false,
    onActiveSessionRequestConsumed: () -> Unit = {},
) {
    val motion = remember { ScreenMotionState() }
    CompositionLocalProvider(LocalScreenMotionState provides motion) {
        AnimatedContent(
            targetState = appState.onboardingCompleted,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
            label = "onboardingToApp",
        ) { completed ->
            val progress = screenMotionProgress("onboardingAppExpansion")
            if (completed) {
                val origin = remember { motion.takeOrigin() }
                MotionSurface(progress, origin) {
                    LiftAppContent(actions, appState, appUpdateState, appUpdateActions,
                        openActiveSessionRequested, onActiveSessionRequestConsumed)
                }
            } else {
                Box(Modifier.fillMaxSize().screenMotionInputShield(progress)) {
                    OnboardingScreen(onFinish = actions::completeOnboarding)
                }
            }
        }
    }
}

@Composable
private fun LiftAppContent(
    actions: LiftAppActions,
    appState: LiftAppState,
    appUpdateState: AppUpdateUiState,
    appUpdateActions: AppUpdateActions,
    openActiveSessionRequested: Boolean,
    onActiveSessionRequestConsumed: () -> Unit,
) {
    val navController = rememberNavController()
    val screenMotion = LocalScreenMotionState.current ?: remember { ScreenMotionState() }
    val navigationMotion = rememberSaveable(saver = NavigationMotionState.Saver) { NavigationMotionState() }
    DisposableEffect(navController, screenMotion, navigationMotion) {
        val listener = NavController.OnDestinationChangedListener { controller, destination, _ ->
            controller.currentBackStackEntry?.let {
                navigationMotion.moveTo(it.id, screenMotion.takeOrigin(), destination.route)
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
    val routineTransitionState = rememberSaveable(saver = RoutineTransitionState.Saver) { RoutineTransitionState() }
    val routineDockState = remember { RoutineDockState() }
    var returnToRoutineAfterSession by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val activeSessionSnapshot by actions.sessionSnapshots.collectAsStateWithLifecycle()
    val sessionFinishState by actions.sessionFinishState.collectAsStateWithLifecycle()
    val sessionFactory = remember(context) {
        val container = (context.applicationContext as LiftApplication).container
        ActiveSessionViewModel.Factory(container.activeSessions, container.repository)
    }
    val profileFactory = remember(context) {
        ProfileViewModel.factory((context.applicationContext as LiftApplication).container.repository)
    }
    val profileModel: ProfileViewModel = viewModel(factory = profileFactory)
    val featureFactories = remember(context) { FeatureViewModelFactories((context.applicationContext as LiftApplication).container) }
    val featureOwner = androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner.current!!
    val overviewModel: MainOverviewViewModel = viewModel(factory = featureFactories.overview)
    val trainSearchModel: ExerciseSearchViewModel = viewModel(factory = featureFactories.quickSearch)
    val routineCreatorFactory = remember(context) {
        CreateRoutineViewModel.factory((context.applicationContext as LiftApplication).container.repository)
    }
    val routineDetailFactory = remember(context) {
        RoutineDetailViewModel.factory((context.applicationContext as LiftApplication).container.repository)
    }
    val routineDetailModel: RoutineDetailViewModel = viewModel(factory = routineDetailFactory)
    remember(routineDetailModel) {
        routineTransitionState.activeRoutineId?.let { routineDetailModel.ensureOpen(it, routineTransitionState.activateAfterSchedule) }
        true
    }
    val currentBackStackEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = currentBackStackEntry?.destination?.route
        ?: AppTab.HOY.route
    val mainRoutes = remember { AppTab.entries.map { it.route }.toSet() }
    val initialMainRoute = currentRoute.takeIf { it in mainRoutes } ?: AppTab.HOY.route
    var pagerTargetRoute by rememberSaveable { mutableStateOf(initialMainRoute) }
    var showFinishActiveSessionDialog by remember { mutableStateOf(false) }
    var quickCreateMenuOpen by remember { mutableStateOf(false) }
    val sessionExerciseDetail = remember { SessionExerciseDetailState() }
    LaunchedEffect(activeSessionSnapshot?.routineId) {
        if (activeSessionSnapshot == null) sessionExerciseDetail.close()
    }

    val activeSessionPreview: ActiveWorkoutSessionPreview? = remember(
        activeSessionSnapshot,
        appState.routines,
    ) {
        activeSessionSnapshot
            ?.let { snapshot ->
                appState.routines
                    .firstOrNull { it.id == snapshot.routineId }
                    ?.let(snapshot::preview)
            }
            ?.takeIf { it.totalSets > 0 }
    }

    LaunchedEffect(currentRoute) {
        sessionExerciseDetail.close()
        if (currentRoute != AppRoute.ACTIVE_SESSION) returnToRoutineAfterSession = false
        if (routineTransitionState.activeRoutineId != null && routineTransitionState.sourceRoute != currentRoute &&
            !(currentRoute == AppRoute.ACTIVE_SESSION && returnToRoutineAfterSession)) {
            routineTransitionState.abort()
        }

    }

    LaunchedEffect(appState.routines, routineTransitionState.activeRoutineId) {
        val id = routineTransitionState.activeRoutineId
        if (id != null && appState.routines.none { it.id == id }) routineTransitionState.abort()
    }

    LaunchedEffect(openActiveSessionRequested, appState.activeRoutineId, currentRoute) {
        if (!openActiveSessionRequested) return@LaunchedEffect
        if (currentRoute != AppRoute.ACTIVE_SESSION) {
            navController.navigate(AppRoute.ACTIVE_SESSION) { launchSingleTop = true }
        }
        onActiveSessionRequestConsumed()
    }

    fun openCreateExercise() {
        navController.navigate(AppRoute.CREAR_EJERCICIO)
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
        pagerTargetRoute = route
        if (currentRoute !in mainRoutes) {
            navController.navigate(AppTab.HOY.route) { clearToRoot() }
        }
    }

    fun selectMainTab(route: String) {
        if (route !in mainRoutes) return
        navigateToMainRoute(route)
    }

    fun finishFlowToTab(route: String) {
        returnToRoutineAfterSession = false
        routineTransitionState.abort()
        navigateToMainRoute(route)
    }

    fun backToTrain() {
        if (!navController.popBackStack()) {
            navigateToMainRoute(AppTab.ENTRENAR.route)
        }
    }

    fun openActiveSession() {
        returnToRoutineAfterSession = routineTransitionState.activeRoutineId != null
        if (currentRoute != AppRoute.ACTIVE_SESSION) {
            navController.navigate(AppRoute.ACTIVE_SESSION) { launchSingleTop = true }
        }
    }

    fun requestFinishActiveSession() {
        showFinishActiveSessionDialog = activeSessionSnapshot != null
    }

    fun performActiveSessionAction(action: TrainingNotificationAction) {
        val snapshot = actions.currentSession() ?: return
        TrainingSessionNotificationService.performAction(context, action, snapshot)
    }

    fun openRoutineDetail(routineId: String, activateAfterSchedule: Boolean = false) {
        if (!routineDetailModel.open(routineId, activateAfterSchedule)) return
        val sourceHasNavigation = currentRoute in mainRoutes && routineDockState.main?.visible != false
        routineTransitionState.prepare(
            routineId, currentRoute, activateAfterSchedule,
            allowCardOrigin = currentRoute == AppRoute.RUTINAS || sourceHasNavigation,
            sourceHasNavigation = sourceHasNavigation,
            contentReady = false,
        )
    }

    fun requestRoutineEnabled(routineId: String, enabled: Boolean) {
        val routine = appState.routines.firstOrNull { it.id == routineId } ?: return
        if (enabled && !routine.hasTrainingDays) {
            openRoutineDetail(routineId, activateAfterSchedule = true)
        } else {
            actions.setRoutineEnabled(routineId, enabled)
        }
    }

    fun requestRoutineStart(routineId: String) {
        val routine = appState.routines.firstOrNull { it.id == routineId } ?: return
        if (!routine.hasTrainingDays || routine.exercises.isEmpty()) {
            openRoutineDetail(routineId, activateAfterSchedule = true)
        } else {
            val existingSession = actions.currentSession()
            if (existingSession != null) {
                openActiveSession()
                return
            }
            actions.beginSession(routineId) ?: return
            openActiveSession()
        }
    }

    @Composable
    fun MainTabsContent() {
        SharedMotionPage(enabled = routineTransitionState.activeRoutineId == null) {
        MainTabsPager(
            state = appState,
            selectedRoute = pagerTargetRoute,
            onTabSelected = ::selectMainTab,
            onPageSettled = { route -> pagerTargetRoute = route },
            activeSessionPreview = activeSessionPreview,
            activeSessionSnapshot = activeSessionSnapshot,
            onCreateRoutine = { navController.navigate(AppRoute.CREAR_RUTINA_1) },
            onCreateExercise = ::openCreateExercise,
            onStartRoutine = ::requestRoutineStart,
            onOpenTrain = { navigateToMainRoute(AppTab.ENTRENAR.route) },
            onOpenExerciseLibrary = { navController.navigate(AppRoute.BIBLIOTECA_EJERCICIOS) },
            onOpenProgress = { navController.navigate(AppRoute.PROGRESO) },
            onOpenProgressSessions = { navController.navigate(AppRoute.PROGRESS_SESSIONS) },
            onOpenProgressTime = { navController.navigate(AppRoute.PROGRESS_TIME) },
            onOpenProgressStreak = { navController.navigate(AppRoute.PROGRESS_STREAK) },
            onOpenProgressVolume = { navController.navigate(AppRoute.PROGRESS_VOLUME) },
            onOpenWeek = { navController.navigate(AppRoute.WEEK_DETAIL) },
            onOpenRoutine = { routineId ->
                openRoutineDetail(routineId)
            },
            onToggleRoutine = ::requestRoutineEnabled,
            overviewModel = overviewModel,
            searchModel = trainSearchModel,
            profileModel = profileModel,
            onAddMeasure = { navController.navigate(AppRoute.ADD_MEASURE) },
            appUpdateState = appUpdateState,
            appUpdateActions = appUpdateActions,
        )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        CompositionLocalProvider(
            LocalScreenMotionState provides screenMotion,
            LocalNavigationMotionState provides navigationMotion,
            LocalRoutineTransitionState provides routineTransitionState,
            LocalRoutineDockState provides routineDockState,
        ) {
        SharedMotionRoot(Modifier.fillMaxSize()
            .zIndex(if (currentRoute == AppRoute.ACTIVE_SESSION || navigationMotion.sessionLayerVisible) 1.5f else 0f)) {
        NavHost(
                navController = navController,
                startDestination = AppTab.HOY.route,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .zIndex(if (currentRoute == AppRoute.ACTIVE_SESSION || navigationMotion.sessionLayerVisible) 1.5f else 0f)
                    .onGloballyPositioned {
                        routineTransitionState.viewportOrigin = it.positionInRoot()
                        screenMotion.viewportOrigin = it.positionInRoot()
                    },
        ) {
            motionComposable(AppTab.HOY.route) {
                MainTabsContent()
            }
            motionComposable(AppRoute.RUTINAS) {
                RoutinesScreen(
                    state = appState,
                    model = overviewModel,
                    activeSessionRoutineId = activeSessionSnapshot?.routineId,
                    onBack = { backToTrain() },
                    onCreateRoutine = { navController.navigate(AppRoute.CREAR_RUTINA_1) },
                    onOpenRoutine = {
                        openRoutineDetail(it)
                    },
                    onToggleRoutine = ::requestRoutineEnabled,
                    onStartRoutine = ::requestRoutineStart,
                )
            }
            motionComposable(AppTab.ENTRENAR.route) {
                MainTabsContent()
            }
            motionComposable(AppRoute.PROGRESO) {
                ProgressScreen(
                    state = appState,
                    model = viewModel<ProgressViewModel>(viewModelStoreOwner = featureOwner, factory = featureFactories.progress),
                    onBack = { navController.popBackStack() },
                    onOpenSessions = { navController.navigate(AppRoute.PROGRESS_SESSIONS) },
                    onOpenTime = { navController.navigate(AppRoute.PROGRESS_TIME) },
                    onOpenStreak = { navController.navigate(AppRoute.PROGRESS_STREAK) },
                    onOpenVolume = { navController.navigate(AppRoute.PROGRESS_VOLUME) },
                )
            }
            motionComposable(AppRoute.PROGRESS_SESSIONS) {
                ProgressSessionsScreen(
                    state = appState,
                    model = viewModel<ProgressViewModel>(viewModelStoreOwner = featureOwner, factory = featureFactories.progress),
                    onBack = { navController.popBackStack() },
                )
            }
            motionComposable(AppRoute.PROGRESS_TIME) {
                ProgressTimeScreen(
                    state = appState,
                    model = viewModel<ProgressViewModel>(viewModelStoreOwner = featureOwner, factory = featureFactories.progress),
                    onBack = { navController.popBackStack() },
                )
            }
            motionComposable(AppRoute.PROGRESS_STREAK) {
                ProgressStreakScreen(
                    state = appState,
                    model = viewModel<ProgressViewModel>(viewModelStoreOwner = featureOwner, factory = featureFactories.progress),
                    onBack = { navController.popBackStack() },
                )
            }
            motionComposable(AppRoute.PROGRESS_VOLUME) {
                ProgressVolumeScreen(
                    state = appState,
                    model = viewModel<ProgressViewModel>(viewModelStoreOwner = featureOwner, factory = featureFactories.progress),
                    onBack = { navController.popBackStack() },
                )
            }
            motionComposable(
                route = AppRoute.WEEK_DETAIL,
            ) {
                WeekDetailScreen(
                    model = viewModel<WeekViewModel>(factory = featureFactories.week),
                    onBack = { navController.popBackStack() },
                )
            }
            motionComposable(AppTab.PERFIL.route) {
                MainTabsContent()
            }
            motionComposable(AppRoute.CREAR_RUTINA_1) { entry ->
                val routineModel: CreateRoutineViewModel = viewModel(viewModelStoreOwner = entry, factory = routineCreatorFactory)
                CreateRoutineStep1Screen(
                    model = routineModel,
                    notificationsEnabled = appState.profile.notificationsEnabled,
                    onBack = { navController.popBackStack() },
                    onAddExercise = { section ->
                        routineModel.picker.reset()
                        navController.navigate(AppRoute.createRoutineAddExercise(section.name))
                    },
                    onSave = {
                        actions.saveRoutine(it)
                        finishFlowToTab(AppTab.ENTRENAR.route)
                    },
                )
            }
            motionComposable(
                route = AppRoute.CREAR_RUTINA_ADD_EXERCISE,
                arguments = listOf(navArgument("section") { type = NavType.StringType }),
            ) { backStackEntry ->
                val routineOwner = remember(navController, backStackEntry) {
                    navController.getBackStackEntry(AppRoute.CREAR_RUTINA_1)
                }
                val routineModel: CreateRoutineViewModel = viewModel(viewModelStoreOwner = routineOwner, factory = routineCreatorFactory)
                CreateRoutineAddExerciseScreen(
                    model = routineModel,
                    sectionArg = backStackEntry.arguments?.getString("section"),
                    onBack = { navController.popBackStack() },
                    onAdded = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.CREAR_RUTINA_1) {
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
            motionComposable(AppRoute.BIBLIOTECA_EJERCICIOS) {
                ExerciseLibraryScreen(
                    state = appState,
                    model = viewModel<ExerciseSearchViewModel>(factory = featureFactories.library),
                    onBack = { navController.popBackStack() },
                    onCreateExercise = ::openCreateExercise,
                    onDeleteExercise = actions::deleteExercise,
                    onOpenRoutine = { routineId ->
                        openRoutineDetail(routineId)
                    },
                )
            }
            motionComposable(AppRoute.CREAR_EJERCICIO) { entry ->
                val exerciseModel: CreateExerciseViewModel = viewModel(viewModelStoreOwner = entry)
                CreateExerciseScreen(
                    model = exerciseModel,
                    existingExerciseNames = appState.customExercises.map { it.name },
                    onBack = {
                        navController.popBackStack()
                    },
                    onOpenEquipment = { exerciseModel.beginEquipmentSelection(); navController.navigate(AppRoute.CREAR_EJERCICIO_EQUIPMENT) },
                    onOpenPrimaryMuscle = { exerciseModel.beginPrimarySelection(); navController.navigate(AppRoute.CREAR_EJERCICIO_PRIMARY_MUSCLE) },
                    onOpenSecondaryMuscles = { exerciseModel.beginSecondarySelection(); navController.navigate(AppRoute.CREAR_EJERCICIO_SECONDARY_MUSCLES) },
                    onOpenTrackingType = { navController.navigate(AppRoute.CREAR_EJERCICIO_TRACKING_TYPE) },
                    onSave = {
                        actions.saveExercise(it)
                        if (!navController.popBackStack(AppRoute.BIBLIOTECA_EJERCICIOS, false)) {
                            navController.navigate(AppRoute.BIBLIOTECA_EJERCICIOS) {
                                popUpTo(AppRoute.CREAR_EJERCICIO) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
            motionComposable(
                route = AppRoute.CREAR_EJERCICIO_EQUIPMENT,
            ) { entry ->
                val owner = remember(navController, entry) { navController.getBackStackEntry(AppRoute.CREAR_EJERCICIO) }
                val exerciseModel: CreateExerciseViewModel = viewModel(viewModelStoreOwner = owner)
                ExerciseEquipmentSelectorScreen(exerciseModel) { navController.popBackStack() }
            }
            motionComposable(
                route = AppRoute.CREAR_EJERCICIO_PRIMARY_MUSCLE,
            ) { entry ->
                val owner = remember(navController, entry) { navController.getBackStackEntry(AppRoute.CREAR_EJERCICIO) }
                val exerciseModel: CreateExerciseViewModel = viewModel(viewModelStoreOwner = owner)
                ExercisePrimaryMuscleSelectorScreen(exerciseModel) { navController.popBackStack() }
            }
            motionComposable(
                route = AppRoute.CREAR_EJERCICIO_SECONDARY_MUSCLES,
            ) { entry ->
                val owner = remember(navController, entry) { navController.getBackStackEntry(AppRoute.CREAR_EJERCICIO) }
                val exerciseModel: CreateExerciseViewModel = viewModel(viewModelStoreOwner = owner)
                ExerciseSecondaryMusclesSelectorScreen(exerciseModel) { navController.popBackStack() }
            }
            motionComposable(
                route = AppRoute.CREAR_EJERCICIO_TRACKING_TYPE,
            ) { entry ->
                val owner = remember(navController, entry) { navController.getBackStackEntry(AppRoute.CREAR_EJERCICIO) }
                val exerciseModel: CreateExerciseViewModel = viewModel(viewModelStoreOwner = owner)
                ExerciseTrackingTypeSelectorScreen(exerciseModel) { navController.popBackStack() }
            }
            motionComposable(AppRoute.ADD_MEASURE) {
                AddMeasureScreen(
                    weightUnit = appState.profile.units,
                    onBack = { navController.popBackStack() },
                    onSave = {
                        actions.saveMeasure(it)
                        navController.popBackStack()
                    },
                )
            }
            motionComposable(AppRoute.ACTIVE_SESSION) {
                ActiveSessionScreen(
                    state = appState,
                    onBack = { navController.popBackStack() },
                    model = viewModel(factory = sessionFactory),
                    onFinish = { finishFlowToTab(AppTab.HOY.route) },
                )
            }
        }

        if (showFinishActiveSessionDialog) {
            val snapshot = activeSessionSnapshot
            val routine = snapshot?.let { current ->
                appState.routines.firstOrNull { it.id == current.routineId }
            }
            if (snapshot != null && routine != null) {
                val items = snapshot.exercisesOr(routine.exercises)
                val validDrafts = snapshot.drafts.filterKeys { key ->
                    val item = items.getOrNull(key.exerciseIndex) ?: return@filterKeys false
                    val plans = if (item.setPlans.isEmpty() && item.sets <= 0) emptyList() else item.effectiveSetPlans()
                    key.setIndex in plans.indices
                }
                FinishWorkoutDialog(
                    completedSets = validDrafts.values.count { it.completed },
                    totalSets = items.sumOf { item ->
                        if (item.setPlans.isEmpty() && item.sets <= 0) 0 else item.effectiveSetPlans().size
                    },
                    onDismiss = { showFinishActiveSessionDialog = false },
                    saving = sessionFinishState.saving,
                    error = sessionFinishState.error,
                    onSave = {
                        actions.finishSession(snapshot) {
                            TrainingSessionNotificationService.stop(context)
                            showFinishActiveSessionDialog = false
                        }
                    },
                    onDiscard = {
                        if (actions.discardSession(snapshot)) TrainingSessionNotificationService.stop(context)
                        showFinishActiveSessionDialog = false
                    },
                )
            } else {
                LaunchedEffect(snapshot, routine) {
                    showFinishActiveSessionDialog = false
                }
            }
        }
        routineTransitionState.activeRoutineId?.let { routineId ->
            RoutineSceneHost(routineTransitionState, onClosed = { routineDetailModel.release(routineId) }, visible = currentRoute == routineTransitionState.sourceRoute ||
                (currentRoute == AppRoute.ACTIVE_SESSION && returnToRoutineAfterSession),
                interactive = currentRoute == routineTransitionState.sourceRoute) {
                RoutineDetailScreen(
                    state = appState,
                    model = routineDetailModel,
                    onBack = routineTransitionState::requestClose,
                    onDeleted = { routineTransitionState.abort() },
                    onStart = { requestRoutineStart(routineId) },
                    activeSessionRoutineId = activeSessionSnapshot?.routineId,
                )
            }
        }
        }
        // The compact player and its local detail share their own drawing scope.
        // This keeps the persistent dock above the navigation/routine surface.
        SharedMotionRoot(Modifier.fillMaxSize().zIndex(2f)) {
        val mainDock = routineDockState.main
        val routineDock = routineDockState.routine
        val returningToMain = currentRoute in mainRoutes
        LaunchedEffect(currentRoute, mainDock?.route, routineTransitionState.activeRoutineId, mainDock?.visible) {
            quickCreateMenuOpen = false
        }
        androidx.activity.compose.BackHandler(enabled = returningToMain && quickCreateMenuOpen) {
            quickCreateMenuOpen = false
        }
        RegisterQuickCreate(
            visible = returningToMain && mainDock?.route == AppTab.ENTRENAR.route && mainDock.visible &&
                routineTransitionState.activeRoutineId == null && sessionExerciseDetail.opened == null,
            expanded = quickCreateMenuOpen,
            onToggle = { quickCreateMenuOpen = !quickCreateMenuOpen },
            onCreateRoutine = { quickCreateMenuOpen = false; navController.navigate(AppRoute.CREAR_RUTINA_1) },
            onCreateExercise = { quickCreateMenuOpen = false; openCreateExercise() },
        )
        val contextDock = routineDockState.contexts.forEntry(currentRoute, currentBackStackEntry?.id)
        val contextPending = routeHasContextDock(currentRoute) && contextDock == null
        val dockVisible = when {
            sessionExerciseDetail.opened != null -> false
            routeHasContextDock(currentRoute) -> contextDock?.hidden != true
            routineTransitionState.activeRoutineId != null -> routineDock?.hidden != true
            returningToMain -> mainDock?.visible != false
            else -> false
        }
        val dockProgress = if (routineTransitionState.activeRoutineId != null) {
            if (routineTransitionState.sourceHasNavigation) routineTransitionState.progress else 1f
        } else 0f
        com.juan.lift.ui.components.RetainedMotionVisibility(
            visible = dockVisible,
            // A hidden but retained source stays below the real detail's touch targets.
            modifier = Modifier.align(Alignment.BottomCenter).zIndex(if (dockVisible) 2f else -1f),
            exitMillis = if (sessionExerciseDetail.isPresent) com.juan.lift.ui.components.ScreenMotionMillis else 110,
            retainWhile = sessionExerciseDetail.isPresent,
        ) {
            SharedMotionSource(visible = dockVisible && sessionExerciseDetail.opened == null) {
            BottomNavBar(
                contextPresentation = contextDock,
                contextPending = contextPending,
                controlsEnabled = dockVisible && navigationMotion.destinationProgress >= .999f && !sessionExerciseDetail.isPresent,
                routinePresentation = routineDock,
                routineProgress = dockProgress,
                currentRoute = mainDock?.route ?: pagerTargetRoute,
                indicator = mainDock?.indicator,
                onNavigate = { if (routineTransitionState.activeRoutineId == null) selectMainTab(it) },
                activeSessionPreview = activeSessionPreview,
                activeSessionSnapshot = activeSessionSnapshot,
                activeExercise = sessionExerciseDetail.rendered ?: mainDock?.activeExercise,
                onOpenActiveSession = ::openActiveSession,
                onOpenSessionExercise = { exercise ->
                    quickCreateMenuOpen = false
                    sessionExerciseDetail.open(exercise)
                },
                onToggleSessionPause = { performActiveSessionAction(TrainingNotificationAction.TOGGLE_SESSION_PAUSE) },
                onSubtractRest = { performActiveSessionAction(TrainingNotificationAction.SUBTRACT_REST_15) },
                onAddRest = { performActiveSessionAction(TrainingNotificationAction.ADD_REST_15) },
                onAdvanceStage = { performActiveSessionAction(TrainingNotificationAction.NEXT_STAGE) },
                onRequestFinish = ::requestFinishActiveSession,
            )
            }
        }
        QuickCreateControlHost(
            visible = dockVisible && !routeHasContextDock(currentRoute) && (routineTransitionState.carriesQuickCreate ||
                (returningToMain && mainDock?.route == AppTab.ENTRENAR.route)),
            controlsEnabled = navigationMotion.destinationProgress >= .999f && !sessionExerciseDetail.isPresent,
        )
        androidx.activity.compose.BackHandler(enabled = sessionExerciseDetail.isPresent) { sessionExerciseDetail.close() }
        LiftScreenOverlay(visible = sessionExerciseDetail.opened != null, modifier = Modifier.fillMaxSize()
            .statusBarsPadding().zIndex(1f)) {
            sessionExerciseDetail.rendered?.let { exercise ->
                DisposableEffect(exercise.id) {
                    val owner = Any()
                    sessionExerciseDetail.mount(owner)
                    onDispose {
                        // A cancelled exit must not clear a newer open detail.
                        sessionExerciseDetail.release(owner)
                    }
                }
                LiftExerciseDetailScreen(
                    exercise = exercise, state = appState,
                    sharedMotionKey = "sessionExercise:${exercise.id}",
                    onBack = sessionExerciseDetail::close,
                    onOpenRoutine = { routineId ->
                        sessionExerciseDetail.close()
                        openRoutineDetail(routineId)
                    },
                )
            }
        }
        }
        }
    }
}

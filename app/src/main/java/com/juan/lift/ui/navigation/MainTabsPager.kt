package com.juan.lift.ui.navigation

import com.juan.lift.ui.components.SharedMotionPage
import androidx.compose.animation.core.tween
import com.juan.lift.ui.components.ScreenMotionMillis
import com.juan.lift.ui.components.ScreenMotionEasing
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.dp
import com.juan.lift.ui.theme.BottomNavClearance
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import com.juan.lift.data.ActiveWorkoutSessionPreview
import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.LiftProfile
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.ui.MainOverviewViewModel
import com.juan.lift.ui.screens.flows.ExerciseSearchViewModel
import com.juan.lift.ui.screens.profile.ProfileViewModel
import com.juan.lift.ui.screens.profile.ProfileScreen
import com.juan.lift.ui.screens.today.TodayScreen
import com.juan.lift.ui.screens.train.TrainScreen
import com.juan.lift.update.AppUpdateActions
import com.juan.lift.update.AppUpdateUiState
import com.juan.lift.ui.components.LocalRoutineSourceVisible
import kotlin.math.abs

private const val ManualSwipeSelectionThreshold = 0.08f

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainTabsPager(
    state: LiftAppState,
    selectedRoute: String,
    onTabSelected: (String) -> Unit,
    onPageSettled: (String) -> Unit,
    activeSessionPreview: ActiveWorkoutSessionPreview? = null,
    activeSessionSnapshot: ActiveWorkoutSessionSnapshot? = null,
    onCreateRoutine: () -> Unit,
    onCreateExercise: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onOpenTrain: () -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenProgressSessions: () -> Unit,
    onOpenProgressTime: () -> Unit,
    onOpenProgressStreak: () -> Unit,
    onOpenProgressVolume: () -> Unit,
    onOpenWeek: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    overviewModel: MainOverviewViewModel,
    searchModel: ExerciseSearchViewModel,
    profileModel: ProfileViewModel,
    onAddMeasure: () -> Unit,
    appUpdateState: AppUpdateUiState,
    appUpdateActions: AppUpdateActions,
) {
    val tabs = remember { AppTab.entries.toList() }
    val selectedIndex = tabs.indexOfFirst { it.route == selectedRoute }.takeIf { it >= 0 } ?: 0
    val pagerState = rememberPagerState(initialPage = selectedIndex, pageCount = { tabs.size })
    var programmaticTarget by remember { mutableIntStateOf(-1) }
    var trainSearchActive by remember { mutableStateOf(false) }
    var trainOverlayOpen by remember { mutableStateOf(false) }
    var profileOverlayOpen by remember { mutableStateOf(false) }
    var visibleRoute by remember { mutableStateOf(tabs[selectedIndex].route) }
    val indicator = remember { DockIndicatorState(selectedIndex.toFloat(), tabs.lastIndex.toFloat()) }

    LaunchedEffect(selectedIndex) {
        if (pagerState.currentPage != selectedIndex || abs(pagerState.currentPageOffsetFraction) > .001f) {
            indicator.beginTravel(selectedIndex.toFloat())
            programmaticTarget = selectedIndex
            visibleRoute = tabs[selectedIndex].route
            try {
                pagerState.animateScrollToPage(
                    page = selectedIndex,
                    animationSpec = tween(ScreenMotionMillis, easing = ScreenMotionEasing),
                )
                indicator.updatePosition(selectedIndex.toFloat())
                onPageSettled(tabs[pagerState.currentPage].route)
            } finally {
                if (programmaticTarget == selectedIndex) {
                    programmaticTarget = -1
                }
            }
        } else if (programmaticTarget != -1) {
            visibleRoute = tabs[selectedIndex].route
            indicator.updatePosition(selectedIndex.toFloat())
            programmaticTarget = -1
        }
    }

    LaunchedEffect(pagerState) {
        var wasScrolling = false
        snapshotFlow { pagerState.isScrollInProgress }.collect { isDragging ->
            if (isDragging) {
                wasScrolling = true
            } else if (wasScrolling) {
                wasScrolling = false
                if (programmaticTarget == -1) {
                    val settledRoute = tabs[pagerState.currentPage].route
                    visibleRoute = settledRoute
                    onPageSettled(settledRoute)
                }
            }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow {
            PagerDragSnapshot(
                isScrolling = pagerState.isScrollInProgress,
                settledPage = pagerState.settledPage,
                currentPage = pagerState.currentPage,
                offsetFraction = pagerState.currentPageOffsetFraction,
                targetPage = pagerState.targetPage,
            )
        }.collect { drag ->
            if (drag.isScrolling && programmaticTarget == -1 && drag.targetPage != drag.settledPage) {
                indicator.followTravel(drag.settledPage.toFloat(), drag.targetPage.toFloat())
            }
            indicator.updatePosition(drag.position(tabs.size))
            if (drag.isScrolling && programmaticTarget == -1) {
                val visiblePage = drag.visiblePage(tabs.size)
                val route = tabs.getOrNull(visiblePage)?.route ?: return@collect
                visibleRoute = route
            }
        }
    }

    val mainOverlayOpen = when (visibleRoute) {
        AppTab.ENTRENAR.route -> trainOverlayOpen
        AppTab.PERFIL.route -> profileOverlayOpen
        else -> false
    }
    val pagerScrollEnabled = visibleRoute != AppTab.ENTRENAR.route || !trainSearchActive
    val customExercises = state.customExercises
    val activeSessionCatalog = remember(customExercises) {
        // Keep the lookup across snapshot updates without loading it before a real exercise is needed.
        lazy { exerciseCatalogSnapshot(customExercises) }
    }
    val activeRoutineExercises = state.routines.firstOrNull { it.id == activeSessionSnapshot?.routineId }?.exercises.orEmpty()
    val activeExercise = remember(activeSessionSnapshot, activeSessionCatalog, activeRoutineExercises) {
        val snapshot = activeSessionSnapshot ?: return@remember null
        val exerciseId = sessionMiniPlayerExerciseId(snapshot, activeRoutineExercises) {
            activeSessionCatalog.value.find(it) != null
        } ?: return@remember null
        activeSessionCatalog.value.find(exerciseId)
    }

    LaunchedEffect(visibleRoute) {
        appUpdateActions.onProfileVisibilityChanged(visibleRoute == AppTab.PERFIL.route)
    }

    val dock = LocalRoutineDockState.current
    val dockPresentation = remember(visibleRoute, indicator, mainOverlayOpen, activeExercise) {
        MainDockPresentation(visibleRoute, indicator, !mainOverlayOpen, activeExercise)
    }
    SideEffect { dock?.main = dockPresentation }

    Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().clipToBounds(),
            beyondViewportPageCount = 1,
            userScrollEnabled = pagerScrollEnabled,
        ) { page ->
            Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
                SharedMotionPage(enabled = page == pagerState.currentPage) {
                CompositionLocalProvider(LocalRoutineSourceVisible provides (page == pagerState.currentPage && !trainOverlayOpen)) {
                MainTabPage(
                    tab = tabs[page],
                    state = state,
                    onOpenTrain = onOpenTrain,
                    onOpenProgress = onOpenProgress,
                    onOpenProgressSessions = onOpenProgressSessions,
                    onOpenProgressTime = onOpenProgressTime,
                    onOpenProgressStreak = onOpenProgressStreak,
                    onOpenProgressVolume = onOpenProgressVolume,
                    onOpenWeek = onOpenWeek,
                    onCreateRoutine = onCreateRoutine,
                    onCreateExercise = onCreateExercise,
                    onStartRoutine = onStartRoutine,
                    onOpenExerciseLibrary = onOpenExerciseLibrary,
                    onOpenRoutine = onOpenRoutine,
                    onToggleRoutine = onToggleRoutine,
                    activeSessionVisible = activeSessionPreview != null,
                    activeSessionRoutineId = activeSessionSnapshot?.routineId,
                    activeSessionPaused = activeSessionSnapshot?.sessionPaused == true,
                    onTrainSearchModeChange = { active -> trainSearchActive = active },
                    onTrainFullScreenModeChange = { open -> trainOverlayOpen = open },
                    overviewModel = overviewModel,
                    searchModel = searchModel,
                    profileModel = profileModel,
                    onAddMeasure = onAddMeasure,
                    onProfileSectionOpenChange = { open -> profileOverlayOpen = open },
                    appUpdateState = appUpdateState,
                    appUpdateActions = appUpdateActions,
                )
                }
                }
            }
        }

    }
}

@Composable
private fun MainTabPage(
    tab: AppTab,
    state: LiftAppState,
    onOpenTrain: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenProgressSessions: () -> Unit,
    onOpenProgressTime: () -> Unit,
    onOpenProgressStreak: () -> Unit,
    onOpenProgressVolume: () -> Unit,
    onOpenWeek: () -> Unit,
    onCreateRoutine: () -> Unit,
    onCreateExercise: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    activeSessionVisible: Boolean,
    activeSessionRoutineId: String?,
    activeSessionPaused: Boolean,
    onTrainSearchModeChange: (Boolean) -> Unit,
    onTrainFullScreenModeChange: (Boolean) -> Unit,
    overviewModel: MainOverviewViewModel,
    searchModel: ExerciseSearchViewModel,
    profileModel: ProfileViewModel,
    onAddMeasure: () -> Unit,
    onProfileSectionOpenChange: (Boolean) -> Unit,
    appUpdateState: AppUpdateUiState,
    appUpdateActions: AppUpdateActions,
) {
    val contentClearance = BottomNavClearance + (if (tab == AppTab.ENTRENAR) 76.dp else 0.dp) +
        if (activeSessionVisible) 70.dp else 0.dp
    when (tab) {
        AppTab.HOY -> TodayScreen(
            model = overviewModel,
            contentBottomPadding = contentClearance,
            activeSessionRoutineId = activeSessionRoutineId,
            activeSessionPaused = activeSessionPaused,
            onOpenTrain = onOpenTrain,
            onCreateRoutine = onCreateRoutine,
            onStartRoutine = onStartRoutine,
            onOpenProgress = onOpenProgress,
            onOpenProgressSessions = onOpenProgressSessions,
            onOpenProgressTime = onOpenProgressTime,
            onOpenProgressStreak = onOpenProgressStreak,
            onOpenProgressVolume = onOpenProgressVolume,
            onOpenWeek = onOpenWeek,
        )

        AppTab.ENTRENAR -> TrainScreen(
            state = state,
            overviewModel = overviewModel,
            searchModel = searchModel,
            contentBottomPadding = contentClearance,
            onCreateRoutine = onCreateRoutine,
            onCreateExercise = onCreateExercise,
            onStartRoutine = onStartRoutine,
            onOpenExerciseLibrary = onOpenExerciseLibrary,
            onOpenSessionHistory = onOpenProgressSessions,
            onOpenRoutine = onOpenRoutine,
            onToggleRoutine = onToggleRoutine,
            activeSessionVisible = activeSessionVisible,
            activeSessionRoutineId = activeSessionRoutineId,
            onSearchModeChange = onTrainSearchModeChange,
            onFullScreenModeChange = onTrainFullScreenModeChange,
        )

        AppTab.PERFIL -> ProfileScreen(
            model = profileModel,
            contentBottomPadding = contentClearance,
            onAddMeasure = onAddMeasure,
            appUpdateState = appUpdateState,
            appUpdateActions = appUpdateActions,
            onSectionOpenChange = onProfileSectionOpenChange,
        )
    }
}

private data class PagerDragSnapshot(
    val isScrolling: Boolean,
    val settledPage: Int,
    val currentPage: Int,
    val offsetFraction: Float,
    val targetPage: Int,
)

private fun PagerDragSnapshot.visiblePage(pageCount: Int): Int {
    val dragPosition = currentPage + offsetFraction
    val positionTarget = when {
        dragPosition > settledPage + ManualSwipeSelectionThreshold -> settledPage + 1
        dragPosition < settledPage - ManualSwipeSelectionThreshold -> settledPage - 1
        else -> settledPage
    }.coerceIn(0, pageCount - 1)

    return when {
        positionTarget != settledPage -> positionTarget
        targetPage != settledPage -> targetPage.coerceIn(0, pageCount - 1)
        else -> positionTarget
    }
}

private fun PagerDragSnapshot.position(pageCount: Int): Float {
    return (currentPage + offsetFraction).coerceIn(0f, (pageCount - 1).toFloat())
}

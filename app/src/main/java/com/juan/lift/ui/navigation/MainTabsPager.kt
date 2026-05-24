package com.juan.lift.ui.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.LiftProfile
import com.juan.lift.ui.screens.profile.ProfileScreen
import com.juan.lift.ui.screens.today.TodayScreen
import com.juan.lift.ui.screens.train.TrainScreen
import kotlinx.coroutines.delay
import kotlin.math.abs

private const val ManualSwipeSelectionThreshold = 0.08f

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainTabsPager(
    state: LiftAppState,
    selectedRoute: String,
    onVisiblePageChanged: (String) -> Unit,
    onPageSettled: (String) -> Unit,
    onTabPositionChanged: (Float, Boolean) -> Unit,
    onCreateRoutine: () -> Unit,
    onStartWorkout: () -> Unit,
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
    onSaveProfile: (LiftProfile) -> Unit,
    onAddMeasure: () -> Unit,
    onDeleteMeasure: (String) -> Unit,
    onMainOverlayChange: (Boolean) -> Unit,
) {
    val tabs = remember { AppTab.entries }
    val selectedIndex = tabs.indexOfFirst { it.route == selectedRoute }.takeIf { it >= 0 } ?: 0
    val pagerState = rememberPagerState(initialPage = selectedIndex, pageCount = { tabs.size })
    var programmaticTarget by remember { mutableIntStateOf(-1) }
    var trainSearchActive by remember { mutableStateOf(false) }
    var trainOverlayOpen by remember { mutableStateOf(false) }
    var profileOverlayOpen by remember { mutableStateOf(false) }
    var prewarmAdjacentPages by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(250)
        prewarmAdjacentPages = true
    }

    LaunchedEffect(selectedIndex, trainOverlayOpen, profileOverlayOpen) {
        val overlayOpen = when (tabs[selectedIndex]) {
            AppTab.ENTRENAR -> trainOverlayOpen
            AppTab.PERFIL -> profileOverlayOpen
            else -> false
        }
        onMainOverlayChange(overlayOpen)
    }

    DisposableEffect(Unit) {
        onDispose { onMainOverlayChange(false) }
    }

    LaunchedEffect(selectedIndex) {
        if (tabs[selectedIndex] != AppTab.ENTRENAR) {
            trainSearchActive = false
        }
        if (pagerState.currentPage != selectedIndex) {
            programmaticTarget = selectedIndex
            try {
                if (abs(pagerState.currentPage - selectedIndex) > 1) {
                    pagerState.scrollToPage(selectedIndex)
                } else {
                    pagerState.animateScrollToPage(
                        page = selectedIndex,
                        animationSpec = tween(durationMillis = 180),
                    )
                }
                onTabPositionChanged(selectedIndex.toFloat(), false)
                onPageSettled(tabs[pagerState.currentPage].route)
            } finally {
                if (programmaticTarget == selectedIndex) {
                    programmaticTarget = -1
                }
            }
        } else if (programmaticTarget != -1) {
            onTabPositionChanged(selectedIndex.toFloat(), false)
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
                    onPageSettled(tabs[pagerState.currentPage].route)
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
            onTabPositionChanged(drag.position(tabs.size), drag.isScrolling)
            if (drag.isScrolling && programmaticTarget == -1) {
                val visiblePage = drag.visiblePage(tabs.size)
                val route = tabs.getOrNull(visiblePage)?.route ?: return@collect
                onVisiblePageChanged(route)
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        beyondViewportPageCount = if (prewarmAdjacentPages) 1 else 0,
        userScrollEnabled = !trainSearchActive,
    ) { page ->
        when (tabs[page]) {
            AppTab.HOY -> TodayScreen(
                state = state,
                onOpenTrain = onOpenTrain,
                onStartWorkout = onStartWorkout,
                onOpenProgress = onOpenProgress,
                onOpenProgressSessions = onOpenProgressSessions,
                onOpenProgressTime = onOpenProgressTime,
                onOpenProgressStreak = onOpenProgressStreak,
                onOpenProgressVolume = onOpenProgressVolume,
                onOpenWeek = onOpenWeek,
            )

            AppTab.ENTRENAR -> TrainScreen(
                state = state,
                onCreateRoutine = onCreateRoutine,
                onStartWorkout = onStartWorkout,
                onStartRoutine = onStartRoutine,
                onOpenExerciseLibrary = onOpenExerciseLibrary,
                onOpenRoutine = onOpenRoutine,
                onToggleRoutine = onToggleRoutine,
                onSearchModeChange = { active -> trainSearchActive = active },
                onFullScreenModeChange = { open -> trainOverlayOpen = open },
            )

            AppTab.PERFIL -> ProfileScreen(
                state = state,
                onSaveProfile = onSaveProfile,
                onAddMeasure = onAddMeasure,
                onDeleteMeasure = onDeleteMeasure,
                onSectionOpenChange = { open -> profileOverlayOpen = open },
            )
        }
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

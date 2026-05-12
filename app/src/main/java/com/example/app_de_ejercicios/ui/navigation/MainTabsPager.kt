package com.example.app_de_ejercicios.ui.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosProfile
import com.example.app_de_ejercicios.ui.screens.profile.ProfileScreen
import com.example.app_de_ejercicios.ui.screens.today.TodayScreen
import com.example.app_de_ejercicios.ui.screens.train.TrainScreen

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainTabsPager(
    state: EthosAppState,
    selectedRoute: String,
    onPageSettled: (String) -> Unit,
    onVisiblePageChanged: (String) -> Unit,
    onCreateRoutine: () -> Unit,
    onStartWorkout: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenWeek: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onSaveProfile: (EthosProfile) -> Unit,
) {
    val tabs = remember { AppTab.entries }
    val selectedIndex = tabs.indexOfFirst { it.route == selectedRoute }.takeIf { it >= 0 } ?: 0
    val pagerState = rememberPagerState(initialPage = selectedIndex, pageCount = { tabs.size })

    LaunchedEffect(selectedIndex) {
        if (!pagerState.isScrollInProgress && pagerState.currentPage != selectedIndex) {
            pagerState.animateScrollToPage(selectedIndex)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            onVisiblePageChanged(tabs[page].route)
        }
    }

    LaunchedEffect(pagerState) {
        var wasScrolling = false
        snapshotFlow { pagerState.isScrollInProgress }.collect { isDragging ->
            if (isDragging) {
                wasScrolling = true
            } else if (wasScrolling) {
                wasScrolling = false
                onPageSettled(tabs[pagerState.currentPage].route)
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        beyondViewportPageCount = 0,
    ) { page ->
        when (tabs[page]) {
            AppTab.HOY -> TodayScreen(
                state = state,
                onCreateRoutine = onCreateRoutine,
                onStartWorkout = onStartWorkout,
                onOpenProgress = onOpenProgress,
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
            )

            AppTab.PERFIL -> ProfileScreen(
                state = state,
                onSaveProfile = onSaveProfile,
            )
        }
    }
}

package com.juan.lift.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan.lift.data.*
import com.juan.lift.domain.routines.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.time.LocalDate

data class TodayUiState(
    val today: LocalDate,
    val name: String,
    val routine: SavedRoutine?,
    val running: Boolean,
    val hasSavedRoutines: Boolean,
    val recoveryDay: Boolean,
    val completedToday: Boolean,
    val week: List<WeekDayStatus>,
    val progress: ProgressSummary,
    val trackedExerciseCount: Int,
)

fun todayUiState(state: LiftAppState, date: LocalDate, runningId: String?): TodayUiState {
    val running = runningId?.let(state::routineForSession)
    val routine = running ?: state.routineForDate(date)
    return TodayUiState(date, state.profile.name, routine, running != null, state.routines.isNotEmpty(),
        routine == null && state.routines.any { it.isActiveOn(date) },
        routine != null && state.sessions.any { it.routineId == routine.id && it.date == date.toString() },
        weeklyTrainingStatus(state, date), progressSummary(state, date),
        state.sessions.asSequence().flatMap { it.exerciseLogs.asSequence() }.filter { it.completedSetCount() > 0 }
            .map { it.exerciseId }.distinct().count())
}

data class MainOverviewUiState(val today: TodayUiState, val routines: RoutineSectionState, val recentSessions: List<WorkoutSession>)

/** Read models shared by the main tabs, independent of the session's elapsed-time ticks. */
class MainOverviewViewModel(
    repository: LiftRepository,
    sessions: ActiveSessionRepository,
    dates: StateFlow<LocalDate>,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private fun project(state: LiftAppState, date: LocalDate, running: String?) = MainOverviewUiState(
        todayUiState(state, date, running), routineSectionState(state, date), state.sessions.takeLast(3).reversed())
    private val inputs = repository.state.map { state ->
        LiftAppState(profile = LiftProfile(name = state.profile.name), routines = state.routines,
            sessions = state.sessions, activeRoutineId = state.activeRoutineId)
    }.distinctUntilChanged()
    val uiState = combine(inputs, dates, sessions.state.map { it.snapshot?.routineId }.distinctUntilChanged()) { state, date, running ->
        project(state, date, running)
    }.flowOn(dispatcher).stateIn(CoroutineScope(viewModelScope.coroutineContext + dispatcher), SharingStarted.WhileSubscribed(5_000),
        project(repository.state.value, dates.value, sessions.current().snapshot?.routineId))
}

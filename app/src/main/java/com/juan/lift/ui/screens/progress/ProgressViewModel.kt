package com.juan.lift.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan.lift.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.time.LocalDate

data class ProgressUiState(
    val today: LocalDate,
    val summary: ProgressSummary,
    val notebook: ProgressNotebookData,
    val sessions: List<WorkoutSession>,
    val truth: DataTruthStats,
    val period: SessionPeriodStats,
    val weekMinutes: List<Pair<LocalDate, Int>>,
    val weeks: List<WeeklyStreakRow>,
    val catalog: ExerciseCatalogSnapshot,
    val exerciseRows: List<ExerciseVolumeRow>,
)

fun progressUiState(state: LiftAppState, date: LocalDate): ProgressUiState {
    val catalog = exerciseCatalogSnapshot(state.customExercises)
    val monday = date.minusDays((date.dayOfWeek.value - 1).toLong())
    val minutesByDate = state.sessions.groupBy { it.date.toIsoDateOrNull() }.mapValues { (_, sessions) -> sessions.sumOf { it.actualMinutes() } }
    return ProgressUiState(date, progressSummary(state, date), progressNotebookData(state.sessions, date), sessionsMostRecentFirst(state.sessions),
        dataTruthStats(state.sessions), sessionPeriodStats(state.sessions, date),
        (0..6).map { monday.plusDays(it.toLong()).let { day -> day to (minutesByDate[day] ?: 0) } },
        weeklyStreakRows(state, date, weeks = 10), catalog, exerciseVolumeRows(state, catalog))
}

/** All progress destinations consume the same projection and calendar source. */
class ProgressViewModel(repository: LiftRepository, dates: StateFlow<LocalDate>, dispatcher: CoroutineDispatcher = Dispatchers.Default) : ViewModel() {
    val uiState = combine(repository.state.map { it.sessions to it.customExercises }.distinctUntilChanged(), dates) { data, date ->
        progressUiState(LiftAppState(sessions = data.first, customExercises = data.second), date)
    }.flowOn(dispatcher).stateIn(CoroutineScope(viewModelScope.coroutineContext + dispatcher), SharingStarted.WhileSubscribed(5_000), progressUiState(repository.state.value, dates.value))
}

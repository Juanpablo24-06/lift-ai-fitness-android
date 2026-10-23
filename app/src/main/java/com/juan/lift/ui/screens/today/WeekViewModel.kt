package com.juan.lift.ui.screens.today

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan.lift.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.time.LocalDate

data class WeekUiState(
    val today: LocalDate,
    val offset: Int,
    val week: List<WeekDayStatus>,
    val selectedDay: WeekDayStatus,
    val selectedSessions: List<WorkoutSession>,
    val selectedRoutines: List<SavedRoutine>,
    val routinesById: Map<String, SavedRoutine>,
    val sessionsByDate: Map<String, List<WorkoutSession>>,
) {
    val planned = week.count { it.planned }
    val completed = week.count { it.trainingState(today) == WeekDayTrainingState.DONE }
    val extra = week.count { it.trainingState(today) == WeekDayTrainingState.EXTRA }
}

class WeekViewModel(
    repository: LiftRepository,
    private val dates: StateFlow<LocalDate>,
    private val savedState: SavedStateHandle,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val offset = savedState.getStateFlow("weekOffset", 0)
    private val selectedDate = savedState.getStateFlow("selectedDate", dates.value.toString())
    private fun project(state: LiftAppState, today: LocalDate, offset: Int, selected: String): WeekUiState {
        val week = weeklyTrainingStatus(state, today.plusWeeks(offset.toLong()))
        val day = week.find { it.date.toString() == selected } ?: if (offset == 0) week.first { it.date == today } else week.first()
        val routines = state.routines.associateBy { it.id }
        return WeekUiState(today, offset, week, day, state.sessions.filter { it.date == day.date.toString() },
            day.plannedRoutineIds.mapNotNull(routines::get), routines, state.sessions.groupBy { it.date })
    }
    val uiState = combine(repository.state.map { it.routines to it.sessions }.distinctUntilChanged(), dates, offset, selectedDate) { data, today, offset, selected ->
        project(LiftAppState(routines = data.first, sessions = data.second), today, offset, selected)
    }.flowOn(dispatcher).stateIn(CoroutineScope(viewModelScope.coroutineContext + dispatcher), SharingStarted.WhileSubscribed(5_000),
        project(repository.state.value, dates.value, offset.value, selectedDate.value))
    fun moveWeek(delta: Int) {
        val next = (offset.value + delta).coerceIn(-260, 260)
        savedState["weekOffset"] = next
        val date = dates.value.plusWeeks(next.toLong())
        savedState["selectedDate"] = (if (next == 0) dates.value else date.minusDays((date.dayOfWeek.value - 1).toLong())).toString()
    }
    fun selectDay(date: LocalDate) { savedState["selectedDate"] = date.toString() }
}

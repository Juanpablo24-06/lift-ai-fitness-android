package com.juan.lift.domain.routines

import com.juan.lift.data.*
import java.time.LocalDate

data class RoutineSectionState(
    val today: LocalDate,
    val orderedRoutines: List<SavedRoutine>,
    val activeCount: Int,
    val recommendedRoutineId: String?,
)

enum class RoutineStatus {
    ACTIVE,
    PAUSED,
    FUTURE,
    EXPIRED,
    NO_DAYS,
}

fun SavedRoutine.routineStatus(today: LocalDate): RoutineStatus = when {
    !hasTrainingDays -> RoutineStatus.NO_DAYS
    !isEnabled -> RoutineStatus.PAUSED
    startDate.toIsoDateOrNull()?.isAfter(today) == true -> RoutineStatus.FUTURE
    endDate.toIsoDateOrNull()?.isBefore(today) == true -> RoutineStatus.EXPIRED
    else -> RoutineStatus.ACTIVE
}

fun routineSectionState(state: LiftAppState, today: LocalDate): RoutineSectionState {
    val recommendedRoutineId = state.activeRoutineId
        ?.takeIf { id -> state.routines.any { it.id == id && it.exercises.isNotEmpty() && it.routineStatus(today) == RoutineStatus.ACTIVE } }
        ?: state.routines
            .asSequence()
            .filter { it.exercises.isNotEmpty() && it.routineStatus(today) == RoutineStatus.ACTIVE && today.dayOfWeek.value in it.trainingDays }
            .sortedBy { it.name.lowercase() }
            .map { it.id }
            .firstOrNull()
        ?: state.routines
            .asSequence()
            .filter { it.exercises.isNotEmpty() && it.routineStatus(today) == RoutineStatus.ACTIVE }
            .sortedBy { it.name.lowercase() }
            .map { it.id }
            .firstOrNull()
    val orderedRoutines = state.routines.sortedWith(
        compareBy<SavedRoutine> {
            if (it.id == recommendedRoutineId) -1 else routineSortRank(it, today)
        }.thenBy { it.name.lowercase() },
    )
    return RoutineSectionState(
        today = today,
        orderedRoutines = orderedRoutines,
        activeCount = state.routines.count { it.exercises.isNotEmpty() && it.routineStatus(today) == RoutineStatus.ACTIVE },
        recommendedRoutineId = recommendedRoutineId,
    )
}

private fun routineSortRank(routine: SavedRoutine, today: LocalDate): Int = when {
    routine.exercises.isEmpty() -> 5
    routine.routineStatus(today) == RoutineStatus.ACTIVE && today.dayOfWeek.value in routine.trainingDays -> 0
    routine.routineStatus(today) == RoutineStatus.ACTIVE -> 1
    routine.routineStatus(today) == RoutineStatus.FUTURE -> 2
    routine.routineStatus(today) == RoutineStatus.EXPIRED -> 3
    routine.routineStatus(today) == RoutineStatus.PAUSED -> 4
    else -> 5
}

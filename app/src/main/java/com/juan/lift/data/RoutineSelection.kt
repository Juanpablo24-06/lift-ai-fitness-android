package com.juan.lift.data

import java.time.LocalDate

/** Chooses the plan that actually belongs to [date], preserving the user's primary plan when possible. */
fun LiftAppState.routineForDate(date: LocalDate): SavedRoutine? {
    val planned = routines.filter { routine ->
        routine.exercises.isNotEmpty() &&
            routine.isActiveOn(date) &&
            date.dayOfWeek.value in routine.trainingDays
    }
    return planned.firstOrNull { it.id == activeRoutineId } ?: planned.firstOrNull()
}

/** Keeps an in-progress workout bound to its original routine instead of today's recommendation. */
fun LiftAppState.routineForSession(persistedRoutineId: String?): SavedRoutine? =
    if (persistedRoutineId != null) {
        routines.firstOrNull { it.id == persistedRoutineId }
    } else {
        activeRoutine
    }

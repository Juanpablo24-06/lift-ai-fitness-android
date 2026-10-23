package com.juan.lift.domain.session

import com.juan.lift.data.*
import java.time.LocalDate

/** Shared completion path for the active screen and minimized player. */
class FinishWorkoutSession(
    private val sessions: ActiveSessionRepository,
    private val history: LiftRepository,
    private val clock: () -> Long = System::currentTimeMillis,
    private val date: () -> String = { LocalDate.now().toString() },
) {
    suspend operator fun invoke(expected: ActiveWorkoutSessionSnapshot): WorkoutSession? {
        var saved: WorkoutSession? = null
        val completed = sessions.complete(expected) { latest ->
            val state = history.state.value
            val routine = state.routines.firstOrNull { it.id == latest.routineId } ?: error("Routine unavailable")
            val record = buildWorkoutSessionFromSnapshot(
                snapshot = latest, routine = routine, catalog = exerciseCatalogSnapshot(state.customExercises),
                date = date(), nowMillis = clock(),
            ).copy(id = "workout-${latest.routineId}-${latest.startedAtMillis}")
            history.saveSessionDurably(record)
            saved = record
        }
        return saved.takeIf { completed }
    }
}

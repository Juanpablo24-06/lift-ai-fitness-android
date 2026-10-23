package com.juan.lift.ui.navigation

import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.WorkoutSetKey
import com.juan.lift.data.effectiveSetPlans
import com.juan.lift.data.SavedExercise
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** UI selection is pinned while its real detail exits; it never owns the workout. */
internal class SessionExerciseDetailState {
    var opened by mutableStateOf<SavedExercise?>(null)
        private set
    var rendered by mutableStateOf<SavedExercise?>(null)
        private set
    val isPresent: Boolean get() = rendered != null
    private val mountedOwners = mutableSetOf<Any>()

    fun open(exercise: SavedExercise) {
        rendered = exercise
        opened = exercise
    }

    fun mount(owner: Any) { mountedOwners += owner }

    fun close() {
        opened = null
        // An opening cancelled before composition has no exit callback to await.
        if (mountedOwners.isEmpty()) rendered = null
    }

    fun release(owner: Any) {
        if (mountedOwners.remove(owner) && mountedOwners.isEmpty() && opened == null) rendered = null
    }
}

/** Resolve against the live session order, with a template fallback for older snapshots. */
internal fun sessionMiniPlayerExerciseId(
    snapshot: ActiveWorkoutSessionSnapshot,
    template: List<RoutineExercise>,
    hasExercise: (String) -> Boolean = { true },
): String? {
    val items = snapshot.exercisesOr(template)
    fun valid(key: WorkoutSetKey): Boolean = items.getOrNull(key.exerciseIndex)?.let {
        (it.setPlans.isNotEmpty() || it.sets > 0) && key.setIndex in it.effectiveSetPlans().indices && hasExercise(it.exerciseId)
    } == true
    val key = snapshot.activeTimedSetId?.takeIf(::valid)
        ?: snapshot.expandedSet?.takeIf(::valid)
        ?: snapshot.drafts.entries.asSequence()
            .filter { !it.value.completed && valid(it.key) }
            .map { it.key }
            .minWithOrNull(compareBy({ it.exerciseIndex }, { it.setIndex }))
    return key?.let { items[it.exerciseIndex].exerciseId }
}

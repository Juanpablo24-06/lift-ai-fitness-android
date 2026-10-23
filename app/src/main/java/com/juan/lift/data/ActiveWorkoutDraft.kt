package com.juan.lift.data

data class WorkoutSetKey(
    val exerciseIndex: Int,
    val setIndex: Int,
)

data class WorkoutSetDraft(
    val repetitions: String = "",
    val durationSeconds: String = "",
    val weight: String = "",
    val assistance: String = "",
    val distance: String = "",
    val completed: Boolean = false,
)

/**
 * Mutable-in-session state. The routine remains the source template; this
 * value contains the temporary exercise order and set edits made while the
 * workout is running.
 */
data class ActiveWorkoutDraft(
    val exercises: List<RoutineExercise>,
    val drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    val notes: Map<Int, String>,
    val expandedSet: WorkoutSetKey? = null,
) {
    fun moveExercise(fromIndex: Int, toIndex: Int): ActiveWorkoutDraft {
        if (fromIndex !in exercises.indices || toIndex !in exercises.indices || fromIndex == toIndex) return this
        val order = exercises.indices.toMutableList().apply {
            val moved = removeAt(fromIndex)
            add(toIndex, moved)
        }
        return copy(
            exercises = order.map(exercises::get),
            drafts = remapExerciseIndices(drafts, order),
            notes = remapExerciseNotes(notes, order),
            expandedSet = expandedSet?.let { key ->
                key.copy(exerciseIndex = order.indexOf(key.exerciseIndex))
            },
        )
    }

    fun removeExercise(index: Int): ActiveWorkoutDraft {
        // A session must always retain at least one exercise. The UI may still
        // offer the destructive gesture, but the domain mutation is a no-op.
        if (exercises.size <= 1 || index !in exercises.indices) return this
        val oldToNew = exercises.indices.associateWith { oldIndex ->
            when {
                oldIndex == index -> null
                oldIndex < index -> oldIndex
                else -> oldIndex - 1
            }
        }
        return copy(
            exercises = exercises.toMutableList().apply { removeAt(index) },
            drafts = remapExerciseIndices(drafts, oldToNew),
            notes = notes.mapNotNull { (oldIndex, value) -> oldToNew[oldIndex]?.let { it to value } }.toMap(),
            expandedSet = expandedSet?.let { key ->
                oldToNew[key.exerciseIndex]?.let { key.copy(exerciseIndex = it) }
            },
        )
    }

    fun addSet(exerciseIndex: Int, exercise: SavedExercise?): ActiveWorkoutDraft {
        val item = exercises.getOrNull(exerciseIndex) ?: return this
        val plans = item.effectiveSetPlans()
        val lastPlan = plans.lastOrNull() ?: RoutineSetPlan(restSeconds = item.restSeconds)
        val updatedItem = item.withRoutineSetPlans(plans + lastPlan.copy(setNumber = plans.size + 1))
        val newKey = WorkoutSetKey(exerciseIndex, plans.size)
        val newDraft = initialDraftForPlan(exercise, updatedItem.effectiveSetPlans().last())
        return copy(
            exercises = exercises.toMutableList().apply { set(exerciseIndex, updatedItem) },
            drafts = drafts + (newKey to newDraft),
        )
    }

    /**
     * Moves one set within an exercise while keeping its plan, draft values,
     * completion state, and expanded-row selection attached to that set.
     */
    fun moveSet(exerciseIndex: Int, fromIndex: Int, toIndex: Int): ActiveWorkoutDraft {
        val item = exercises.getOrNull(exerciseIndex) ?: return this
        val plans = item.effectiveSetPlans()
        if (fromIndex !in plans.indices || toIndex !in plans.indices || fromIndex == toIndex) return this

        val order = plans.indices.toMutableList().apply {
            val moved = removeAt(fromIndex)
            add(toIndex, moved)
        }
        val updatedItem = item.withMovedRoutineSetPlan(fromIndex, toIndex)
        val updatedDrafts = drafts.map { (key, value) ->
            if (key.exerciseIndex != exerciseIndex) {
                key to value
            } else {
                val newSetIndex = order.indexOf(key.setIndex)
                if (newSetIndex >= 0) key.copy(setIndex = newSetIndex) to value else key to value
            }
        }.toMap()
        val updatedExpanded = expandedSet?.let { key ->
            if (key.exerciseIndex != exerciseIndex) {
                key
            } else {
                val newSetIndex = order.indexOf(key.setIndex)
                if (newSetIndex >= 0) key.copy(setIndex = newSetIndex) else key
            }
        }
        return copy(
            exercises = exercises.toMutableList().apply { set(exerciseIndex, updatedItem) },
            drafts = updatedDrafts,
            expandedSet = updatedExpanded,
        )
    }

    fun removeSet(exerciseIndex: Int, setIndex: Int): ActiveWorkoutDraft {
        val item = exercises.getOrNull(exerciseIndex) ?: return this
        val plans = item.effectiveSetPlans()
        if (plans.size <= 1 || setIndex !in plans.indices) return this
        val updatedItem = item.withRoutineSetPlans(plans.toMutableList().apply { removeAt(setIndex) })
        val updatedDrafts = drafts.mapNotNull { (key, value) ->
            when {
                key.exerciseIndex != exerciseIndex -> key to value
                key.setIndex == setIndex -> null
                key.setIndex > setIndex -> key.copy(setIndex = key.setIndex - 1) to value
                else -> key to value
            }
        }.toMap()
        val updatedExpanded = expandedSet?.let { key ->
            when {
                key.exerciseIndex != exerciseIndex -> key
                key.setIndex == setIndex -> null
                key.setIndex > setIndex -> key.copy(setIndex = key.setIndex - 1)
                else -> key
            }
        }
        return copy(exercises = exercises.toMutableList().apply { set(exerciseIndex, updatedItem) }, drafts = updatedDrafts, expandedSet = updatedExpanded)
    }
}

data class WorkoutDraftReindexResult(
    val drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    val notes: Map<Int, String>,
    val expandedSet: WorkoutSetKey?,
)

/** Reindexes all index-based state after moving one exercise. */
fun reindexAfterExerciseMove(
    exerciseCount: Int,
    fromIndex: Int,
    toIndex: Int,
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    notes: Map<Int, String>,
    expandedSet: WorkoutSetKey?,
): WorkoutDraftReindexResult {
    if (fromIndex !in 0 until exerciseCount || toIndex !in 0 until exerciseCount || fromIndex == toIndex) {
        return WorkoutDraftReindexResult(drafts, notes, expandedSet)
    }
    val order = (0 until exerciseCount).toMutableList().apply {
        val moved = removeAt(fromIndex)
        add(toIndex, moved)
    }
    return WorkoutDraftReindexResult(
        drafts = remapExerciseIndices(drafts, order),
        notes = remapExerciseNotes(notes, order),
        expandedSet = expandedSet?.let { key -> key.copy(exerciseIndex = order.indexOf(key.exerciseIndex)) },
    )
}

private fun remapExerciseIndices(
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    newIndexToOldIndex: List<Int>,
): Map<WorkoutSetKey, WorkoutSetDraft> = drafts.mapNotNull { (key, value) ->
    val newIndex = newIndexToOldIndex.indexOf(key.exerciseIndex)
    newIndex.takeIf { it >= 0 }?.let { WorkoutSetKey(it, key.setIndex) to value }
}.toMap()

private fun remapExerciseIndices(
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    oldToNewIndex: Map<Int, Int?>,
): Map<WorkoutSetKey, WorkoutSetDraft> = drafts.mapNotNull { (key, value) ->
    oldToNewIndex[key.exerciseIndex]?.let { WorkoutSetKey(it, key.setIndex) to value }
}.toMap()

private fun remapExerciseNotes(notes: Map<Int, String>, newIndexToOldIndex: List<Int>): Map<Int, String> =
    notes.mapNotNull { (oldIndex, value) ->
        newIndexToOldIndex.indexOf(oldIndex).takeIf { it >= 0 }?.let { it to value }
    }.toMap()

private fun initialDraftForPlan(exercise: SavedExercise?, plan: RoutineSetPlan): WorkoutSetDraft {
    val fields = fieldsForTrackingMode(exercise?.trackingMode ?: TrackingMode.BODYWEIGHT_REPS)
    return WorkoutSetDraft(
        repetitions = plan.reps.takeIf { fields.repetitions }.orEmpty(),
        durationSeconds = plan.durationSeconds.takeIf { fields.duration }?.coerceAtLeast(1)?.toString().orEmpty(),
        weight = plan.weightText.takeIf { fields.weight }.orEmpty(),
        assistance = plan.weightText.takeIf { fields.assistance }.orEmpty(),
        distance = plan.distanceText.takeIf { fields.distance }.orEmpty(),
    )
}

fun initialWorkoutSetDrafts(
    items: List<RoutineExercise>,
    catalog: ExerciseCatalogSnapshot,
): Map<WorkoutSetKey, WorkoutSetDraft> = buildMap {
    items.forEachIndexed { exerciseIndex, item ->
        val exercise = catalog.find(item.exerciseId)
        val fields = fieldsForTrackingMode(exercise?.trackingMode ?: TrackingMode.BODYWEIGHT_REPS)
        item.effectiveSetPlans().forEachIndexed { setIndex, plan ->
            put(
                WorkoutSetKey(exerciseIndex, setIndex),
                WorkoutSetDraft(
                    repetitions = if (fields.repetitions) {
                        plan.reps.ifBlank { item.reps.ifBlank { "12" } }
                    } else {
                        ""
                    },
                    durationSeconds = if (fields.duration) plan.durationSeconds.coerceAtLeast(1).toString() else "",
                    weight = if (fields.weight) plan.weightText else "",
                    assistance = if (fields.assistance) plan.weightText else "",
                    distance = if (fields.distance) plan.distanceText else "",
                ),
            )
        }
    }
}

fun nextIncompleteWorkoutSet(
    items: List<RoutineExercise>,
    catalog: ExerciseCatalogSnapshot,
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
): WorkoutSetKey? {
    items.forEachIndexed { exerciseIndex, item ->
        if (catalog.find(item.exerciseId) == null) return@forEachIndexed
        item.effectiveSetPlans().indices.forEach { setIndex ->
            val key = WorkoutSetKey(exerciseIndex, setIndex)
            if (drafts[key]?.completed != true) return key
        }
    }
    return null
}

fun buildWorkoutExerciseLogs(
    items: List<RoutineExercise>,
    catalog: ExerciseCatalogSnapshot,
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    notes: Map<Int, String>,
): List<WorkoutExerciseLog> = items.mapIndexedNotNull { exerciseIndex, item ->
    val exercise = catalog.find(item.exerciseId)
    val fields = fieldsForTrackingMode(exercise?.trackingMode ?: TrackingMode.BODYWEIGHT_REPS)
    val setLogs = item.effectiveSetPlans().mapIndexedNotNull { setIndex, plan ->
        val draft = drafts[WorkoutSetKey(exerciseIndex, setIndex)] ?: return@mapIndexedNotNull null
        if (!draft.completed) return@mapIndexedNotNull null
        WorkoutSetLog(
            setNumber = setIndex + 1,
            repsCompleted = if (fields.repetitions) draft.repetitions.toIntOrNull() ?: 0 else 0,
            durationSeconds = if (fields.duration) draft.durationSeconds.toIntOrNull() ?: plan.durationSeconds else 0,
            weightText = when {
                fields.assistance -> draft.assistance
                fields.weight -> draft.weight
                else -> ""
            },
            distanceText = if (fields.distance) draft.distance else "",
            restSeconds = plan.restSeconds,
        )
    }
    val note = notes[exerciseIndex].orEmpty().trim()
    if (setLogs.isEmpty() && note.isBlank()) return@mapIndexedNotNull null
    WorkoutExerciseLog(
        exerciseId = item.exerciseId,
        section = item.section,
        setsCompleted = setLogs.size,
        repsCompleted = setLogs.sumOf { it.repsCompleted },
        durationSeconds = setLogs.sumOf { it.durationSeconds },
        weightText = setLogs.lastOrNull { it.weightText.isNotBlank() }?.weightText.orEmpty(),
        distanceText = setLogs.lastOrNull { it.distanceText.isNotBlank() }?.distanceText.orEmpty(),
        setLogs = setLogs,
        note = note,
    )
}

package com.juan.lift.data

private const val DEFAULT_REP_SECONDS = 4
private const val DEFAULT_SET_SECONDS = 45
private const val EXERCISE_TRANSITION_SECONDS = 15
private val routineDurationNumberRegex = Regex("\\d+")

fun estimateRoutineDurationMinutes(
    routine: SavedRoutine,
    exercises: List<SavedExercise>,
): Int {
    val byId = exercises.associateBy { it.id }
    return estimateRoutineDurationSeconds(routine) { byId[it] }
        .let { seconds -> ((seconds + 59) / 60).coerceAtLeast(1) }
}

fun estimateRoutineDurationSeconds(
    routine: SavedRoutine,
    exerciseLookup: (String) -> SavedExercise?,
): Int {
    if (routine.exercises.isEmpty()) return 0
    return routine.exercises.mapIndexed { index, item ->
        val exercise = exerciseLookup(item.exerciseId)
        val transition = if (index < routine.exercises.lastIndex) EXERCISE_TRANSITION_SECONDS else 0
        estimateRoutineExerciseSeconds(item, exercise) + transition
    }.sum()
}

fun estimateRoutineExerciseSeconds(
    item: RoutineExercise,
    exercise: SavedExercise?,
): Int {
    val plans = item.effectiveSetPlans()
    return plans.mapIndexed { index, plan ->
        val workSeconds = estimateSetWorkSeconds(plan, item, exercise)
        val restSeconds = if (index < plans.lastIndex) plan.restSeconds.coerceAtLeast(0) else 0
        workSeconds + restSeconds
    }.sum()
}

private fun estimateSetWorkSeconds(
    plan: RoutineSetPlan,
    item: RoutineExercise,
    exercise: SavedExercise?,
): Int {
    return if (exercise?.trackingMode?.let(::fieldsForTrackingMode)?.duration == true) {
        plan.durationSeconds.takeIf { it > 0 } ?: item.durationSeconds.takeIf { it > 0 } ?: DEFAULT_SET_SECONDS
    } else {
        val reps = plan.reps.firstNumberOrNull() ?: item.reps.firstNumberOrNull()
        reps?.let { (it * DEFAULT_REP_SECONDS).coerceIn(20, 120) }
            ?: item.durationSeconds.takeIf { it > 0 }
            ?: DEFAULT_SET_SECONDS
    }
}

private fun String.firstNumberOrNull(): Int? =
    routineDurationNumberRegex.find(this)?.value?.toIntOrNull()

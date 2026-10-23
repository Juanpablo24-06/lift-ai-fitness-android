package com.juan.lift.data

fun totalPlannedSetCount(items: List<RoutineExercise>): Int =
    items.sumOf { item ->
        if (item.setPlans.isEmpty() && item.sets <= 0) 0 else item.effectiveSetPlans().size
    }

fun completedLoggedSetCount(logs: List<WorkoutExerciseLog>): Int =
    logs.sumOf { it.completedSetCount() }

fun sessionCompletionFraction(
    items: List<RoutineExercise>,
    logs: List<WorkoutExerciseLog>,
): Float {
    val total = totalPlannedSetCount(items)
    if (total == 0) return 0f
    return completedLoggedSetCount(logs).toFloat().div(total).coerceIn(0f, 1f)
}

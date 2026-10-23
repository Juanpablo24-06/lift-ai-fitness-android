package com.juan.lift.data

private val defaultRepsNumberRegex = Regex("\\d+")

fun buildRoutineExercise(
    exercise: SavedExercise,
    section: RoutineExerciseSection,
): RoutineExercise {
    val plans = defaultSetPlansFor(exercise)
    return RoutineExercise(
        exerciseId = exercise.id,
        restSeconds = exercise.restSeconds,
        sets = plans.size,
        reps = plans.firstOrNull()?.reps.orEmpty(),
        durationSeconds = plans.firstOrNull()?.durationSeconds ?: exercise.durationSeconds,
        section = section,
        setPlans = plans,
    )
}

fun defaultSetPlansFor(exercise: SavedExercise): List<RoutineSetPlan> {
    val reps = normalizedDefaultReps(exercise)
    val duration = normalizedDefaultDurationSeconds(exercise)
    return (1..exercise.defaultSets.coerceAtLeast(1)).map { number ->
        RoutineSetPlan(
            setNumber = number,
            reps = reps,
            durationSeconds = duration,
            restSeconds = exercise.restSeconds,
        )
    }
}

fun normalizedDefaultReps(exercise: SavedExercise): String {
    if (!fieldsForTrackingMode(exercise.trackingMode).repetitions) return ""
    if (exercise.defaultReps.contains("rpe", ignoreCase = true)) return "12"
    val numbers = defaultRepsNumberRegex.findAll(exercise.defaultReps).mapNotNull { it.value.toIntOrNull() }.toList()
    return when {
        numbers.isEmpty() -> "12"
        exercise.defaultReps.contains('-') && numbers.size >= 2 -> numbers.last().toString()
        else -> numbers.first().toString()
    }
}

fun normalizedDefaultDurationSeconds(exercise: SavedExercise): Int =
    exercise.durationSeconds.takeIf { it > 0 }
        ?: exercise.defaultReps.durationSecondsFromText()
        ?: 45

private fun String.durationSecondsFromText(): Int? {
    val number = defaultRepsNumberRegex.find(this)?.value?.toIntOrNull() ?: return null
    return when {
        contains("min", ignoreCase = true) -> number * 60
        contains("seg", ignoreCase = true) -> number
        else -> null
    }
}

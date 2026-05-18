package com.example.app_de_ejercicios.data

fun buildWorkoutSessionFromLogs(
    routineId: String,
    date: String,
    minutes: Int,
    rawLogs: List<WorkoutExerciseLog>,
): WorkoutSession {
    val logs = rawLogs
        .groupBy { it.exerciseId to it.section }
        .map { (key, values) ->
            val setLogs = values.flatMap { it.effectiveSetLogs() }
            WorkoutExerciseLog(
                exerciseId = key.first,
                section = key.second,
                setsCompleted = setLogs.count { it.completed },
                repsCompleted = setLogs.sumOf { it.repsCompleted },
                durationSeconds = setLogs.sumOf { it.durationSeconds },
                weightText = values.lastOrNull { it.weightText.isNotBlank() }?.weightText.orEmpty(),
                setLogs = setLogs,
            )
        }
    return WorkoutSession(
        id = EthosStateCodec.newId("session"),
        routineId = routineId,
        date = date,
        minutes = minutes.coerceAtLeast(1),
        completedExercises = logs.size,
        completedSets = logs.sumOf { it.completedSetCount() },
        completedReps = logs.sumOf { it.completedRepCount() },
        exerciseLogs = logs,
    )
}

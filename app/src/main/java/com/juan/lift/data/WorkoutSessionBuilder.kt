package com.juan.lift.data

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
                distanceText = setLogs.lastOrNull { it.distanceText.isNotBlank() }?.distanceText.orEmpty(),
                setLogs = setLogs,
                note = values.map { it.note.trim() }.filter { it.isNotBlank() }.distinct().joinToString("\n"),
            )
        }
    return WorkoutSession(
        id = LiftStateCodec.newId("session"),
        routineId = routineId,
        date = date,
        minutes = minutes.coerceAtLeast(1),
        completedExercises = logs.count { it.completedSetCount() > 0 },
        completedSets = logs.sumOf { it.completedSetCount() },
        completedReps = logs.sumOf { it.completedRepCount() },
        exerciseLogs = logs,
    )
}

fun buildWorkoutSessionFromDraft(
    routineId: String,
    date: String,
    minutes: Int,
    items: List<RoutineExercise>,
    catalog: ExerciseCatalogSnapshot,
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    notes: Map<Int, String>,
): WorkoutSession = buildWorkoutSessionFromLogs(
    routineId = routineId,
    date = date,
    minutes = minutes,
    rawLogs = buildWorkoutExerciseLogs(items, catalog, drafts, notes),
)

fun buildWorkoutSessionFromSnapshot(
    snapshot: ActiveWorkoutSessionSnapshot,
    routine: SavedRoutine,
    catalog: ExerciseCatalogSnapshot,
    date: String,
    nowMillis: Long,
): WorkoutSession {
    val items = snapshot.exercisesOr(routine.exercises)
    val validDrafts = snapshot.drafts.filterKeys { key ->
        val item = items.getOrNull(key.exerciseIndex) ?: return@filterKeys false
        val plans = if (item.setPlans.isEmpty() && item.sets <= 0) emptyList() else item.effectiveSetPlans()
        catalog.find(item.exerciseId) != null && key.setIndex in plans.indices
    }
    return buildWorkoutSessionFromDraft(
        routineId = routine.id,
        date = date,
        minutes = (snapshot.sessionElapsedSecondsAt(nowMillis) / 60).coerceAtLeast(1),
        items = items,
        catalog = catalog,
        drafts = validDrafts,
        notes = snapshot.notes,
    )
}

/** Returns the last recorded value for the same exercise and set number. */
fun previousWorkoutSetDraft(
    sessions: List<WorkoutSession>,
    exerciseId: String,
    setNumber: Int,
): WorkoutSetDraft? = sessions
    .asReversed()
    .asSequence()
    .flatMap { session -> session.exerciseLogs.asReversed().asSequence() }
    .filter { log -> log.exerciseId == exerciseId }
    .flatMap { log -> log.effectiveSetLogs().asReversed().asSequence() }
    .filter { set -> set.completed }
    .firstOrNull { set -> set.setNumber == setNumber }
    ?.let { set ->
        WorkoutSetDraft(
            repetitions = set.repsCompleted.takeIf { it > 0 }?.toString().orEmpty(),
            durationSeconds = set.durationSeconds.takeIf { it > 0 }?.toString().orEmpty(),
            weight = set.weightText,
            assistance = set.weightText,
            distance = set.distanceText,
        )
    }

package com.juan.lift.data

import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class ActiveWorkoutSessionSnapshot(
    val routineId: String,
    val startedAtMillis: Long,
    val drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    val notes: Map<Int, String>,
    /** Temporary exercise order and set configuration for this session. */
    val sessionExercises: List<RoutineExercise> = emptyList(),
    val expandedSet: WorkoutSetKey? = null,
    val automaticMode: Boolean = false,
    val restRemaining: Int = 0,
    val restPaused: Boolean = false,
    val restWasRunning: Boolean = false,
    val restSource: String = "",
    val timerSeconds: Int = 0,
    val timerRunning: Boolean = false,
    val timerStarted: Boolean = false,
    val timerAlerted: Boolean = false,
    /** true = el temporizador cuenta hacia arriba (series manuales); false = cuenta regresiva. */
    val timerCountUp: Boolean = false,
    /** Explicit owner of the only count-up timer allowed in a manual session. */
    val activeTimedSetId: WorkoutSetKey? = null,
    /** Real elapsed values. RoutineSetPlan.durationSeconds remains the immutable target. */
    val timedSetElapsedSeconds: Map<WorkoutSetKey, Int> = emptyMap(),
    /** Single pause state shared by the active screen and compact session dock. */
    val sessionPaused: Boolean = false,
    /** Wall-clock instant when the current pause began; zero while running. */
    val sessionPausedAtMillis: Long = 0L,
    /** Sum of completed pause intervals, excluded from the global routine time. */
    val accumulatedPausedMillis: Long = 0L,
    val savedAtMillis: Long = System.currentTimeMillis(),
) {
    fun exercisesOr(template: List<RoutineExercise>): List<RoutineExercise> =
        sessionExercises.takeIf { it.isNotEmpty() } ?: template

    fun advancedTo(nowMillis: Long): ActiveWorkoutSessionSnapshot {
        val elapsedSeconds = ((nowMillis - savedAtMillis).coerceAtLeast(0L) / 1_000L).toInt()
        val advancedRestRemaining = if (restWasRunning && !restPaused && !sessionPaused) {
            (restRemaining - elapsedSeconds).coerceAtLeast(0)
        } else {
            restRemaining
        }
        val advancedTimerSeconds = if (timerRunning) {
            if (timerCountUp) {
                timerSeconds + elapsedSeconds
            } else {
                (timerSeconds - elapsedSeconds).coerceAtLeast(0)
            }
        } else {
            timerSeconds
        }
        val restFinished = restWasRunning && !restPaused && advancedRestRemaining == 0
        val timerFinished = !timerCountUp && timerRunning && advancedTimerSeconds == 0
        val advancedTimedSets = if (timerCountUp && timerRunning && activeTimedSetId != null) {
            timedSetElapsedSeconds + (activeTimedSetId to advancedTimerSeconds)
        } else {
            timedSetElapsedSeconds
        }
        return copy(
            restRemaining = advancedRestRemaining,
            restWasRunning = if (restFinished) false else restWasRunning,
            restPaused = if (restFinished) false else restPaused,
            restSource = if (restFinished) "" else restSource,
            timerSeconds = advancedTimerSeconds,
            timerRunning = if (timerFinished) false else timerRunning,
            timedSetElapsedSeconds = advancedTimedSets,
            savedAtMillis = nowMillis,
        )
    }

    fun sessionElapsedSecondsAt(nowMillis: Long): Int {
        val effectiveNow = if (sessionPaused && sessionPausedAtMillis > 0L) {
            sessionPausedAtMillis.coerceAtMost(nowMillis)
        } else {
            nowMillis
        }
        return ((effectiveNow - startedAtMillis - accumulatedPausedMillis)
            .coerceAtLeast(0L) / 1_000L)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
    }

    fun preview(routine: SavedRoutine): ActiveWorkoutSessionPreview {
        val items = exercisesOr(routine.exercises)
        val validDrafts = drafts.filterKeys { key ->
            val item = items.getOrNull(key.exerciseIndex) ?: return@filterKeys false
            key.setIndex in item.effectiveSetPlans().indices
        }
        return ActiveWorkoutSessionPreview(
            routineId = routine.id,
            routineName = routine.name,
            startedAtMillis = startedAtMillis,
            completedSets = validDrafts.values.count { it.completed },
            totalSets = items.sumOf { it.effectiveSetPlans().size },
        )
    }
}

data class ActiveWorkoutSessionPreview(
    val routineId: String,
    val routineName: String,
    val startedAtMillis: Long,
    val completedSets: Int,
    val totalSets: Int,
)

object ActiveWorkoutSessionCodec {
    private const val VERSION = "active-workout-v1"
    private const val SEPARATOR = '|'

    fun encode(snapshot: ActiveWorkoutSessionSnapshot): String = buildString {
        appendLine(
            listOf(
                VERSION,
                snapshot.routineId.encoded(),
                snapshot.startedAtMillis,
                snapshot.expandedSet?.exerciseIndex ?: -1,
                snapshot.expandedSet?.setIndex ?: -1,
                snapshot.automaticMode,
                snapshot.restRemaining,
                snapshot.restPaused,
                snapshot.restWasRunning,
                snapshot.restSource.encoded(),
                snapshot.timerSeconds,
                snapshot.timerRunning,
                snapshot.timerStarted,
                snapshot.timerAlerted,
                snapshot.timerCountUp,
                snapshot.savedAtMillis,
                snapshot.activeTimedSetId?.exerciseIndex ?: -1,
                snapshot.activeTimedSetId?.setIndex ?: -1,
                snapshot.sessionPaused,
                snapshot.sessionPausedAtMillis,
                snapshot.accumulatedPausedMillis,
            ).joinToString(SEPARATOR.toString()),
        )
        snapshot.sessionExercises.forEachIndexed { index, item ->
            appendLine(
                listOf(
                    "exercise",
                    index,
                    item.exerciseId.encoded(),
                    item.restSeconds,
                    item.sets,
                    item.reps.encoded(),
                    item.durationSeconds,
                    item.section.name,
                    // Preserve an explicitly empty setPlans list. Consumers
                    // use effectiveSetPlans() when they need the legacy
                    // sets/reps fallback; the snapshot itself must retain the
                    // temporary model exactly as edited in this session.
                    encodeRoutineSetPlans(item.setPlans).encoded(),
                ).joinToString(SEPARATOR.toString()),
            )
        }
        snapshot.drafts.toSortedMap(compareBy<WorkoutSetKey> { it.exerciseIndex }.thenBy { it.setIndex }).forEach { (key, draft) ->
            appendLine(
                listOf(
                    "draft",
                    key.exerciseIndex,
                    key.setIndex,
                    draft.repetitions.encoded(),
                    draft.durationSeconds.encoded(),
                    draft.weight.encoded(),
                    draft.assistance.encoded(),
                    draft.distance.encoded(),
                    draft.completed,
                ).joinToString(SEPARATOR.toString()),
            )
        }
        snapshot.notes.toSortedMap().forEach { (exerciseIndex, note) ->
            appendLine(listOf("note", exerciseIndex, note.encoded()).joinToString(SEPARATOR.toString()))
        }
        snapshot.timedSetElapsedSeconds
            .toSortedMap(compareBy<WorkoutSetKey> { it.exerciseIndex }.thenBy { it.setIndex })
            .forEach { (key, elapsedSeconds) ->
                appendLine(
                    listOf("timed-set", key.exerciseIndex, key.setIndex, elapsedSeconds.coerceAtLeast(0))
                        .joinToString(SEPARATOR.toString()),
                )
            }
    }

    fun decode(raw: String?): ActiveWorkoutSessionSnapshot? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val lines = raw.lineSequence().filter(String::isNotBlank).toList()
            val header = lines.first().split(SEPARATOR)
            require(header.getOrNull(0) == VERSION)
            val expandedExercise = header.getOrNull(3)?.toIntOrNull() ?: -1
            val expandedSetIndex = header.getOrNull(4)?.toIntOrNull() ?: -1
            val sessionExercises = mutableListOf<RoutineExercise>()
            val drafts = linkedMapOf<WorkoutSetKey, WorkoutSetDraft>()
            val notes = linkedMapOf<Int, String>()
            val timedSetElapsedSeconds = linkedMapOf<WorkoutSetKey, Int>()
            lines.drop(1).forEach { line ->
                val parts = line.split(SEPARATOR)
                when (parts.firstOrNull()) {
                    "exercise" -> {
                        val index = parts.getOrNull(1)?.toIntOrNull() ?: return@forEach
                        val legacy = RoutineExercise(
                            exerciseId = parts.getOrElse(2) { "" }.decoded(),
                            restSeconds = parts.getOrNull(3)?.toIntOrNull() ?: 60,
                            sets = parts.getOrNull(4)?.toIntOrNull() ?: 1,
                            reps = parts.getOrElse(5) { "" }.decoded(),
                            durationSeconds = parts.getOrNull(6)?.toIntOrNull() ?: 45,
                            section = runCatching {
                                RoutineExerciseSection.valueOf(parts.getOrElse(7) { RoutineExerciseSection.MAIN.name })
                            }.getOrDefault(RoutineExerciseSection.MAIN),
                        )
                        val decodedPlans = parts.getOrNull(8)?.decoded()?.let(::decodeRoutineSetPlans).orEmpty()
                        val decoded = if (decodedPlans.isEmpty()) legacy else legacy.copy(setPlans = decodedPlans)
                        while (sessionExercises.size <= index) sessionExercises += legacy
                        sessionExercises[index] = decoded
                    }
                    "draft" -> {
                        val key = WorkoutSetKey(
                            exerciseIndex = parts.getOrNull(1)?.toIntOrNull() ?: return@forEach,
                            setIndex = parts.getOrNull(2)?.toIntOrNull() ?: return@forEach,
                        )
                        drafts[key] = WorkoutSetDraft(
                            repetitions = parts.getOrElse(3) { "" }.decoded(),
                            durationSeconds = parts.getOrElse(4) { "" }.decoded(),
                            weight = parts.getOrElse(5) { "" }.decoded(),
                            assistance = parts.getOrElse(6) { "" }.decoded(),
                            distance = parts.getOrElse(7) { "" }.decoded(),
                            completed = parts.getOrElse(8) { "false" }.toBoolean(),
                        )
                    }
                    "note" -> {
                        val exerciseIndex = parts.getOrNull(1)?.toIntOrNull() ?: return@forEach
                        notes[exerciseIndex] = parts.getOrElse(2) { "" }.decoded()
                    }
                    "timed-set" -> {
                        val key = WorkoutSetKey(
                            exerciseIndex = parts.getOrNull(1)?.toIntOrNull() ?: return@forEach,
                            setIndex = parts.getOrNull(2)?.toIntOrNull() ?: return@forEach,
                        )
                        timedSetElapsedSeconds[key] =
                            parts.getOrNull(3)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    }
                }
            }
            val hasCountUpField = header.size >= 16
            val activeTimedExercise = header.getOrNull(16)?.toIntOrNull() ?: -1
            val activeTimedSetIndex = header.getOrNull(17)?.toIntOrNull() ?: -1
            val legacyCountUp = if (hasCountUpField) header.getOrElse(14) { "false" }.toBoolean() else false
            val activeTimedSetId = if (activeTimedExercise >= 0 && activeTimedSetIndex >= 0) {
                WorkoutSetKey(activeTimedExercise, activeTimedSetIndex)
            } else if (legacyCountUp) {
                if (expandedExercise >= 0 && expandedSetIndex >= 0) {
                    WorkoutSetKey(expandedExercise, expandedSetIndex)
                } else {
                    null
                }
            } else {
                null
            }
            if (legacyCountUp && activeTimedSetId != null && activeTimedSetId !in timedSetElapsedSeconds) {
                timedSetElapsedSeconds[activeTimedSetId] =
                    header.getOrNull(10)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
            }
            ActiveWorkoutSessionSnapshot(
                routineId = header.getOrElse(1) { "" }.decoded(),
                startedAtMillis = header.getOrNull(2)?.toLongOrNull() ?: return null,
                drafts = drafts,
                notes = notes,
                sessionExercises = sessionExercises,
                expandedSet = if (expandedExercise >= 0 && expandedSetIndex >= 0) {
                    WorkoutSetKey(expandedExercise, expandedSetIndex)
                } else {
                    null
                },
                automaticMode = header.getOrElse(5) { "false" }.toBoolean(),
                restRemaining = header.getOrNull(6)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                restPaused = header.getOrElse(7) { "false" }.toBoolean(),
                restWasRunning = header.getOrElse(8) { "false" }.toBoolean(),
                restSource = header.getOrElse(9) { "" }.decoded(),
                timerSeconds = header.getOrNull(10)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                timerRunning = header.getOrElse(11) { "false" }.toBoolean(),
                timerStarted = header.getOrElse(12) { "false" }.toBoolean(),
                timerAlerted = header.getOrElse(13) { "false" }.toBoolean(),
                // Campo agregado despues: los snapshots viejos no lo traen.
                timerCountUp = legacyCountUp,
                savedAtMillis = header.getOrNull(if (hasCountUpField) 15 else 14)?.toLongOrNull()
                    ?: System.currentTimeMillis(),
                activeTimedSetId = activeTimedSetId,
                timedSetElapsedSeconds = timedSetElapsedSeconds,
                sessionPaused = header.getOrElse(18) { "false" }.toBoolean(),
                sessionPausedAtMillis = header.getOrNull(19)?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
                accumulatedPausedMillis = header.getOrNull(20)?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
            )
        }.getOrNull()
    }

    private fun String.encoded(): String = URLEncoder.encode(this, StandardCharsets.UTF_8.name())
    private fun String.decoded(): String = URLDecoder.decode(this, StandardCharsets.UTF_8.name())

    private fun encodeRoutineSetPlans(plans: List<RoutineSetPlan>): String = plans.joinToString("~") { plan ->
        listOf(
            plan.setNumber,
            plan.reps.encoded(),
            plan.durationSeconds,
            plan.weightText.encoded(),
            plan.restSeconds,
            plan.distanceText.encoded(),
        ).joinToString("^")
    }

    private fun decodeRoutineSetPlans(value: String): List<RoutineSetPlan> = value
        .takeIf(String::isNotBlank)
        ?.split('~')
        .orEmpty()
        .mapNotNull { raw ->
            val parts = raw.split('^')
            parts.firstOrNull()?.toIntOrNull()?.let { setNumber ->
                RoutineSetPlan(
                    setNumber = setNumber.coerceAtLeast(1),
                    reps = parts.getOrNull(1)?.decoded().orEmpty(),
                    durationSeconds = parts.getOrNull(2)?.toIntOrNull() ?: 45,
                    weightText = parts.getOrNull(3)?.decoded().orEmpty(),
                    restSeconds = parts.getOrNull(4)?.toIntOrNull() ?: 60,
                    distanceText = parts.getOrNull(5)?.decoded().orEmpty(),
                )
            }
        }
}

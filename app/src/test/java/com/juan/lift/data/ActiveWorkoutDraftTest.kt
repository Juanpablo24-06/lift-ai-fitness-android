package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActiveWorkoutDraftTest {
    private val repetitions = exercise("reps", TrackingMode.BODYWEIGHT_REPS)
    private val weighted = exercise("weight", TrackingMode.WEIGHT_REPS)
    private val duration = exercise("duration", TrackingMode.DURATION)
    private val catalog = ExerciseCatalogSnapshot(
        baseExercises = listOf(repetitions, weighted, duration),
        customExercises = emptyList(),
    )
    private val items = listOf(
        RoutineExercise("reps", sets = 1, reps = "12"),
        RoutineExercise("weight", sets = 1, reps = "8"),
        RoutineExercise("duration", sets = 1, reps = "", durationSeconds = 40),
    )

    @Test
    fun initialDraftsKeepTrackingFieldsSeparated() {
        val drafts = initialWorkoutSetDrafts(items, catalog)

        assertEquals("12", drafts.getValue(WorkoutSetKey(0, 0)).repetitions)
        assertEquals("", drafts.getValue(WorkoutSetKey(0, 0)).durationSeconds)
        assertEquals("8", drafts.getValue(WorkoutSetKey(1, 0)).repetitions)
        assertEquals("", drafts.getValue(WorkoutSetKey(1, 0)).durationSeconds)
        assertEquals("40", drafts.getValue(WorkoutSetKey(2, 0)).durationSeconds)
        assertEquals("", drafts.getValue(WorkoutSetKey(2, 0)).repetitions)
    }

    @Test
    fun anySetCanBeCompletedWithoutFollowingOrder() {
        val drafts = initialWorkoutSetDrafts(items, catalog).toMutableMap()
        val last = WorkoutSetKey(2, 0)
        drafts[last] = drafts.getValue(last).copy(completed = true)

        assertFalse(drafts.getValue(WorkoutSetKey(0, 0)).completed)
        assertTrue(drafts.getValue(last).completed)
        assertEquals(WorkoutSetKey(0, 0), nextIncompleteWorkoutSet(items, catalog, drafts))
    }

    @Test
    fun logsPreserveNotesAndOnlyCompatibleValues() {
        val drafts = initialWorkoutSetDrafts(items, catalog).toMutableMap()
        drafts[WorkoutSetKey(1, 0)] = drafts.getValue(WorkoutSetKey(1, 0)).copy(
            completed = true,
            repetitions = "9",
            weight = "22.5",
        )

        val logs = buildWorkoutExerciseLogs(items, catalog, drafts, mapOf(1 to "Subir peso la próxima vez"))

        assertEquals(1, logs.size)
        assertEquals(9, logs.single().repsCompleted)
        assertEquals("22.5", logs.single().weightText)
        assertEquals(0, logs.single().durationSeconds)
        assertEquals("Subir peso la próxima vez", logs.single().note)
        assertNull(nextIncompleteWorkoutSet(emptyList(), catalog, emptyMap()))
    }

    private fun exercise(id: String, mode: TrackingMode) = SavedExercise(
        id = id,
        name = id,
        type = "Fuerza",
        mainMuscle = "General",
        equipment = "Ninguno",
        registerMethod = mode.name,
        restSeconds = 45,
        trackingMode = mode,
    )
}

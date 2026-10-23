package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkoutSessionBuilderTest {
    @Test
    fun previousSetUsesMostRecentMatchingSessionAndSet() {
        val older = session("old", "10", "20")
        val newer = session("new", "8", "22.5")

        val previous = previousWorkoutSetDraft(listOf(older, newer), "press", 1)

        assertEquals("8", previous?.repetitions)
        assertEquals("22.5", previous?.weight)
    }

    @Test
    fun previousSetDoesNotBorrowAnotherExerciseOrSet() {
        val source = WorkoutSession(
            id = "session",
            routineId = "routine",
            date = "2026-09-05",
            minutes = 10,
            completedExercises = 1,
            exerciseLogs = listOf(
                WorkoutExerciseLog(
                    exerciseId = "other",
                    setLogs = listOf(WorkoutSetLog(setNumber = 1, repsCompleted = 12)),
                ),
            ),
        )

        assertNull(previousWorkoutSetDraft(listOf(source), "press", 1))
        assertNull(previousWorkoutSetDraft(listOf(source), "other", 2))
    }

    @Test
    fun snapshotFinishUsesTemporaryOrderValuesAndElapsedSessionTime() {
        val exercise = SavedExercise(
            id = "press",
            name = "Press",
            type = "Fuerza",
            mainMuscle = "Pecho",
            equipment = "Mancuernas",
            registerMethod = "Peso y repeticiones",
            restSeconds = 60,
            trackingMode = TrackingMode.WEIGHT_REPS,
        )
        val movedItem = RoutineExercise(
            exerciseId = exercise.id,
            setPlans = listOf(RoutineSetPlan(setNumber = 1, reps = "8", weightText = "24")),
        )
        val routine = SavedRoutine(
            id = "routine",
            name = "Rutina",
            objective = "",
            level = "",
            daysPerWeek = 1,
            durationMinutes = 30,
            trainingDays = setOf(1),
            suggestedTime = "",
            exercises = listOf(RoutineExercise(exercise.id)),
            restSeconds = 60,
        )
        val snapshot = ActiveWorkoutSessionSnapshot(
            routineId = routine.id,
            startedAtMillis = 1_000L,
            drafts = mapOf(
                WorkoutSetKey(0, 0) to WorkoutSetDraft(repetitions = "8", weight = "24", completed = true),
            ),
            notes = mapOf(0 to "Sin dolor"),
            sessionExercises = listOf(movedItem),
            accumulatedPausedMillis = 60_000L,
            savedAtMillis = 1_000L,
        )

        val result = buildWorkoutSessionFromSnapshot(
            snapshot = snapshot,
            routine = routine,
            catalog = exerciseCatalogSnapshot(listOf(exercise)),
            date = "2026-09-16",
            nowMillis = 181_000L,
        )

        assertEquals(2, result.minutes)
        assertEquals(1, result.completedSets)
        assertEquals("24", result.exerciseLogs.single().weightText)
        assertEquals("Sin dolor", result.exerciseLogs.single().note)
    }

    private fun session(id: String, reps: String, weight: String) = WorkoutSession(
        id = id,
        routineId = "routine",
        date = "2026-09-05",
        minutes = 10,
        completedExercises = 1,
        exerciseLogs = listOf(
            WorkoutExerciseLog(
                exerciseId = "press",
                setLogs = listOf(
                    WorkoutSetLog(
                        setNumber = 1,
                        repsCompleted = reps.toInt(),
                        weightText = weight,
                    ),
                ),
            ),
        ),
    )
}

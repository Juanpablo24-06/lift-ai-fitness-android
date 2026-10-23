package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ActiveWorkoutSessionSnapshotTest {
    @Test
    fun codecRoundTripPreservesDraftsNotesAndTimers() {
        val key = WorkoutSetKey(1, 2)
        val source = ActiveWorkoutSessionSnapshot(
            routineId = "routine|uno",
            startedAtMillis = 1_000L,
            drafts = mapOf(key to WorkoutSetDraft(repetitions = "12", weight = "7,5", completed = true)),
            notes = mapOf(1 to "Técnica | controlada"),
            expandedSet = key,
            automaticMode = true,
            restRemaining = 45,
            restWasRunning = true,
            restSource = "Sentadilla",
            timerSeconds = 30,
            timerRunning = true,
            timerStarted = true,
            timerCountUp = true,
            activeTimedSetId = key,
            timedSetElapsedSeconds = mapOf(key to 30),
            sessionPaused = true,
            sessionPausedAtMillis = 4_500L,
            accumulatedPausedMillis = 900L,
            savedAtMillis = 5_000L,
        )

        val restored = ActiveWorkoutSessionCodec.decode(ActiveWorkoutSessionCodec.encode(source))!!

        assertEquals(source, restored)
    }

    @Test
    fun codecRoundTripPreservesTemporaryExerciseOrderAndSetPlans() {
        val exercises = listOf(
            RoutineExercise(
                exerciseId = "press|uno",
                restSeconds = 75,
                section = RoutineExerciseSection.WARMUP,
                setPlans = listOf(
                    RoutineSetPlan(setNumber = 1, reps = "10", weightText = "22,5", restSeconds = 75),
                    RoutineSetPlan(setNumber = 2, reps = "8", weightText = "25", restSeconds = 75),
                ),
            ),
            RoutineExercise("plank", sets = 1, reps = "", durationSeconds = 45),
        )
        val source = ActiveWorkoutSessionSnapshot(
            routineId = "routine",
            startedAtMillis = 1_000L,
            drafts = mapOf(WorkoutSetKey(0, 1) to WorkoutSetDraft(weight = "25", completed = true)),
            notes = mapOf(0 to "orden temporal"),
            sessionExercises = exercises,
            savedAtMillis = 2_000L,
        )

        assertEquals(exercises, ActiveWorkoutSessionCodec.decode(ActiveWorkoutSessionCodec.encode(source))?.sessionExercises)
    }

    @Test
    fun advancingSnapshotAccountsForTimeAway() {
        val restored = ActiveWorkoutSessionSnapshot(
            routineId = "routine",
            startedAtMillis = 1_000L,
            drafts = emptyMap(),
            notes = emptyMap(),
            restRemaining = 20,
            restWasRunning = true,
            timerSeconds = 5,
            timerRunning = true,
            timerStarted = true,
            savedAtMillis = 10_000L,
        ).advancedTo(17_000L)

        assertEquals(13, restored.restRemaining)
        assertEquals(0, restored.timerSeconds)
        assertFalse(restored.timerAlerted)
        assertEquals(17_000L, restored.savedAtMillis)
    }

    @Test
    fun previewCountsCompletedSetsFromTheMatchingRoutineOnly() {
        val routine = SavedRoutine(
            id = "routine",
            name = "Fuerza suave",
            objective = "",
            level = "",
            daysPerWeek = 1,
            durationMinutes = 20,
            trainingDays = setOf(1),
            suggestedTime = "",
            exercises = listOf(
                RoutineExercise(
                    exerciseId = "exercise",
                    setPlans = listOf(RoutineSetPlan(1), RoutineSetPlan(2)),
                ),
            ),
            restSeconds = 60,
        )
        val snapshot = ActiveWorkoutSessionSnapshot(
            routineId = routine.id,
            startedAtMillis = 100L,
            drafts = mapOf(
                WorkoutSetKey(0, 0) to WorkoutSetDraft(completed = true),
                WorkoutSetKey(0, 1) to WorkoutSetDraft(completed = false),
                WorkoutSetKey(4, 0) to WorkoutSetDraft(completed = true),
            ),
            notes = emptyMap(),
        )

        assertEquals(
            ActiveWorkoutSessionPreview(
                routineId = "routine",
                routineName = "Fuerza suave",
                startedAtMillis = 100L,
                completedSets = 1,
                totalSets = 2,
            ),
            snapshot.preview(routine),
        )
    }

    @Test
    fun advancingSnapshotKeepsPausedRestAndStoppedTimerUnchanged() {
        val restored = ActiveWorkoutSessionSnapshot(
            routineId = "routine",
            startedAtMillis = 1_000L,
            drafts = emptyMap(),
            notes = emptyMap(),
            restRemaining = 20,
            restPaused = true,
            restWasRunning = true,
            timerSeconds = 5,
            timerRunning = false,
            savedAtMillis = 10_000L,
        ).advancedTo(17_000L)

        assertEquals(20, restored.restRemaining)
        assertEquals(5, restored.timerSeconds)
    }

    @Test
    fun sessionPauseFreezesGlobalElapsedAndActiveRest() {
        val paused = ActiveWorkoutSessionSnapshot(
            routineId = "routine",
            startedAtMillis = 1_000L,
            drafts = emptyMap(),
            notes = emptyMap(),
            restRemaining = 20,
            restPaused = true,
            restWasRunning = true,
            sessionPaused = true,
            sessionPausedAtMillis = 11_000L,
            accumulatedPausedMillis = 2_000L,
            savedAtMillis = 11_000L,
        ).advancedTo(18_000L)

        assertEquals(8, paused.sessionElapsedSecondsAt(18_000L))
        assertEquals(20, paused.restRemaining)
    }

    @Test
    fun advancingSnapshotClosesFinishedBackgroundCountdowns() {
        val restored = ActiveWorkoutSessionSnapshot(
            routineId = "routine",
            startedAtMillis = 1_000L,
            drafts = emptyMap(),
            notes = emptyMap(),
            restRemaining = 2,
            restWasRunning = true,
            restSource = "Sentadilla",
            timerSeconds = 2,
            timerRunning = true,
            timerStarted = true,
            savedAtMillis = 10_000L,
        ).advancedTo(13_000L)

        assertEquals(0, restored.restRemaining)
        assertFalse(restored.restWasRunning)
        assertFalse(restored.restPaused)
        assertEquals("", restored.restSource)
        assertEquals(0, restored.timerSeconds)
        assertFalse(restored.timerRunning)
    }

    @Test
    fun advancingCountUpTimerAddsElapsedInsteadOfSubtracting() {
        val key = WorkoutSetKey(0, 0)
        val restored = ActiveWorkoutSessionSnapshot(
            routineId = "routine",
            startedAtMillis = 1_000L,
            drafts = emptyMap(),
            notes = emptyMap(),
            timerSeconds = 41,
            timerRunning = true,
            timerStarted = true,
            timerCountUp = true,
            activeTimedSetId = key,
            timedSetElapsedSeconds = mapOf(key to 41),
            savedAtMillis = 10_000L,
        ).advancedTo(17_000L)

        assertEquals(48, restored.timerSeconds)
        assertEquals(48, restored.timedSetElapsedSeconds[key])
        assertEquals(true, restored.timerRunning)
    }

    @Test
    fun codecRoundTripPreservesCountUpFlag() {
        val source = ActiveWorkoutSessionSnapshot(
            routineId = "routine",
            startedAtMillis = 1_000L,
            drafts = emptyMap(),
            notes = emptyMap(),
            timerSeconds = 12,
            timerRunning = true,
            timerStarted = true,
            timerCountUp = true,
            savedAtMillis = 2_000L,
        )

        val restored = ActiveWorkoutSessionCodec.decode(ActiveWorkoutSessionCodec.encode(source))!!

        assertEquals(true, restored.timerCountUp)
        assertEquals(12, restored.timerSeconds)
    }

    @Test
    fun codecReadsSnapshotsSavedBeforeCountUpFlag() {
        val legacy = "active-workout-v1|routine|1000|-1|-1|false|0|false|false||30|true|true|false|2000"

        val restored = ActiveWorkoutSessionCodec.decode(legacy)!!

        assertEquals(false, restored.timerCountUp)
        assertEquals(30, restored.timerSeconds)
        assertEquals(2_000L, restored.savedAtMillis)
    }
}

package com.juan.lift.training

import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineSetPlan
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.WorkoutSetDraft
import com.juan.lift.data.WorkoutSetKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingNotificationActionsTest {
    @Test
    fun completeUsesTemporaryExercisePlanAndStartsRestForNextSet() {
        val template = routine(
            RoutineExercise(
                exerciseId = "template",
                setPlans = listOf(RoutineSetPlan(setNumber = 1, restSeconds = 5)),
            ),
        )
        val temporaryExercise = RoutineExercise(
            exerciseId = "temporary",
            setPlans = listOf(
                RoutineSetPlan(setNumber = 1, restSeconds = 20),
                RoutineSetPlan(setNumber = 2, restSeconds = 30),
            ),
        )
        val first = WorkoutSetKey(0, 0)
        val second = WorkoutSetKey(0, 1)
        val snapshot = ActiveWorkoutSessionSnapshot(
            routineId = template.id,
            startedAtMillis = 1L,
            drafts = mapOf(first to WorkoutSetDraft(), second to WorkoutSetDraft()),
            notes = emptyMap(),
            sessionExercises = listOf(temporaryExercise),
            expandedSet = first,
        )

        val result = TrainingNotificationActions.apply(
            action = TrainingNotificationAction.COMPLETE_CURRENT_SET,
            snapshot = snapshot,
            routine = template,
            restSource = "Press temporal",
        )

        assertTrue(result.changed)
        assertTrue(result.snapshot.drafts.getValue(first).completed)
        assertEquals(second, result.snapshot.expandedSet)
        assertEquals(20, result.snapshot.restRemaining)
        assertTrue(result.snapshot.restWasRunning)
        assertEquals("Press temporal", result.snapshot.restSource)
    }

    @Test
    fun completionRejectsActiveRestButAtomicallyStopsAndSavesActiveTimer() {
        val key = WorkoutSetKey(0, 0)
        val routine = routine(RoutineExercise(exerciseId = "exercise"))
        val restSnapshot = snapshot(routine, key).copy(
            restRemaining = 15,
            restWasRunning = true,
        )
        val timerSnapshot = snapshot(routine, key).copy(
            timerSeconds = 7,
            timerStarted = true,
            timerRunning = true,
            timerCountUp = true,
            activeTimedSetId = key,
        )

        assertFalse(
            TrainingNotificationActions.apply(
                TrainingNotificationAction.COMPLETE_CURRENT_SET,
                restSnapshot,
                routine,
            ).changed,
        )
        val completedTimer = TrainingNotificationActions.apply(
            TrainingNotificationAction.COMPLETE_CURRENT_SET,
            timerSnapshot,
            routine,
        )
        assertTrue(completedTimer.changed)
        assertTrue(completedTimer.snapshot.drafts.getValue(key).completed)
        assertEquals("7", completedTimer.snapshot.drafts.getValue(key).durationSeconds)
        assertEquals(7, completedTimer.snapshot.timedSetElapsedSeconds.getValue(key))
        assertFalse(completedTimer.snapshot.timerRunning)
        assertEquals(null, completedTimer.snapshot.activeTimedSetId)
    }

    @Test
    fun toggleAndSkipMutateOnlyTheActiveCountdown() {
        val key = WorkoutSetKey(0, 0)
        val routine = routine(RoutineExercise(exerciseId = "exercise"))
        val rest = snapshot(routine, key).copy(
            restRemaining = 20,
            restWasRunning = true,
        )
        val pausedRest = TrainingNotificationActions.apply(
            TrainingNotificationAction.TOGGLE_TIMER,
            rest,
            routine,
        ).snapshot
        assertTrue(pausedRest.restPaused)
        val skipped = TrainingNotificationActions.apply(
            TrainingNotificationAction.SKIP_REST,
            pausedRest,
            routine,
        ).snapshot
        assertEquals(0, skipped.restRemaining)
        assertFalse(skipped.restWasRunning)

        val timer = snapshot(routine, key).copy(
            timerSeconds = 20,
            timerStarted = true,
            timerRunning = true,
        )
        val pausedTimer = TrainingNotificationActions.apply(
            TrainingNotificationAction.TOGGLE_TIMER,
            timer,
            routine,
        ).snapshot
        assertFalse(pausedTimer.timerRunning)
        assertEquals(20, pausedTimer.timerSeconds)
    }

    @Test
    fun globalPauseFreezesAndResumesTheSameSessionAndRestState() {
        val key = WorkoutSetKey(0, 0)
        val routine = routine(RoutineExercise(exerciseId = "exercise"))
        val running = snapshot(routine, key).copy(
            startedAtMillis = 1_000L,
            restRemaining = 30,
            restWasRunning = true,
            savedAtMillis = 10_000L,
        )

        val paused = TrainingNotificationActions.apply(
            TrainingNotificationAction.TOGGLE_SESSION_PAUSE,
            running,
            routine,
        ).snapshot

        assertTrue(paused.sessionPaused)
        assertTrue(paused.restPaused)
        assertEquals(10_000L, paused.sessionPausedAtMillis)

        val resumed = TrainingNotificationActions.apply(
            TrainingNotificationAction.TOGGLE_SESSION_PAUSE,
            paused.copy(savedAtMillis = 15_000L),
            routine,
        ).snapshot

        assertFalse(resumed.sessionPaused)
        assertFalse(resumed.restPaused)
        assertEquals(5_000L, resumed.accumulatedPausedMillis)
        assertEquals(14, resumed.sessionElapsedSecondsAt(20_000L))
    }

    @Test
    fun restAdjustmentsAffectOnlyTheCurrentRestAndNeverGoNegative() {
        val key = WorkoutSetKey(0, 0)
        val routine = routine(RoutineExercise(exerciseId = "exercise"))
        val rest = snapshot(routine, key).copy(
            restRemaining = 10,
            restWasRunning = true,
        )

        val extended = TrainingNotificationActions.apply(
            TrainingNotificationAction.ADD_REST_15,
            rest,
            routine,
        ).snapshot
        assertEquals(25, extended.restRemaining)

        val finished = TrainingNotificationActions.apply(
            TrainingNotificationAction.SUBTRACT_REST_15,
            rest,
            routine,
        ).snapshot
        assertEquals(0, finished.restRemaining)
        assertFalse(finished.restWasRunning)
    }

    @Test
    fun nextExercisePausesCurrentTimerAndSelectsFirstPendingSetOfFollowingExercise() {
        val first = WorkoutSetKey(0, 0)
        val second = WorkoutSetKey(1, 0)
        val routine = routine(
            RoutineExercise(exerciseId = "first"),
            RoutineExercise(exerciseId = "second"),
        )
        val running = ActiveWorkoutSessionSnapshot(
            routineId = routine.id,
            startedAtMillis = 1L,
            drafts = mapOf(first to WorkoutSetDraft(), second to WorkoutSetDraft()),
            notes = emptyMap(),
            sessionExercises = routine.exercises,
            expandedSet = first,
            timerSeconds = 12,
            timerRunning = true,
            timerStarted = true,
            timerCountUp = true,
            activeTimedSetId = first,
        )

        val result = TrainingNotificationActions.apply(
            TrainingNotificationAction.NEXT_EXERCISE,
            running,
            routine,
        )

        assertTrue(result.changed)
        assertEquals(second, result.snapshot.expandedSet)
        assertEquals("12", result.snapshot.drafts.getValue(first).durationSeconds)
        assertEquals(12, result.snapshot.timedSetElapsedSeconds.getValue(first))
        assertFalse(result.snapshot.timerRunning)
        assertEquals(null, result.snapshot.activeTimedSetId)
    }

    @Test
    fun nextStageSkipsRestOrSelectsNextPendingSetInSameExercise() {
        val first = WorkoutSetKey(0, 0)
        val second = WorkoutSetKey(0, 1)
        val routine = routine(
            RoutineExercise(
                exerciseId = "exercise",
                setPlans = listOf(
                    RoutineSetPlan(setNumber = 1),
                    RoutineSetPlan(setNumber = 2),
                ),
            ),
        )
        val base = ActiveWorkoutSessionSnapshot(
            routineId = routine.id,
            startedAtMillis = 1L,
            drafts = mapOf(first to WorkoutSetDraft(), second to WorkoutSetDraft()),
            notes = emptyMap(),
            sessionExercises = routine.exercises,
            expandedSet = first,
        )

        val nextSet = TrainingNotificationActions.apply(
            TrainingNotificationAction.NEXT_STAGE,
            base,
            routine,
        )
        assertTrue(nextSet.changed)
        assertEquals(second, nextSet.snapshot.expandedSet)

        val resting = base.copy(restRemaining = 45, restWasRunning = true)
        val skippedRest = TrainingNotificationActions.apply(
            TrainingNotificationAction.NEXT_STAGE,
            resting,
            routine,
        )
        assertTrue(skippedRest.changed)
        assertEquals(0, skippedRest.snapshot.restRemaining)
        assertFalse(skippedRest.snapshot.restWasRunning)
    }

    @Test
    fun sessionWideDockActionsDoNotCarryAStaleSetIdentity() {
        val key = WorkoutSetKey(0, 0)
        val routine = routine(RoutineExercise(exerciseId = "exercise"))
        val active = snapshot(routine, key)

        assertEquals(
            key,
            notificationActionTarget(TrainingNotificationAction.COMPLETE_CURRENT_SET, active),
        )
        assertEquals(
            key,
            notificationActionTarget(TrainingNotificationAction.TOGGLE_TIMER, active),
        )
        assertEquals(
            null,
            notificationActionTarget(TrainingNotificationAction.NEXT_STAGE, active),
        )
        assertEquals(
            null,
            notificationActionTarget(TrainingNotificationAction.SKIP_REST, active),
        )
    }

    private fun snapshot(routine: SavedRoutine, key: WorkoutSetKey): ActiveWorkoutSessionSnapshot =
        ActiveWorkoutSessionSnapshot(
            routineId = routine.id,
            startedAtMillis = 1L,
            drafts = mapOf(key to WorkoutSetDraft()),
            notes = emptyMap(),
            sessionExercises = routine.exercises,
            expandedSet = key,
        )

    private fun routine(vararg exercises: RoutineExercise): SavedRoutine = SavedRoutine(
        id = "routine",
        name = "Rutina",
        objective = "",
        level = "",
        daysPerWeek = 1,
        durationMinutes = 20,
        trainingDays = setOf(1),
        suggestedTime = "",
        exercises = exercises.toList(),
        restSeconds = 60,
    )
}

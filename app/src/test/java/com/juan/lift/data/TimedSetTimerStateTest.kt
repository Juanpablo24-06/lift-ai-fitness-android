package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimedSetTimerStateTest {
    private val setA = WorkoutSetKey(0, 0)
    private val setB = WorkoutSetKey(1, 0)

    @Test
    fun editingAnotherDurationDoesNotStealOrStopRunningTimer() {
        val state = TimedSetTimerState().play(setA, 1_000L).setElapsedSeconds(setB, 30)
        assertEquals(setA, state.activeSetId)
        assertTrue(state.isRunning)
        assertEquals(4_000L, state.elapsedMillisFor(setA, 5_000L))
        assertEquals(30_000L, state.elapsedMillisFor(setB, 5_000L))
    }

    @Test
    fun removingEarlierSetPreservesRunningOwnerAndElapsedTime() {
        val third = WorkoutSetKey(0, 2)
        val state = TimedSetTimerState().play(third, 1_000L).removeSet(0, 0)
        assertEquals(WorkoutSetKey(0, 1), state.activeSetId)
        assertEquals(4_000L, state.elapsedMillisFor(WorkoutSetKey(0, 1), 5_000L))
        assertFalse(third in state.elapsedMillisBySet)
    }

    @Test
    fun deletingTimerOwnerStopsItWithoutTransferringTimeToNextSet() {
        val state = TimedSetTimerState().play(setA, 1_000L).removeSet(0, 0)
        assertEquals(null, state.activeSetId)
        assertFalse(state.isRunning)
        assertTrue(state.elapsedMillisBySet.isEmpty())
    }

    @Test
    fun deletingExerciseRemapsFollowingOwnerAndDropsDeletedTimes() {
        val state = TimedSetTimerState().play(setA, 1_000L).play(setB, 2_000L).removeExercise(0)
        assertEquals(setA, state.activeSetId)
        assertEquals(3_000L, state.elapsedMillisFor(setA, 5_000L))
        assertEquals(setOf(setA), state.elapsedMillisBySet.keys)
    }

    @Test
    fun firstPlayStartsAtZeroAndPauseKeepsExactElapsedTime() {
        val running = TimedSetTimerState().play(setA, nowElapsedRealtimeMillis = 1_000L)

        assertEquals(0L, running.elapsedMillisFor(setA, 1_000L))

        val paused = running.pause(nowElapsedRealtimeMillis = 8_450L)
        assertFalse(paused.isRunning)
        assertEquals(7_450L, paused.elapsedMillisFor(setA, 50_000L))
    }

    @Test
    fun playAfterPauseResumesFromAccumulatedTime() {
        val paused = TimedSetTimerState()
            .play(setA, 1_000L)
            .pause(8_000L)
        val resumed = paused.play(setA, 20_000L)

        assertEquals(9_000L, resumed.elapsedMillisFor(setA, 22_000L))
    }

    @Test
    fun playingAnotherSetAtomicallyPausesPreviousOwner() {
        val switched = TimedSetTimerState()
            .play(setA, 1_000L)
            .play(setB, 8_000L)

        assertTrue(switched.isRunning)
        assertEquals(setB, switched.activeSetId)
        assertEquals(7_000L, switched.elapsedMillisFor(setA, 99_000L))
        assertEquals(3_000L, switched.elapsedMillisFor(setB, 11_000L))
    }

    @Test
    fun switchingBackResumesPreviousSetAndKeepsOnlyOneActiveOwner() {
        val switchedBack = TimedSetTimerState()
            .play(setA, 1_000L)
            .play(setB, 8_000L)
            .play(setA, 13_000L)

        assertEquals(setA, switchedBack.activeSetId)
        assertEquals(7_000L, switchedBack.elapsedMillisFor(setA, 13_000L))
        assertEquals(5_000L, switchedBack.elapsedMillisFor(setB, 99_000L))
    }

    @Test
    fun rapidToggleDoesNotCreateIndependentClocks() {
        val state = TimedSetTimerState()
            .toggle(setA, 1_000L)
            .toggle(setA, 1_010L)
            .toggle(setA, 1_020L)
            .toggle(setA, 1_030L)

        assertFalse(state.isRunning)
        assertEquals(20L, state.elapsedMillisFor(setA, 99_000L))
    }

    @Test
    fun elapsedTimeHasNoTargetLimit() {
        val running = TimedSetTimerState().play(setA, 1_000L)

        assertEquals(572_420L, running.elapsedMillisFor(setA, 573_420L))
    }

    @Test
    fun movingSetKeepsElapsedTimeAndActiveOwnerAttached() {
        val first = WorkoutSetKey(0, 0)
        val second = WorkoutSetKey(0, 1)
        val third = WorkoutSetKey(0, 2)
        val state = TimedSetTimerState(
            activeSetId = second,
            elapsedMillisBySet = mapOf(first to 1_000L, second to 2_000L, third to 3_000L),
            startedAtElapsedRealtimeMillis = 50L,
        )

        val moved = state.moveSet(exerciseIndex = 0, fromIndex = 1, toIndex = 2)

        assertEquals(third, moved.activeSetId)
        assertEquals(1_000L, moved.elapsedMillisBySet[first])
        assertEquals(3_000L, moved.elapsedMillisBySet[second])
        assertEquals(2_000L, moved.elapsedMillisBySet[third])
        assertEquals(50L, moved.startedAtElapsedRealtimeMillis)
    }

    @Test
    fun movingExerciseKeepsElapsedTimeAndActiveOwnerAttached() {
        val firstExercise = WorkoutSetKey(0, 0)
        val secondExercise = WorkoutSetKey(1, 1)
        val thirdExercise = WorkoutSetKey(2, 0)
        val state = TimedSetTimerState(
            activeSetId = firstExercise,
            elapsedMillisBySet = mapOf(
                firstExercise to 1_000L,
                secondExercise to 2_000L,
                thirdExercise to 3_000L,
            ),
            startedAtElapsedRealtimeMillis = 50L,
        )

        val moved = state.moveExercise(fromIndex = 0, toIndex = 2)

        assertEquals(thirdExercise, moved.activeSetId)
        assertEquals(2_000L, moved.elapsedMillisBySet[WorkoutSetKey(0, 1)])
        assertEquals(3_000L, moved.elapsedMillisBySet[WorkoutSetKey(1, 0)])
        assertEquals(1_000L, moved.elapsedMillisBySet[thirdExercise])
        assertEquals(50L, moved.startedAtElapsedRealtimeMillis)
    }
}

package com.juan.lift.domain.session

import com.juan.lift.data.*
import org.junit.Assert.*
import org.junit.Test

class TrainingSessionReducerTest {
    private val exercise = SavedExercise(
        id = "timed", name = "Tiempo", type = "Personalizado", equipment = "Ninguno", mainMuscle = "Core",
        registerMethod = "Tiempo", restSeconds = 30, trackingMode = TrackingMode.DURATION,
    )
    private val catalog = exerciseCatalogSnapshot(listOf(exercise))
    private val key = WorkoutSetKey(0, 0)
    private val second = WorkoutSetKey(0, 1)
    private val initial = ActiveWorkoutSessionSnapshot(
        routineId = "r1", startedAtMillis = 1000, savedAtMillis = 1000,
        sessionExercises = listOf(RoutineExercise(exercise.id, sets = 2, durationSeconds = 10, restSeconds = 30)),
        drafts = mapOf(key to WorkoutSetDraft(durationSeconds = "10"), second to WorkoutSetDraft(durationSeconds = "10")),
        notes = mapOf(0 to "keep"), expandedSet = key,
    )

    private fun reduce(snapshot: ActiveWorkoutSessionSnapshot = initial, timer: TimedSetTimerState = TimedSetTimerState(), action: SessionCommand, elapsed: Long = 1000) =
        TrainingSessionReducer.reduce(snapshot, timer, action, catalog, 1000, elapsed)

    @Test fun completingARunningTimedSetRecordsElapsedTimeAndStartsRest() {
        val playing = reduce(action = SessionCommand.ToggleCountUp(key))
        val completed = reduce(playing.snapshot, playing.timer, SessionCommand.ToggleSet(key), 6500)
        assertEquals("5", completed.snapshot.drafts[key]?.durationSeconds)
        assertTrue(completed.snapshot.drafts[key]?.completed == true)
        assertFalse(completed.timer.isRunning)
        assertEquals(30, completed.snapshot.restRemaining)
        assertEquals(listOf(SessionCue.SET_COMPLETE, SessionCue.REST_STARTED), completed.cues)
        assertEquals(initial.notes, completed.snapshot.notes)
        assertFalse(initial.drafts[key]?.completed == true)
    }

    @Test fun completingTheFinalSetDoesNotStartAnotherRest() {
        val first = reduce(action = SessionCommand.ToggleSet(key))
        val last = reduce(first.snapshot, first.timer, SessionCommand.ToggleSet(second))
        assertEquals(0, last.snapshot.restRemaining)
        assertFalse(last.snapshot.restWasRunning)
        assertEquals(listOf(SessionCue.SET_COMPLETE), last.cues)
    }

    @Test fun editingDurationStopsOnlyTheAffectedTimer() {
        val playing = reduce(action = SessionCommand.ToggleCountUp(key))
        val changed = reduce(playing.snapshot, playing.timer, SessionCommand.EditSet(key, WorkoutSetDraft(durationSeconds = "7")))
        assertFalse(changed.timer.isRunning)
        assertFalse(changed.snapshot.timerRunning)
        assertEquals(7, changed.snapshot.timerSeconds)
        assertEquals(7000L, changed.timer.elapsedMillisBySet[key])
    }

    @Test fun movingSetsKeepsTheRunningTimerAndDraftAttachedToTheirLogicalSet() {
        val playing = reduce(action = SessionCommand.ToggleCountUp(key))
        val changed = reduce(playing.snapshot, playing.timer, SessionCommand.MoveSet(0, 0, 1), 3500)
        assertEquals(second, changed.timer.activeSetId)
        assertTrue(changed.timer.isRunning)
        assertEquals(2, changed.snapshot.timerSeconds)
        assertEquals(initial.drafts[key], changed.snapshot.drafts[second])
    }

    @Test fun deletingTheLastRemainingSetIsANoopIncludingItsTimer() {
        val single = initial.copy(sessionExercises = listOf(RoutineExercise(exercise.id, sets = 1)), drafts = mapOf(key to initial.drafts.getValue(key)))
        val playing = reduce(single, action = SessionCommand.ToggleCountUp(key))
        val deleted = reduce(playing.snapshot, playing.timer, SessionCommand.RemoveSet(key))
        assertEquals(playing, deleted)
    }

    @Test fun invalidTargetsNeverChangeTheSession() {
        val bad = WorkoutSetKey(2, 7)
        assertEquals(initial, reduce(action = SessionCommand.EditSet(bad, WorkoutSetDraft(weight = "99"))).snapshot)
        assertEquals(initial, reduce(action = SessionCommand.ToggleSet(bad)).snapshot)
        assertEquals(initial, reduce(action = SessionCommand.RemoveSet(bad)).snapshot)
    }

    @Test fun aNoteEditWhileTimingKeepsFractionalElapsedTime() {
        val playing = reduce(action = SessionCommand.ToggleCountUp(key), elapsed = 1100)
        val note = reduce(playing.snapshot, playing.timer, SessionCommand.EditNote(0, "changed"), 2700)
        val pause = reduce(note.snapshot, note.timer, SessionCommand.ToggleCountUp(key), 3300)
        assertEquals(2200L, pause.timer.elapsedMillisBySet[key])
        assertEquals(2, pause.snapshot.timerSeconds)
        assertEquals("changed", pause.snapshot.notes[0])
    }

    @Test fun focusModePinsItsActualTargetAndPausesThePreviousManualOwner() {
        val playing = reduce(action = SessionCommand.ToggleCountUp(key), elapsed = 1000)
        val focus = reduce(playing.snapshot, playing.timer, SessionCommand.SetAutomaticMode(true), 4500)
        assertTrue(focus.snapshot.automaticMode)
        assertEquals(key, focus.snapshot.expandedSet)
        assertNull(focus.snapshot.activeTimedSetId)
        assertFalse(focus.timer.isRunning)
        assertFalse(focus.snapshot.timerRunning)
        assertEquals("3", focus.snapshot.drafts[key]?.durationSeconds)
        val completed = reduce(focus.snapshot, focus.timer, SessionCommand.ToggleSet(key), 4500)
        assertEquals(second, completed.snapshot.expandedSet)
        assertEquals(10, completed.snapshot.timerSeconds)
        assertFalse(completed.snapshot.timerStarted)
    }
}

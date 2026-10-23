package com.juan.lift.ui.navigation

import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.WorkoutSetDraft
import com.juan.lift.data.WorkoutSetKey
import org.junit.Assert.*
import org.junit.Test

class SessionMiniPlayerStateTest {
    private val first = WorkoutSetKey(0, 0)
    private val second = WorkoutSetKey(1, 0)
    private val template = listOf(RoutineExercise("first"), RoutineExercise("second"))
    private fun snapshot() = ActiveWorkoutSessionSnapshot("routine", 100L,
        linkedMapOf(second to WorkoutSetDraft(), first to WorkoutSetDraft()), emptyMap(), savedAtMillis = 200L)
    private fun exercise(id: String) = SavedExercise(id, id, "Fuerza", "Piernas", equipment = "Ninguno",
        registerMethod = "Repeticiones", restSeconds = 60)

    @Test fun olderSnapshotResolvesTheRealExerciseWithoutReplacingItsTimersOrDrafts() {
        val source = snapshot().copy(expandedSet = second, restRemaining = 40, timerSeconds = 17,
            sessionPaused = true, notes = mapOf(1 to "Mantener"))
        val before = source.copy()
        assertEquals("second", sessionMiniPlayerExerciseId(source, template))
        assertEquals(before, source)
    }

    @Test fun temporaryOrderAndTimerOwnerTakePrecedenceOverTheRoutineAndExpandedCard() {
        val source = snapshot().copy(sessionExercises = template.reversed(), expandedSet = second, activeTimedSetId = first)
        assertEquals("second", sessionMiniPlayerExerciseId(source, template))
    }

    @Test fun removedOrInvalidSelectionCannotPreventOpeningTheFirstValidPendingExercise() {
        val invalid = WorkoutSetKey(20, 0)
        val source = snapshot().copy(activeTimedSetId = invalid, expandedSet = WorkoutSetKey(0, 20),
            drafts = mapOf(invalid to WorkoutSetDraft(), first to WorkoutSetDraft(completed = true), second to WorkoutSetDraft()))
        assertEquals("second", sessionMiniPlayerExerciseId(source, template))
    }

    @Test fun pendingChoiceFollowsExerciseOrderRatherThanMapInsertionOrder() {
        assertEquals("first", sessionMiniPlayerExerciseId(snapshot(), template))
        assertNull(sessionMiniPlayerExerciseId(snapshot(), emptyList()))
        assertNull(sessionMiniPlayerExerciseId(snapshot().copy(drafts = mapOf(first to WorkoutSetDraft(completed = true))), template))
    }

    @Test fun deletedCatalogEntriesDoNotHideAnotherAvailablePendingExercise() {
        val source = snapshot().copy(activeTimedSetId = first, expandedSet = first)
        assertEquals("second", sessionMiniPlayerExerciseId(source, template) { it == "second" })
        assertNull(sessionMiniPlayerExerciseId(source, template) { false })
    }

    @Test fun exercisesWithoutExecutableSetsCannotOwnTheCompactPlayer() {
        val source = snapshot().copy(activeTimedSetId = first, expandedSet = first)
        assertEquals("second", sessionMiniPlayerExerciseId(source, listOf(RoutineExercise("first", sets = 0), template[1])))
    }

    @Test fun cancellingBeforeCompositionReleasesControlsWithoutWaitingForAnExitCallback() {
        val state = SessionExerciseDetailState()
        state.open(exercise("first"))
        assertTrue(state.isPresent)
        state.close()
        assertFalse(state.isPresent)
        assertNull(state.opened)
        assertNull(state.rendered)
    }

    @Test fun closeKeepsTheSameExerciseUntilTheReverseAnimationFinishes() {
        val state = SessionExerciseDetailState()
        val selected = exercise("first")
        val owner = Any()
        state.open(selected)
        state.mount(owner)
        state.close()
        state.close()
        assertNull(state.opened)
        assertTrue(state.isPresent)
        assertSame(selected, state.rendered)
        state.release(owner)
        assertNull(state.rendered)
        assertFalse(state.isPresent)
    }

    @Test fun interruptedExitCannotClearTheReopenedDetailOrANewerClosingDetail() {
        val state = SessionExerciseDetailState()
        val old = exercise("first")
        val next = exercise("second")
        val oldOwner = Any()
        val nextOwner = Any()
        state.open(old)
        state.mount(oldOwner)
        state.close()
        state.open(next)
        state.mount(nextOwner)
        state.release(oldOwner)
        assertSame(next, state.opened)
        assertSame(next, state.rendered)
        state.close()
        state.release(oldOwner)
        assertSame(next, state.rendered)
        state.release(nextOwner)
        assertNull(state.rendered)
    }

    @Test fun reopeningTheSameExerciseDoesNotReleaseItsActiveSelection() {
        val state = SessionExerciseDetailState()
        val selected = exercise("first")
        val owner = Any()
        state.open(selected)
        state.mount(owner)
        state.close()
        state.open(selected)
        state.release(owner)
        assertSame(selected, state.opened)
        assertSame(selected, state.rendered)
    }
}

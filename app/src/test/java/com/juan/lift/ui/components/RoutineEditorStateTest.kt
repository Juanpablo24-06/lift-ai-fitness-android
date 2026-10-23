package com.juan.lift.ui.components

import com.juan.lift.data.*

import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineExerciseSection
import com.juan.lift.data.RoutineSetPlan
import com.juan.lift.data.SavedRoutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineEditorStateTest {
    private val original = SavedRoutine(
        id = "routine",
        name = "Fuerza",
        objective = "",
        level = "",
        daysPerWeek = 2,
        durationMinutes = 30,
        trainingDays = setOf(1, 4),
        suggestedTime = "07:30",
        exercises = listOf(
            RoutineExercise(
                exerciseId = "a",
                section = RoutineExerciseSection.WARMUP,
                setPlans = listOf(RoutineSetPlan(1, reps = "10", weightText = "8")),
            ),
            RoutineExercise("b", section = RoutineExerciseSection.MAIN),
        ),
        restSeconds = 60,
        isEnabled = true,
    )

    @Test
    fun expansionIsRestoredAfterReorder() {
        val state = RoutineExpansionState(setOf("a", "c"))

        state.beginReorder()
        assertTrue(state.expandedIds.isEmpty())

        state.finishReorder()
        assertEquals(setOf("a", "c"), state.expandedIds)
    }

    @Test
    fun newEntriesCanExpandAndStaleEntriesAreRemoved() {
        val state = RoutineExpansionState(setOf("a"))

        state.expand("b")
        state.retain(setOf("b", "c"))

        assertEquals(setOf("b"), state.expandedIds)
    }

    @Test
    fun cancelRestoreReusesIdsAndRestoresExpansionForRemovedItems() {
        val original = listOf(
            RoutineExercise("a", section = RoutineExerciseSection.WARMUP),
            RoutineExercise("b", section = RoutineExerciseSection.MAIN),
        )
        val current = listOf(RoutineEditorEntry("ui-a", original.first()))

        val restored = restoreRoutineEditorEntries(
            currentEntries = current,
            targetItems = original,
            expandedKeys = setOf(
                RoutineEditorEntryKey("a", RoutineExerciseSection.WARMUP),
                RoutineEditorEntryKey("b", RoutineExerciseSection.MAIN),
            ),
        )

        assertEquals("ui-a", restored.entries.first().uiId)
        assertEquals(2, restored.expandedIds.size)
    }

    @Test
    fun editableSnapshotIgnoresDerivedDurationButDetectsEditableValues() {
        val entries = original.exercises.mapIndexed { index, item -> RoutineEditorEntry("ui-$index", item) }

        assertFalse(hasUnsavedRoutineChanges(original, original.copy(durationMinutes = 99), entries))
        assertTrue(hasUnsavedRoutineChanges(original, original.copy(name = "Otra"), entries))
        assertTrue(hasUnsavedRoutineChanges(original, original.copy(trainingDays = setOf(2)), entries))
        assertTrue(hasUnsavedRoutineChanges(original, original.copy(suggestedTime = ""), entries))
    }

    @Test
    fun editableSnapshotDetectsExerciseSetAndOrderingChanges() {
        val reversed = original.exercises.reversed().mapIndexed { index, item -> RoutineEditorEntry("reversed-$index", item) }
        val changedSet = original.exercises.mapIndexed { index, item ->
            RoutineEditorEntry(
                "changed-$index",
                if (index == 0) item.copy(setPlans = item.setPlans.map { it.copy(weightText = "12") }) else item,
            )
        }

        assertTrue(hasUnsavedRoutineChanges(original, original, reversed))
        assertTrue(hasUnsavedRoutineChanges(original, original, changedSet))
    }

    @Test
    fun editableSnapshotCoversEveryPersistedEditableConfiguration() {
        val entries = original.exercises.mapIndexed { index, item -> RoutineEditorEntry("ui-$index", item) }
        val changedRoutines = listOf(
            original.copy(objective = "Movilidad"),
            original.copy(level = "Intermedio"),
            original.copy(restSeconds = 90),
            original.copy(isEnabled = false),
            original.copy(startDate = "2026-07-11"),
            original.copy(endDate = "2026-08-11"),
        )

        changedRoutines.forEach { changed ->
            assertTrue(hasUnsavedRoutineChanges(original, changed, entries))
        }

        val changedExercise = entries.mapIndexed { index, entry ->
            if (index == 0) {
                entry.copy(
                    item = entry.item.copy(
                        restSeconds = 95,
                        sets = 2,
                        reps = "8",
                        durationSeconds = 50,
                        setPlans = listOf(
                            RoutineSetPlan(1, reps = "8", durationSeconds = 50, weightText = "10", restSeconds = 95),
                            RoutineSetPlan(2, reps = "6", durationSeconds = 55, weightText = "12", restSeconds = 95),
                        ),
                    ),
                )
            } else {
                entry
            }
        }
        assertTrue(hasUnsavedRoutineChanges(original, original, changedExercise))
    }

    @Test
    fun visualEntryIdentityDoesNotCreateUnsavedChanges() {
        val entriesWithNewUiIds = original.exercises.mapIndexed { index, item -> RoutineEditorEntry("new-$index", item) }

        assertFalse(hasUnsavedRoutineChanges(original, original, entriesWithNewUiIds))
    }

    @Test
    fun dragAnchorStaysUnderPointerWhenHostMoves() {
        val anchor = RoutineDragAnchor.capture(pointerRootY = 360f, itemTopRootY = 300f)

        assertEquals(60f, anchor.grabOffsetY, 0f)
        assertEquals(200f, anchor.overlayTop(pointerRootY = 360f, hostTopRootY = 100f), 0f)
        assertEquals(224f, anchor.overlayTop(pointerRootY = 360f, hostTopRootY = 76f), 0f)
    }
}

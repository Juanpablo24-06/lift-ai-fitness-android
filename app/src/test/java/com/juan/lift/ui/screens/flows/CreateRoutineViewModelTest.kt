package com.juan.lift.ui.screens.flows

import androidx.lifecycle.SavedStateHandle
import com.juan.lift.data.*
import org.junit.Assert.*
import org.junit.Test

class CreateRoutineViewModelTest {
    private fun exercise(id: String) = SavedExercise(
        id = id, name = id, type = "Personalizado", equipment = "Sin equipo",
        mainMuscle = "Core", registerMethod = "Repeticiones", restSeconds = 60,
    )

    @Test fun pickerAndEditorShareARecoverableDraftWithStableEntryIds() {
        val saved = SavedStateHandle()
        val model = CreateRoutineViewModel(saved)
        model.changeName("Mi plan")
        model.toggleDay(0)
        model.setReminder("09:45")
        model.toggleExercise(exercise("warmup"), RoutineExerciseSection.WARMUP)
        model.toggleExercise(exercise("main"), RoutineExerciseSection.MAIN)
        val entry = model.uiState.value.entries.last()
        model.editEntry(entry.uiId, entry.item.copy(sets = 4, restSeconds = 25))
        val restored = CreateRoutineViewModel(saved)
        assertEquals(model.uiState.value, restored.uiState.value)
        assertEquals(entry.uiId, restored.uiState.value.entries.last().uiId)
        assertEquals(4, restored.uiState.value.entries.last().item.sets)
    }

    @Test fun movingAndDeletingPreserveTheRemainingEntriesAndTheirIdentity() {
        val model = CreateRoutineViewModel(SavedStateHandle())
        model.toggleExercise(exercise("a"), RoutineExerciseSection.WARMUP)
        model.toggleExercise(exercise("b"), RoutineExerciseSection.MAIN)
        model.toggleExercise(exercise("c"), RoutineExerciseSection.MAIN)
        val (a, b, c) = model.uiState.value.entries
        model.moveEntry(a.uiId, RoutineExerciseSection.MAIN, 1)
        assertEquals(listOf(b.uiId, a.uiId, c.uiId), model.uiState.value.entries.map { it.uiId })
        assertTrue(model.uiState.value.entries.all { it.item.section == RoutineExerciseSection.MAIN })
        model.deleteEntries(setOf(b.uiId))
        assertEquals(listOf(a.uiId, c.uiId), model.uiState.value.entries.map { it.uiId })
        assertFalse(b.uiId in model.uiState.value.expandedIds)
        model.editEntry("missing", a.item)
        assertEquals(2, model.uiState.value.entries.size)
    }

    @Test fun failedSaveCanRetryWithoutCreatingAnotherRoutineAndDoesNotEraseOutgoingContent() {
        val model = CreateRoutineViewModel(SavedStateHandle())
        val exercise = exercise("custom")
        model.toggleExercise(exercise, RoutineExerciseSection.MAIN)
        model.toggleDay(2)
        model.changeName(" Plan ")
        val catalog = exerciseCatalogSnapshot(listOf(exercise))
        var failedId = ""
        model.submit(catalog) { failedId = it.id; error("failed") }
        assertFalse(model.uiState.value.submitting)
        assertTrue(model.uiState.value.error.isNotBlank())
        var saved: SavedRoutine? = null
        model.submit(catalog) { saved = it }
        assertEquals(failedId, saved?.id)
        assertEquals("Plan", saved?.name)
        assertEquals(setOf(3), saved?.trainingDays)
        assertTrue(model.uiState.value.entries.isNotEmpty())
        model.submit(catalog) { fail("Duplicate save") }
    }

    @Test fun newFlowDoesNotInheritTheCancelledDraftAndDaysAreBounded() {
        val model = CreateRoutineViewModel(SavedStateHandle())
        model.changeName("Cancelled")
        model.toggleDay(-1)
        model.toggleDay(7)
        assertTrue(model.uiState.value.trainingDays.isEmpty())
        assertEquals("", CreateRoutineViewModel(SavedStateHandle()).uiState.value.name)
    }
}

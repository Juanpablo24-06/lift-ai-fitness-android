package com.juan.lift.ui.screens.routines

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.juan.lift.data.*
import com.juan.lift.data.local.LiftStateStore
import com.juan.lift.data.key
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class RoutineDetailViewModelTest {
    private val owners = mutableListOf<ViewModelStore>()
    @After fun releaseModels() { owners.forEach(ViewModelStore::clear) }
    private val exercise = SavedExercise(id = "custom", name = "Custom", type = "Personalizado", equipment = "Sin equipo",
        mainMuscle = "Core", registerMethod = "Repeticiones", restSeconds = 60)
    private fun routine(id: String = "routine") = SavedRoutine(id = id, name = "Plan", objective = "", level = "",
        daysPerWeek = 1, durationMinutes = 5, trainingDays = setOf(1), suggestedTime = "07:30",
        exercises = listOf(buildRoutineExercise(exercise, RoutineExerciseSection.MAIN)), restSeconds = 60,
        isEnabled = true, startDate = "", endDate = "")
    private fun repository(): LiftRepository {
        val store = object : LiftStateStore {
            var state = LiftAppState(routines = listOf(routine(), routine("other")), customExercises = listOf(exercise))
            override fun load() = state
            override fun save(state: LiftAppState) { this.state = state }
        }
        return LiftRepository(store, Dispatchers.Unconfined)
    }
    private fun createModel(repo: LiftRepository, handle: SavedStateHandle = SavedStateHandle()) =
        RoutineDetailViewModel(repo, handle, Dispatchers.Unconfined, Dispatchers.Unconfined).also { model ->
            owners += ViewModelStore().also { it.put("detail", model) }
        }

    @Test fun editingSurvivesExternalUpdatesAndRestoresStableEntries() {
        val repo = repository()
        val handle = SavedStateHandle()
        val model = createModel(repo, handle)
        assertTrue(model.open("routine"))
        model.beginEditing()
        model.changeName("My draft")
        val id = model.uiState.value.entries.first().uiId
        model.editEntry(id, model.uiState.value.entries.first().item.copy(sets = 4))
        repo.saveProfile(repo.state.value.profile.copy(name = "Changed externally"))
        repo.setRoutineEnabled("routine", false)
        val restored = createModel(repo, handle)
        restored.ensureOpen("routine")
        assertEquals("My draft", restored.uiState.value.routine?.name)
        assertEquals(id, restored.uiState.value.entries.first().uiId)
        assertEquals(4, restored.uiState.value.entries.first().item.sets)
        assertTrue(restored.hasDraftChanges())
        assertTrue(restored.saveEditing())
        assertFalse(repo.state.value.routines.first { it.id == "routine" }.isEnabled)
        assertEquals("Changed externally", repo.state.value.profile.name)
    }

    @Test fun discardRestoresCurrentTemplateWithoutLosingExistingEntryIdentity() {
        val repo = repository()
        val model = createModel(repo)
        model.open("routine")
        val entry = model.uiState.value.entries.first()
        model.beginEditing()
        model.changeName("Unsaved")
        model.editEntry(entry.uiId, entry.item.copy(sets = 7))
        val expanded = model.cancelEditing(setOf(entry.key()))
        assertEquals(setOf(entry.uiId), expanded)
        assertEquals("Plan", model.uiState.value.routine?.name)
        assertEquals(entry, model.uiState.value.entries.first())
        assertFalse(model.uiState.value.editing)
        assertFalse(model.hasDraftChanges())
    }

    @Test fun scheduleValidationAndHiddenLegacyDatesPreserveExistingBehavior() {
        val repo = repository()
        repo.saveRoutine(routine().copy(trainingDays = emptySet(), daysPerWeek = 0, startDate = "old invalid date"))
        val model = createModel(repo)
        model.open("routine", activateAfterSchedule = true)
        assertFalse(model.saveEditing())
        assertTrue(model.uiState.value.error.isNotBlank())
        model.changeDays(setOf(2, 4, 8))
        assertTrue(model.saveEditing())
        val saved = repo.state.value.routines.first { it.id == "routine" }
        assertEquals(setOf(2, 4), saved.trainingDays)
        assertTrue(saved.isEnabled)
        assertEquals("old invalid date", saved.startDate)
    }

    @Test fun closingRetainsContentAndAStaleCloseCannotReleaseAnotherRoutine() {
        val model = createModel(repository())
        model.open("routine")
        val content = model.uiState.value
        model.deleteRoutine()
        assertEquals(content, model.uiState.value)
        assertFalse(model.open("missing"))
        assertEquals(content, model.uiState.value)
        model.open("other")
        model.release("routine")
        assertEquals("other", model.uiState.value.routine?.id)
        model.release("other")
        assertNull(model.uiState.value.routine)
    }

    @Test fun editorCommandsAreIgnoredOutsideEditingAndReorderUsesStableIds() {
        val model = createModel(repository())
        model.open("routine")
        model.changeName("Ignored")
        assertNull(model.addExercise(exercise, RoutineExerciseSection.WARMUP))
        assertEquals("Plan", model.uiState.value.routine?.name)
        model.beginEditing()
        val mainId = model.uiState.value.entries.first().uiId
        val warmupId = model.addExercise(exercise, RoutineExerciseSection.WARMUP)!!
        model.moveEntry(mainId, RoutineExerciseSection.WARMUP, 0)
        assertEquals(listOf(mainId, warmupId), model.uiState.value.entries.map { it.uiId })
        model.deleteEntries(setOf(warmupId))
        assertEquals(mainId, model.uiState.value.entries.single().uiId)
    }
}

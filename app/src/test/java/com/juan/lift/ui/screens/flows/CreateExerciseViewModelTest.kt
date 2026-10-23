package com.juan.lift.ui.screens.flows

import androidx.lifecycle.SavedStateHandle
import com.juan.lift.data.*
import org.junit.Assert.*
import org.junit.Test

class CreateExerciseViewModelTest {
    @Test fun secondarySelectorIsRecoverableAndOnlyCommitsOnConfirmation() {
        val handle = SavedStateHandle()
        val model = validModel(handle)
        model.chooseSecondaryMuscles(listOf("Tríceps"))
        model.beginSecondarySelection()
        model.togglePendingSecondary("Espalda")
        model.changeSelectorText("Pecho")
        assertFalse(model.addCustomSecondary())
        assertTrue(model.uiState.value.selectorError.isNotBlank())
        assertEquals(listOf("Tríceps"), model.uiState.value.secondaryMuscles)
        val restored = CreateExerciseViewModel(handle)
        assertEquals(listOf("Tríceps", "Espalda"), restored.uiState.value.pendingSecondaryMuscles)
        restored.confirmSecondarySelection()
        assertEquals(listOf("Tríceps", "Espalda"), restored.uiState.value.secondaryMuscles)
        restored.beginSecondarySelection()
        restored.togglePendingSecondary("Espalda")
        // Opening another selector entry discards an unconfirmed selection.
        restored.beginSecondarySelection()
        assertEquals(listOf("Tríceps", "Espalda"), restored.uiState.value.pendingSecondaryMuscles)
    }

    private fun validModel(handle: SavedStateHandle = SavedStateHandle()) = CreateExerciseViewModel(handle).apply {
        changeText(ExerciseTextField.NAME, " Mi ejercicio ")
        chooseEquipment(ExerciseEquipment.DUMBBELLS)
        choosePrimaryMuscle("Pecho")
        chooseTrackingMode(TrackingMode.WEIGHT_REPS)
    }

    @Test fun draftRestoresInvalidInputsImageCropAndStableInstructionIds() {
        val handle = SavedStateHandle()
        val model = validModel(handle)
        model.changeText(ExerciseTextField.SETS, "")
        model.chooseVisual(ExerciseVisualType.IMAGE, "exercise_images/example.jpg", 2f, .2f, -.3f)
        model.editInstruction(model.uiState.value.instructions.first().id, "Controlar el movimiento")
        model.addInstruction()
        val restored = CreateExerciseViewModel(handle)
        assertEquals(model.uiState.value, restored.uiState.value)
        assertFalse(restored.validate(emptyList()))
        assertEquals("", restored.uiState.value.defaultSets)
    }

    @Test fun primaryMuscleSelectionNormalizesAndRemovesConflictingSecondaryMuscles() {
        val model = validModel()
        model.chooseSecondaryMuscles(listOf("Tríceps", " tríceps ", "Espalda", "Pecho", ""))
        assertEquals(listOf("Tríceps", "Espalda"), model.uiState.value.secondaryMuscles)
        model.choosePrimaryMuscle("Espalda")
        assertEquals(listOf("Tríceps"), model.uiState.value.secondaryMuscles)
    }

    @Test fun duplicateNamesAreRevalidatedAtConfirmationAndFailedSaveKeepsOneIdentity() {
        val model = validModel()
        assertTrue(model.validate(emptyList()))
        model.submit(listOf("Mi ejercicio")) { fail("A new duplicate must block submission") }
        assertFalse(model.uiState.value.submitInProgress)
        var id = ""
        model.submit(emptyList()) { id = it.id; error("failed") }
        assertFalse(model.uiState.value.submitInProgress)
        model.submit(emptyList()) { assertEquals(id, it.id); assertEquals("Mi ejercicio", it.name) }
        assertTrue(model.uiState.value.submitInProgress)
        model.submit(emptyList()) { fail("Duplicate completion") }
        model.changeText(ExerciseTextField.NAME, "stale")
        assertEquals(" Mi ejercicio ", model.uiState.value.name)
    }

    @Test fun deletingInstructionsNeverRemovesTheLastEditorAndUnknownIdsAreIgnored() {
        val model = validModel()
        val initial = model.uiState.value.instructions.single()
        model.removeInstruction(initial.id)
        assertEquals(listOf(initial), model.uiState.value.instructions)
        model.addInstruction()
        model.removeInstruction(initial.id)
        assertEquals(1, model.uiState.value.instructions.size)
        model.editInstruction("missing", "unrelated")
        assertEquals("", model.uiState.value.instructions.single().text)
    }
}

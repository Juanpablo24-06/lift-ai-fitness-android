package com.juan.lift.ui.screens.flows

import com.juan.lift.data.ExerciseEquipment
import com.juan.lift.data.TrackingMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCreationStateTest {
    @Test
    fun changingPrimaryMuscleRemovesItFromSecondaryMuscles() {
        val draft = ExerciseCreationState(secondaryMuscles = listOf("Pecho", "Tríceps"))
            .selectPrimaryMuscle("Pecho")

        assertEquals(listOf("Tríceps"), draft.secondaryMuscles)
    }

    @Test
    fun validationRequiresExplicitEquipmentAndRejectsDuplicateNames() {
        var draft = ExerciseCreationState(name = " Press de banca ", trackingMode = TrackingMode.WEIGHT_REPS)
            .selectPrimaryMuscle("Pecho")

        assertEquals("Selecciona el equipamiento.", draft.validate(emptyList()))
        draft = draft.copy(equipment = ExerciseEquipment.BARBELL_PLATES)
        assertEquals("Ya existe un ejercicio con ese nombre.", draft.validate(listOf("Press de banca")))
    }

    @Test
    fun suggestionsGuideWithoutRemovingTrackingOptions() {
        val suggestions = suggestedTrackingModes(ExerciseEquipment.CARDIO_MACHINE)

        assertTrue(TrackingMode.DISTANCE_DURATION in suggestions)
        assertTrue(TrackingMode.DURATION in suggestions)
        assertFalse(TrackingMode.WEIGHT_REPS in suggestions)
        assertEquals(8, TrackingMode.entries.size)
    }

    @Test
    fun draftOnlyRequiresExitConfirmationAfterUserDataExists() {
        var draft = ExerciseCreationState()

        assertFalse(draft.hasUserData())

        draft = draft.copy(instructions = listOf(draft.instructions[0].copy(text = "Mantén el abdomen firme")))

        assertTrue(draft.hasUserData())
    }

    @Test
    fun trackingExamplesDescribeExercisesInsteadOfSampleSetValues() {
        val example = trackingModeExample(TrackingMode.DISTANCE_DURATION)

        assertTrue(example.contains("Correr"))
        assertFalse(example.contains("series"))
    }
}

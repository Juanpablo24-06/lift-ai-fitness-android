package com.juan.lift.ui.screens.flows

import com.juan.lift.data.ExerciseEquipment
import com.juan.lift.data.TrackingMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseCreationDefaultsTest {
    @Test
    fun validationRejectsInvalidDefaultsForSelectedTrackingMode() {
        var draft = validDraft().copy(defaultSets = "0")

        assertEquals("Las series deben estar entre 1 y 20.", draft.validate(emptyList()))

        draft = draft.copy(defaultSets = "4", defaultReps = "")
        assertEquals("Las repeticiones deben estar entre 1 y 999.", draft.validate(emptyList()))

        draft = draft.copy(defaultReps = "10", restSeconds = "301")
        assertEquals("El descanso debe estar entre 5 y 300 segundos.", draft.validate(emptyList()))
    }

    @Test
    fun savedExerciseKeepsUsefulCreationDetailsAndDefaults() {
        val draft = validDraft().copy(
            description = "  Empuja con control y mantén los hombros estables.  ",
            difficulty = "Intermedio", defaultSets = "4", defaultReps = "8", restSeconds = "90",
            instructions = listOf(ExerciseInstructionDraft(text = "  Apoya bien los pies. ")),
        )

        val exercise = draft.toSavedExercise()

        assertEquals("Empuja con control y mantén los hombros estables.", exercise.description)
        assertEquals("Intermedio", exercise.difficulty)
        assertEquals(4, exercise.defaultSets)
        assertEquals("8", exercise.defaultReps)
        assertEquals(0, exercise.durationSeconds)
        assertEquals(90, exercise.restSeconds)
        assertEquals(listOf("Apoya bien los pies."), exercise.instructions)
    }

    @Test
    fun durationTrackingPersistsDurationAndDropsUnusedRepetitions() {
        val draft = validDraft().copy(trackingMode = TrackingMode.DURATION, defaultReps = "not used", durationSeconds = "75")

        assertEquals(null, draft.validate(emptyList()))
        val exercise = draft.toSavedExercise()

        assertEquals("", exercise.defaultReps)
        assertEquals(75, exercise.durationSeconds)
    }

    private fun validDraft() = ExerciseCreationState(
        name = "Press controlado", equipment = ExerciseEquipment.DUMBBELLS,
        primaryMuscle = "Pecho", trackingMode = TrackingMode.WEIGHT_REPS,
    )
}

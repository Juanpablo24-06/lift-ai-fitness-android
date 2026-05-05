package com.example.app_de_ejercicios.config

import com.example.app_de_ejercicios.types.Difficulty
import com.example.app_de_ejercicios.types.Equipment
import com.example.app_de_ejercicios.types.ExerciseType
import com.example.app_de_ejercicios.types.MuscleGroup
import com.example.app_de_ejercicios.types.Restriction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseDatabaseTest {

    @Test
    fun library_has_enough_offline_movements_for_v1() {
        assertTrue(
            "Expected a useful offline library, actual size=${ExerciseDatabase.all.size}",
            ExerciseDatabase.all.size >= 20,
        )
    }

    @Test
    fun filter_by_restriction_keeps_only_compatible_exercises() {
        val filtered = ExerciseDatabase.filter(restrictions = listOf(Restriction.APTO_CASA))

        assertFalse(filtered.isEmpty())
        assertTrue(filtered.all { Restriction.APTO_CASA in it.safeFor })
    }

    @Test
    fun filter_by_muscle_group_keeps_only_matching_exercises() {
        val filtered = ExerciseDatabase.filter(muscleGroup = MuscleGroup.HOMBROS)

        assertFalse(filtered.isEmpty())
        assertTrue(filtered.all { MuscleGroup.HOMBROS in it.muscleGroups })
    }

    @Test
    fun filter_by_equipment_keeps_only_matching_exercises() {
        val filtered = ExerciseDatabase.filter(equipment = Equipment.MANCUERNAS)

        assertFalse(filtered.isEmpty())
        assertTrue(filtered.all { it.equipment == Equipment.MANCUERNAS })
    }

    @Test
    fun filter_by_type_keeps_only_matching_exercises() {
        val filtered = ExerciseDatabase.filter(type = ExerciseType.CORE)

        assertFalse(filtered.isEmpty())
        assertTrue(filtered.all { it.type == ExerciseType.CORE })
    }

    @Test
    fun filter_by_difficulty_keeps_only_matching_exercises() {
        val filtered = ExerciseDatabase.filter(difficulty = Difficulty.INTERMEDIO)

        assertFalse(filtered.isEmpty())
        assertTrue(filtered.all { it.difficulty == Difficulty.INTERMEDIO })
    }

    @Test
    fun filter_by_text_matches_accentless_search_terms() {
        val filtered = ExerciseDatabase.filter(query = "gluteos")

        assertTrue(filtered.any { it.id == "e05" })
        assertEquals(true, filtered.any { "Glúteos" in it.name })
    }
}

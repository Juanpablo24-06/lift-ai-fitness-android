package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogSnapshotTest {
    @Test
    fun combinedCatalogKeepsBaseExercisesAndAddsCustomExercises() {
        val custom = SavedExercise(
            id = "custom_core_breath",
            name = "Respiración de core",
            type = "Movilidad",
            mainMuscle = "Core",
            equipment = "Sin equipo",
            registerMethod = "Tiempo",
            restSeconds = 30,
            description = "Respiración controlada para activar el abdomen profundo.",
        )

        val catalog = exerciseCatalogSnapshot(listOf(custom))

        assertTrue(catalog.baseCount >= 100)
        assertEquals(BaseExercises.all.size + 1, catalog.totalCount)
        assertSame(custom, catalog.find(custom.id))
    }

    @Test
    fun combinedCatalogDeduplicatesByIdWithBaseExercisesFirst() {
        val base = BaseExercises.all.first()
        val duplicateCustom = base.copy(name = "Duplicado editable", isCustom = true)

        val catalog = exerciseCatalogSnapshot(listOf(duplicateCustom))

        assertEquals(BaseExercises.all.size, catalog.totalCount)
        assertEquals(base.name, catalog.find(base.id)?.name)
    }

    @Test
    fun combinedCatalogDeduplicatesCustomExercisesById() {
        val custom = SavedExercise(
            id = "custom_duplicate",
            name = "Press limpio",
            type = "Fuerza",
            mainMuscle = "Pecho",
            equipment = "Mancuernas",
            registerMethod = "Peso + repeticiones",
            restSeconds = 60,
        )

        val catalog = exerciseCatalogSnapshot(listOf(custom, custom.copy(name = "Press repetido")))

        assertEquals(BaseExercises.all.size + 1, catalog.totalCount)
        assertEquals(custom.name, catalog.find(custom.id)?.name)
    }

    @Test
    fun idLookupKeepsBasePriorityAndCombinedMap() {
        val base = BaseExercises.all.first()
        val custom = SavedExercise(
            id = "custom_lookup",
            name = "Lookup row",
            type = "Fuerza",
            mainMuscle = "Core",
            equipment = "Sin equipo",
            registerMethod = "Repeticiones",
            restSeconds = 30,
        )
        val catalog = exerciseCatalogSnapshot(listOf(base.copy(name = "No debe reemplazar"), custom))

        assertEquals(base.name, catalog.find(base.id)?.name)
        assertEquals(custom.name, catalog.find(custom.id)?.name)
        assertEquals(base.name, catalog.byId[base.id]?.name)
        assertEquals(custom.name, catalog.byId[custom.id]?.name)
    }

    @Test
    fun searchMatchesBaseAndCustomExercisesAccentInsensitively() {
        val custom = SavedExercise(
            id = "custom_gluteos",
            name = "Puente de glúteos lento",
            type = "Fuerza",
            mainMuscle = "Glúteos",
            equipment = "Sin equipo",
            registerMethod = "Repeticiones",
            restSeconds = 45,
            description = "Trabajo de glúteos con pausa arriba.",
        )

        val catalog = exerciseCatalogSnapshot(listOf(custom))
        val results = catalog.filterExercises(query = "gluteos", filter = "Todos")
        val muscleResults = catalog.filterExercises(query = "", filter = "Gluteos")

        assertTrue(results.any { it.id == custom.id })
        assertTrue(results.any { it.name.contains("glúteos", ignoreCase = true) || it.mainMuscle.contains("Glúteos") })
        assertTrue(muscleResults.any { it.id == custom.id })
    }

    @Test
    fun filterRespectsCategoryAndLimit() {
        val catalog = exerciseCatalogSnapshot(emptyList())

        val results = catalog.filterExercises(filter = "Sin equipo", limit = 5)

        assertEquals(5, results.size)
        assertTrue(results.all { it.equipment == "Sin equipo" })
    }

    @Test
    fun fastFilterMatchesSecondaryMusclesWithoutScanningSearchText() {
        val custom = SavedExercise(
            id = "custom_push_triceps",
            name = "Empuje cerrado",
            type = "Fuerza",
            mainMuscle = "Pecho",
            secondaryMuscles = "Tríceps, Hombros",
            equipment = "Sin equipo",
            registerMethod = "Repeticiones",
            restSeconds = 45,
        )
        val catalog = exerciseCatalogSnapshot(listOf(custom))

        val results = catalog.filterCustomExercises(filter = "Triceps", limit = 1)

        assertEquals(listOf(custom), results)
    }

    @Test
    fun emptyCatalogSnapshotIsReusedAcrossCallSites() {
        assertSame(exerciseCatalogSnapshot(emptyList()), exerciseCatalogSnapshot(emptyList()))
    }

    @Test
    fun customCatalogSnapshotIsReusedForSameListInstance() {
        val customExercises = listOf(
            SavedExercise(
                id = "custom_cache",
                name = "Cache press",
                type = "Fuerza",
                mainMuscle = "Pecho",
                equipment = "Mancuernas",
                registerMethod = "Peso + repeticiones",
                restSeconds = 60,
            ),
        )

        assertSame(exerciseCatalogSnapshot(customExercises), exerciseCatalogSnapshot(customExercises))
    }

    @Test
    fun prewarmingSearchIndexesDoesNotChangeSearchResults() {
        val custom = SavedExercise(
            id = "custom_prewarm",
            name = "Remo controlado",
            type = "Fuerza",
            mainMuscle = "Espalda",
            equipment = "Mancuernas",
            registerMethod = "Peso + repeticiones",
            restSeconds = 60,
        )
        val catalog = exerciseCatalogSnapshot(listOf(custom))
        val before = catalog.filterCustomExercises(query = "remo", filter = "Espalda", limit = 8)

        catalog.prewarmSearchIndexes()
        val after = catalog.filterCustomExercises(query = "remo", filter = "Espalda", limit = 8)

        assertEquals(before, after)
        assertTrue(after.any { it.id == custom.id })
    }
}

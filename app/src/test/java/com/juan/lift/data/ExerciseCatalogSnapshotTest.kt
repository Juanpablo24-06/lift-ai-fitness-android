package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        catalog.prewarmLookupData()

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

    @Test
    fun directSearchRanksExactExerciseNameBeforeDescriptionMatches() {
        val exact = SavedExercise(
            id = "exact_row",
            name = "Remo controlado",
            type = "Fuerza",
            mainMuscle = "Espalda",
            equipment = "Mancuernas",
            registerMethod = "Peso + repeticiones",
            restSeconds = 60,
        )
        val descriptionOnly = exact.copy(
            id = "description_row",
            name = "Tirón sentado",
            description = "Variante de remo controlado para espalda.",
        )
        val catalog = ExerciseCatalogSnapshot(
            baseExercises = listOf(descriptionOnly, exact),
            customExercises = emptyList(),
        )

        val results = catalog.filterExercises(query = "remo controlado")

        assertEquals(exact.id, results.first().id)
    }

    @Test
    fun searchMatchesWordPrefixesButNotTextInsideAnotherWord() {
        val butterfly = SavedExercise(
            id = "butterfly",
            name = "Apertura en máquina",
            type = "Fuerza",
            mainMuscle = "Pecho",
            equipment = "Máquina",
            registerMethod = "Peso + repeticiones",
            restSeconds = 60,
            searchAliases = listOf("Butterfly"),
        )
        val buttKick = butterfly.copy(
            id = "butt_kick",
            name = "Talón al glúteo a una pierna",
            searchAliases = listOf("Single Leg Butt Kick"),
        )
        val catalog = ExerciseCatalogSnapshot(
            baseExercises = listOf(butterfly, buttKick),
            customExercises = emptyList(),
        )

        val results = catalog.filterExercises(query = "butt")

        assertTrue(results.any { it.id == buttKick.id })
        assertFalse(results.any { it.id == butterfly.id })
    }

    @Test
    fun catalogTrackingModesAreNotCollapsedToDuration() {
        val catalog = exerciseCatalogSnapshot(emptyList())
        val sitUp = catalog.baseExercises.first { it.id == "catalog_3_4_sit_up" }
        val machineCrunch = catalog.baseExercises.first { it.id == "catalog_ab_crunch_machine" }
        val timedStretch = catalog.baseExercises.first { it.id == "catalog_90_90_hamstring" }
        val verticalSwing = catalog.baseExercises.first { it.id == "catalog_vertical_swing" }
        val stationaryBike = catalog.baseExercises.first { it.id == "catalog_bicycling_stationary" }

        assertEquals(TrackingMode.BODYWEIGHT_REPS, sitUp.trackingMode)
        assertEquals(TrackingMode.WEIGHT_REPS, machineCrunch.trackingMode)
        assertEquals(TrackingMode.DURATION, timedStretch.trackingMode)
        assertEquals(TrackingMode.WEIGHT_REPS, verticalSwing.trackingMode)
        assertEquals(TrackingMode.DURATION_WEIGHT, stationaryBike.trackingMode)
    }
}

package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineExerciseEditingTest {
    @Test
    fun restFormattingMatchesRoutinePickerContract() {
        assertEquals("5 s", formatRoutineRest(5))
        assertEquals("55 s", formatRoutineRest(55))
        assertEquals("1 min", formatRoutineRest(60))
        assertEquals("1 min 5 s", formatRoutineRest(65))
        assertEquals("1 min 30 s", formatRoutineRest(90))
        assertEquals("2 min", formatRoutineRest(120))
        assertEquals("2 min 5 s", formatRoutineRest(125))
        assertEquals("5 min", formatRoutineRest(300))
    }

    @Test
    fun restNormalizationAndUpdatesStayWithinContract() {
        assertEquals(5, normalizeRoutineRestSeconds(0))
        assertEquals(60, normalizeRoutineRestSeconds(62))
        assertEquals(65, normalizeRoutineRestSeconds(63))
        assertEquals(300, normalizeRoutineRestSeconds(800))

        val item = RoutineExercise(
            exerciseId = "row",
            restSeconds = 60,
            setPlans = listOf(RoutineSetPlan(1, restSeconds = 60), RoutineSetPlan(2, restSeconds = 60)),
        ).withRoutineRestSeconds(93)

        assertEquals(95, item.restSeconds)
        assertEquals(listOf(95, 95), item.setPlans.map { it.restSeconds })
    }

    @Test
    fun compactRestFormattingUsesSecondsOrExactMinutesAndSeconds() {
        assertEquals("45s", formatRoutineRestCompact(45))
        assertEquals("1:00", formatRoutineRestCompact(60))
        assertEquals("1:30", formatRoutineRestCompact(90))
        assertEquals("2:00", formatRoutineRestCompact(120))
    }

    @Test
    fun movingPlansRenumbersWithoutLosingValues() {
        val item = RoutineExercise(
            exerciseId = "row",
            restSeconds = 75,
            setPlans = listOf(
                RoutineSetPlan(1, reps = "12", weightText = "8", restSeconds = 75),
                RoutineSetPlan(2, reps = "10", weightText = "10", restSeconds = 75),
                RoutineSetPlan(3, reps = "8", weightText = "12", restSeconds = 75),
            ),
        ).withMovedRoutineSetPlan(2, 0)

        assertEquals(listOf(1, 2, 3), item.setPlans.map { it.setNumber })
        assertEquals(listOf("8", "12", "10"), item.setPlans.map { it.reps })
        assertEquals(listOf("12", "8", "10"), item.setPlans.map { it.weightText })
    }

    @Test
    fun fieldVisibilityFollowsTrackingMode() {
        val reps = fieldsForTrackingMode(TrackingMode.BODYWEIGHT_REPS)
        assertTrue(reps.repetitions)
        assertFalse(reps.weight)

        val timed = fieldsForTrackingMode(TrackingMode.DURATION)
        assertTrue(timed.duration)
        assertFalse(timed.weight)

        val weighted = fieldsForTrackingMode(TrackingMode.WEIGHT_REPS)
        assertTrue(weighted.repetitions)
        assertTrue(weighted.weight)

        val resistance = fieldsForTrackingMode(TrackingMode.BODYWEIGHT_ASSISTED)
        assertTrue(resistance.repetitions)
        assertTrue(resistance.assistance)

        val durationWeight = fieldsForTrackingMode(TrackingMode.DURATION_WEIGHT)
        assertTrue(durationWeight.duration)
        assertTrue(durationWeight.weight)

        val distanceDuration = fieldsForTrackingMode(TrackingMode.DISTANCE_DURATION)
        assertTrue(distanceDuration.distance)
        assertTrue(distanceDuration.duration)

        val weightDistance = fieldsForTrackingMode(TrackingMode.WEIGHT_DISTANCE)
        assertTrue(weightDistance.weight)
        assertTrue(weightDistance.distance)
    }

    @Test
    fun catalogTrackingModeKeepsWeightedAndBodyweightFieldsDistinct() {
        val weighted = BaseExercises.all.first {
            it.type == "Fuerza" && it.equipment == "Mancuernas" &&
                !it.defaultReps.contains("seg", ignoreCase = true) &&
                !it.defaultReps.contains("min", ignoreCase = true)
        }
        val bodyweight = BaseExercises.all.first {
            it.type == "Fuerza" && it.equipment == "Sin equipo" &&
                !it.defaultReps.contains("seg", ignoreCase = true) &&
                !it.defaultReps.contains("min", ignoreCase = true)
        }
        val resistance = BaseExercises.all.first {
            it.equipment == "Banda elástica" &&
                !it.defaultReps.contains("seg", ignoreCase = true) &&
                !it.defaultReps.contains("min", ignoreCase = true)
        }

        assertEquals(TrackingMode.WEIGHT_REPS, weighted.trackingMode)
        assertEquals(TrackingMode.BODYWEIGHT_REPS, bodyweight.trackingMode)
        assertEquals(TrackingMode.BODYWEIGHT_ASSISTED, resistance.trackingMode)
    }

    @Test
    fun editorSummaryRestoresMissingRepetitionsAndKeepsWeightUnitVisible() {
        val exercise = SavedExercise(
            id = "weighted",
            name = "Press",
            type = "Fuerza",
            mainMuscle = "Pecho",
            equipment = "Mancuernas",
            registerMethod = "Peso + repeticiones",
            restSeconds = 60,
            trackingMode = TrackingMode.WEIGHT_REPS,
        )
        val item = RoutineExercise(
            exerciseId = exercise.id,
            reps = "12",
            restSeconds = 60,
            setPlans = listOf(
                RoutineSetPlan(1, reps = "", weightText = "14 kg"),
                RoutineSetPlan(2, reps = "", weightText = "14"),
            ),
        )

        assertEquals("2 series · 12 reps · 14 kg · 1 min", item.editorSummary(exercise))
    }

    @Test
    fun weightedSummaryShowsKgEvenBeforeAWeightIsEntered() {
        val exercise = SavedExercise(
            id = "weighted_empty",
            name = "Remo",
            type = "Fuerza",
            mainMuscle = "Espalda",
            equipment = "Mancuernas",
            registerMethod = "Peso + repeticiones",
            restSeconds = 60,
            trackingMode = TrackingMode.WEIGHT_REPS,
        )

        assertTrue(RoutineExercise(exerciseId = exercise.id).editorSummary(exercise).contains("kg"))
    }
}

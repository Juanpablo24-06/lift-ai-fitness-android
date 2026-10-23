package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActiveWorkoutDraftMutationTest {
    private val catalog = ExerciseCatalogSnapshot(
        baseExercises = listOf(
            exercise("press", TrackingMode.WEIGHT_REPS),
            exercise("plank", TrackingMode.DURATION),
        ),
        customExercises = emptyList(),
    )

    @Test
    fun movingExerciseRemapsDraftsNotesAndExpandedSet() {
        val items = listOf(
            RoutineExercise("press", sets = 2),
            RoutineExercise("plank", sets = 1, reps = "", durationSeconds = 45),
        )
        val result = ActiveWorkoutDraft(
            exercises = items,
            drafts = mapOf(
                WorkoutSetKey(0, 0) to WorkoutSetDraft(weight = "20", repetitions = "10"),
                WorkoutSetKey(0, 1) to WorkoutSetDraft(weight = "22", repetitions = "8"),
                WorkoutSetKey(1, 0) to WorkoutSetDraft(durationSeconds = "45"),
            ),
            notes = mapOf(0 to "Press", 1 to "Plancha"),
            expandedSet = WorkoutSetKey(1, 0),
        ).moveExercise(fromIndex = 1, toIndex = 0)

        assertEquals(listOf("plank", "press"), result.exercises.map { it.exerciseId })
        assertEquals("45", result.drafts.getValue(WorkoutSetKey(0, 0)).durationSeconds)
        assertEquals("20", result.drafts.getValue(WorkoutSetKey(1, 0)).weight)
        assertEquals("Plancha", result.notes.getValue(0))
        assertEquals(WorkoutSetKey(0, 0), result.expandedSet)
    }

    @Test
    fun removingSetShiftsFollowingValuesAndSelection() {
        val item = RoutineExercise("press", setPlans = listOf(
            RoutineSetPlan(setNumber = 1, reps = "10"),
            RoutineSetPlan(setNumber = 2, reps = "8"),
            RoutineSetPlan(setNumber = 3, reps = "6"),
        ))
        val result = ActiveWorkoutDraft(
            exercises = listOf(item),
            drafts = mapOf(
                WorkoutSetKey(0, 0) to WorkoutSetDraft(repetitions = "10"),
                WorkoutSetKey(0, 1) to WorkoutSetDraft(repetitions = "8", completed = true),
                WorkoutSetKey(0, 2) to WorkoutSetDraft(repetitions = "6"),
            ),
            notes = emptyMap(),
            expandedSet = WorkoutSetKey(0, 2),
        ).removeSet(0, 1)

        assertEquals(2, result.exercises.single().effectiveSetPlans().size)
        assertEquals("6", result.drafts.getValue(WorkoutSetKey(0, 1)).repetitions)
        assertTrue(result.drafts.getValue(WorkoutSetKey(0, 1)).completed.not())
        assertEquals(WorkoutSetKey(0, 1), result.expandedSet)
    }

    @Test
    fun movingSetKeepsPlansDraftsAndExpandedSelectionTogether() {
        val first = RoutineSetPlan(setNumber = 1, reps = "10", weightText = "20")
        val second = RoutineSetPlan(setNumber = 2, reps = "8", weightText = "22")
        val third = RoutineSetPlan(setNumber = 3, reps = "6", weightText = "24")
        val otherItem = RoutineExercise("plank", sets = 1, durationSeconds = 45)
        val source = ActiveWorkoutDraft(
            exercises = listOf(
                RoutineExercise("press", setPlans = listOf(first, second, third)),
                otherItem,
            ),
            drafts = mapOf(
                WorkoutSetKey(0, 0) to WorkoutSetDraft(weight = "20", repetitions = "10"),
                WorkoutSetKey(0, 1) to WorkoutSetDraft(weight = "22", repetitions = "8", completed = true),
                WorkoutSetKey(0, 2) to WorkoutSetDraft(weight = "24", repetitions = "6"),
                WorkoutSetKey(1, 0) to WorkoutSetDraft(durationSeconds = "45", completed = true),
            ),
            notes = mapOf(0 to "Press", 1 to "Plancha"),
            expandedSet = WorkoutSetKey(0, 0),
        )

        val result = source.moveSet(exerciseIndex = 0, fromIndex = 0, toIndex = 2)

        assertEquals(listOf("22", "24", "20"), result.exercises[0].effectiveSetPlans().map { it.weightText })
        assertEquals(listOf(1, 2, 3), result.exercises[0].effectiveSetPlans().map { it.setNumber })
        assertEquals("10", result.drafts.getValue(WorkoutSetKey(0, 2)).repetitions)
        assertTrue(result.drafts.getValue(WorkoutSetKey(0, 0)).completed)
        assertEquals(WorkoutSetDraft(durationSeconds = "45", completed = true), result.drafts.getValue(WorkoutSetKey(1, 0)))
        assertEquals(mapOf(0 to "Press", 1 to "Plancha"), result.notes)
        assertEquals(WorkoutSetKey(0, 2), result.expandedSet)
    }

    @Test
    fun addSetCopiesLastPlanWithoutChangingTemplate() {
        val item = RoutineExercise("press", setPlans = listOf(RoutineSetPlan(setNumber = 1, reps = "10", weightText = "20")))
        val source = ActiveWorkoutDraft(
            exercises = listOf(item),
            drafts = initialWorkoutSetDrafts(listOf(item), catalog),
            notes = emptyMap(),
        )
        val result = source.addSet(0, catalog.find("press"))

        assertEquals(1, source.exercises.single().effectiveSetPlans().size)
        assertEquals(2, result.exercises.single().effectiveSetPlans().size)
        assertEquals("20", result.drafts.getValue(WorkoutSetKey(0, 1)).weight)
        assertFalse(result.drafts.getValue(WorkoutSetKey(0, 1)).completed)
    }

    @Test
    fun invalidReorderKeepsAllState() {
        val drafts = mapOf(WorkoutSetKey(0, 0) to WorkoutSetDraft(completed = true))
        val notes = mapOf(0 to "nota")
        val result = reindexAfterExerciseMove(1, 0, 2, drafts, notes, WorkoutSetKey(0, 0))

        assertEquals(drafts, result.drafts)
        assertEquals(notes, result.notes)
        assertEquals(WorkoutSetKey(0, 0), result.expandedSet)
    }

    @Test
    fun destructiveMutationsKeepMinimumExerciseAndSet() {
        val onlyItem = RoutineExercise("press", sets = 1)
        val source = ActiveWorkoutDraft(
            exercises = listOf(onlyItem),
            drafts = mapOf(WorkoutSetKey(0, 0) to WorkoutSetDraft(repetitions = "10")),
            notes = mapOf(0 to "nota"),
        )

        assertEquals(source, source.removeExercise(0))
        assertEquals(source, source.removeSet(0, 0))
    }

    private fun exercise(id: String, mode: TrackingMode) = SavedExercise(
        id = id,
        name = id,
        type = "Fuerza",
        mainMuscle = "General",
        equipment = "Ninguno",
        registerMethod = mode.name,
        restSeconds = 60,
        trackingMode = mode,
    )
}

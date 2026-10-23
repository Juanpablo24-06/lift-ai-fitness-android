package com.juan.lift.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoutineSelectionTest {
    private val monday = LocalDate.of(2026, 8, 24)

    @Test
    fun returnsPrimaryRoutineWhenItIsPlannedForTheDate() {
        val first = routine("first", setOf(1))
        val primary = routine("primary", setOf(1, 3))
        val state = LiftAppState(routines = listOf(first, primary), activeRoutineId = primary.id)

        assertEquals(primary, state.routineForDate(monday))
    }

    @Test
    fun fallsBackToAnotherActiveRoutinePlannedForToday() {
        val restingPrimary = routine("resting", setOf(2))
        val mondayRoutine = routine("monday", setOf(1))
        val state = LiftAppState(routines = listOf(restingPrimary, mondayRoutine), activeRoutineId = restingPrimary.id)

        assertEquals(mondayRoutine, state.routineForDate(monday))
    }

    @Test
    fun returnsNullOnRecoveryDay() {
        val state = LiftAppState(routines = listOf(routine("tuesday", setOf(2))), activeRoutineId = "tuesday")

        assertNull(state.routineForDate(monday))
    }

    @Test
    fun ignoresAnIncompleteRoutineEvenWhenItIsEnabledForToday() {
        val incomplete = routine("incomplete", setOf(1)).copy(exercises = emptyList())
        val ready = routine("ready", setOf(1))
        val state = LiftAppState(routines = listOf(incomplete, ready), activeRoutineId = incomplete.id)

        assertEquals(ready, state.routineForDate(monday))
    }

    @Test
    fun persistedSessionKeepsItsOriginalRoutineEvenWhenAnotherPlanIsActive() {
        val original = routine("original", setOf(1)).copy(isEnabled = false)
        val current = routine("current", setOf(1))
        val state = LiftAppState(routines = listOf(original, current), activeRoutineId = current.id)

        assertEquals(original, state.routineForSession(original.id))
        assertNull(state.routineForSession("missing"))
    }

    private fun routine(id: String, days: Set<Int>) = SavedRoutine(
        id = id,
        name = id,
        objective = "",
        level = "",
        daysPerWeek = days.size,
        durationMinutes = 30,
        trainingDays = days,
        suggestedTime = "",
        exercises = listOf(RoutineExercise("exercise")),
        restSeconds = 60,
        isEnabled = true,
    )
}

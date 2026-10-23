package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SessionProgressTest {
    @Test
    fun zeroSeriesDoNotCreatePlannedProgress() {
        val item = RoutineExercise(exerciseId = "empty", sets = 0, setPlans = emptyList())

        assertEquals(0, totalPlannedSetCount(listOf(item)))
        assertEquals(0f, sessionCompletionFraction(listOf(item), emptyList()))
    }
}

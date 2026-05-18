package com.example.app_de_ejercicios.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EthosMetricsTest {
    @Test
    fun weeklyStatusAlignsMondayToSundayWithActualDates() {
        val monday = LocalDate.of(2026, 5, 11)
        val routine = routine(trainingDays = setOf(1, 3))
        val state = EthosAppState(
            routines = listOf(routine),
            sessions = listOf(WorkoutSession("s1", routine.id, monday.toString(), 40, 3)),
        )

        val week = weeklyTrainingStatus(state, referenceDate = monday.plusDays(2))

        assertEquals(listOf("L", "M", "X", "J", "V", "S", "D"), week.map { it.label })
        assertEquals(monday, week.first().date)
        assertTrue(week[0].completed)
        assertFalse(week[1].planned)
        assertTrue(week[2].planned)
    }

    @Test
    fun progressSummaryUsesOnlyStoredSessions() {
        val monday = LocalDate.of(2026, 5, 11)
        val sessions = listOf(
            WorkoutSession("s1", "r1", monday.toString(), 30, 2, completedSets = 6, completedReps = 60),
            WorkoutSession("s2", "r1", monday.plusDays(1).toString(), 40, 3, completedSets = 9, completedReps = 90),
        )

        val summary = progressSummary(EthosAppState(sessions = sessions), referenceDate = monday.plusDays(2))

        assertEquals(2, summary.totalSessions)
        assertEquals(70, summary.totalMinutes)
        assertEquals(2, summary.sessionsThisWeek)
        assertEquals(15, summary.completedSets)
        assertEquals(150, summary.completedReps)
        assertEquals(2, summary.currentStreak)
    }

    @Test
    fun sessionBuilderAggregatesSetLogsWithoutChangingRoutineTemplate() {
        val session = buildWorkoutSessionFromLogs(
            routineId = "r1",
            date = "2026-05-11",
            minutes = 22,
            rawLogs = listOf(
                WorkoutExerciseLog(
                    exerciseId = "push",
                    setLogs = listOf(WorkoutSetLog(1, repsCompleted = 10, weightText = "8 kg", restSeconds = 60)),
                ),
                WorkoutExerciseLog(
                    exerciseId = "push",
                    setLogs = listOf(WorkoutSetLog(2, repsCompleted = 8, weightText = "9 kg", restSeconds = 75)),
                ),
                WorkoutExerciseLog(
                    exerciseId = "plank",
                    section = RoutineExerciseSection.WARMUP,
                    setLogs = listOf(WorkoutSetLog(1, durationSeconds = 45, restSeconds = 20)),
                ),
            ),
        )

        assertEquals(2, session.completedExercises)
        assertEquals(3, session.completedSets)
        assertEquals(18, session.completedReps)
        assertEquals(2, session.exerciseLogs.first { it.exerciseId == "push" }.setLogs.size)
        assertEquals(45, session.exerciseLogs.first { it.exerciseId == "plank" }.durationSeconds)
    }

    private fun routine(trainingDays: Set<Int>) = SavedRoutine(
        id = "r1",
        name = "Base",
        objective = "Fuerza",
        level = "Principiante",
        daysPerWeek = trainingDays.size,
        durationMinutes = 45,
        trainingDays = trainingDays,
        suggestedTime = "07:30",
        exercises = listOf(RoutineExercise("base_sentadilla_goblet")),
        restSeconds = 60,
    )
}

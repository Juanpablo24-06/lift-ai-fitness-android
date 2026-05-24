package com.juan.lift.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiftMetricsTest {
    @Test
    fun weeklyStatusAlignsMondayToSundayWithActualDates() {
        val monday = LocalDate.of(2026, 5, 11)
        val routine = routine(trainingDays = setOf(1, 3))
        val state = LiftAppState(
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
    fun weeklyStatusClassifiesDoneExtraPendingMissedAndEmptyDays() {
        val monday = LocalDate.of(2026, 5, 11)
        val saturday = monday.plusDays(5)
        val routine = routine(trainingDays = setOf(1, 3, 7), durationMinutes = 35)
        val state = LiftAppState(
            routines = listOf(routine),
            sessions = listOf(
                WorkoutSession("s1", routine.id, monday.toString(), 40, 3),
                WorkoutSession("s2", routine.id, monday.toString(), 5, 1),
                WorkoutSession("s3", "free", monday.plusDays(1).toString(), 22, 0),
            ),
        )

        val week = weeklyTrainingStatus(state, referenceDate = saturday)

        assertEquals(WeekDayTrainingState.DONE, week[0].trainingState(saturday))
        assertEquals(45, week[0].actualMinutes)
        assertEquals(45, week[0].displayMinutes(saturday))
        assertTrue(week[0].completed)

        assertEquals(WeekDayTrainingState.EXTRA, week[1].trainingState(saturday))
        assertEquals(22, week[1].actualMinutes)
        assertEquals(22, week[1].displayMinutes(saturday))
        assertTrue(week[1].extra)

        assertEquals(WeekDayTrainingState.MISSED, week[2].trainingState(saturday))
        assertEquals(35, week[2].plannedMinutes)
        assertEquals(35, week[2].displayMinutes(saturday))
        assertTrue(week[2].missed(saturday))

        assertEquals(WeekDayTrainingState.EMPTY, week[3].trainingState(saturday))
        assertEquals(0, week[3].displayMinutes(saturday))

        assertEquals(WeekDayTrainingState.PENDING, week[6].trainingState(saturday))
        assertEquals(35, week[6].plannedMinutes)
        assertEquals(35, week[6].displayMinutes(saturday))
        assertTrue(week[6].pending(saturday))
    }

    @Test
    fun progressSummaryUsesOnlyStoredSessions() {
        val monday = LocalDate.of(2026, 5, 11)
        val sessions = listOf(
            WorkoutSession("s1", "r1", monday.toString(), 30, 2, completedSets = 6, completedReps = 60),
            WorkoutSession("s2", "r1", monday.plusDays(1).toString(), 40, 3, completedSets = 9, completedReps = 90),
        )

        val summary = progressSummary(LiftAppState(sessions = sessions), referenceDate = monday.plusDays(2))

        assertEquals(2, summary.totalSessions)
        assertEquals(70, summary.totalMinutes)
        assertEquals(2, summary.sessionsThisWeek)
        assertEquals(15, summary.completedSets)
        assertEquals(150, summary.completedReps)
        assertEquals(1, summary.currentStreak)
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

    @Test
    fun routineDefaultsDoNotMergeRepRangesIntoLargeNumbers() {
        val exercise = SavedExercise(
            id = "range",
            name = "Dominada",
            type = "Fuerza",
            mainMuscle = "Espalda",
            equipment = "Barra",
            registerMethod = "Repeticiones",
            restSeconds = 90,
            defaultReps = "6-8",
            trackingMode = TrackingMode.REPS,
        )

        val routineExercise = buildRoutineExercise(exercise, RoutineExerciseSection.MAIN)

        assertEquals("8", routineExercise.reps)
        assertEquals(listOf("8", "8", "8"), routineExercise.setPlans.map { it.reps })
    }

    @Test
    fun routineDefaultsIgnoreRpeAsRepCount() {
        val exercise = SavedExercise(
            id = "rpe",
            name = "Flexiones",
            type = "Fuerza",
            mainMuscle = "Pecho",
            equipment = "Sin equipo",
            registerMethod = "Repeticiones",
            restSeconds = 60,
            defaultReps = "RPE 8",
            trackingMode = TrackingMode.REPS,
        )

        val routineExercise = buildRoutineExercise(exercise, RoutineExerciseSection.MAIN)

        assertEquals("12", routineExercise.reps)
    }

    @Test
    fun sessionProgressUsesCompletedSetsInsteadOfCurrentExerciseIndex() {
        val routineItems = listOf(
            RoutineExercise("push", setPlans = listOf(RoutineSetPlan(1), RoutineSetPlan(2))),
            RoutineExercise("row", setPlans = listOf(RoutineSetPlan(1), RoutineSetPlan(2))),
        )
        val logs = listOf(
            WorkoutExerciseLog(
                exerciseId = "push",
                setLogs = listOf(WorkoutSetLog(1, completed = true)),
            ),
        )

        assertEquals(4, totalPlannedSetCount(routineItems))
        assertEquals(1, completedLoggedSetCount(logs))
        assertEquals(0.25f, sessionCompletionFraction(routineItems, logs), 0.001f)
    }

    @Test
    fun sessionProgressUsesEffectiveSetPlansForLegacyRoutineItems() {
        val legacyItem = RoutineExercise(
            exerciseId = "legacy_push",
            sets = 3,
            reps = "10",
            setPlans = emptyList(),
        )
        val updatedItem = RoutineExercise(
            exerciseId = "weighted_row",
            sets = 1,
            setPlans = listOf(
                RoutineSetPlan(setNumber = 2, reps = "8"),
                RoutineSetPlan(setNumber = 1, reps = "10"),
            ),
        )

        assertEquals(listOf(1, 2, 3), legacyItem.effectiveSetPlans().map { it.setNumber })
        assertEquals(listOf("10", "10", "10"), legacyItem.effectiveSetPlans().map { it.reps })
        assertEquals(listOf(1, 2), updatedItem.effectiveSetPlans().map { it.setNumber })
        assertEquals(5, totalPlannedSetCount(listOf(legacyItem, updatedItem)))
    }

    @Test
    fun weeklyStreakCountsCompletedWeeks() {
        val monday = LocalDate.of(2026, 5, 11)
        val state = LiftAppState(
            sessions = listOf(
                WorkoutSession("s1", "r1", monday.toString(), 30, 2),
                WorkoutSession("s2", "r1", monday.minusWeeks(1).plusDays(2).toString(), 35, 2),
                WorkoutSession("s3", "r1", monday.minusWeeks(3).toString(), 40, 2),
            ),
        )

        val rows = weeklyStreakRows(state, referenceDate = monday, weeks = 4)

        assertEquals(2, weeklyTrainingStreak(state, referenceDate = monday))
        assertEquals(listOf(true, true, false, true), rows.map { it.completed })
    }

    private fun routine(trainingDays: Set<Int>, durationMinutes: Int = 45) = SavedRoutine(
        id = "r1",
        name = "Base",
        objective = "Fuerza",
        level = "Principiante",
        daysPerWeek = trainingDays.size,
        durationMinutes = durationMinutes,
        trainingDays = trainingDays,
        suggestedTime = "07:30",
        exercises = listOf(RoutineExercise("base_sentadilla_goblet")),
        restSeconds = 60,
    )
}

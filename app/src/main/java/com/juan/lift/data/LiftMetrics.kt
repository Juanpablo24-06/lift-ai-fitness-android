package com.juan.lift.data

import androidx.compose.runtime.Immutable
import java.time.LocalDate

@Immutable
data class WeekDayStatus(
    val label: String,
    val date: LocalDate,
    val plannedRoutineIds: Set<String>,
    val completedRoutineIds: Set<String>,
    val plannedMinutes: Int = 0,
    val actualMinutes: Int = 0,
) {
    val planned: Boolean get() = plannedRoutineIds.isNotEmpty()
    val completed: Boolean get() = planned && actualMinutes > 0
    val extra: Boolean get() = !planned && actualMinutes > 0
    fun pending(today: LocalDate): Boolean = planned && actualMinutes == 0 && !date.isBefore(today)
    fun missed(today: LocalDate): Boolean = planned && date.isBefore(today) && actualMinutes == 0
    fun displayMinutes(today: LocalDate): Int = when {
        actualMinutes > 0 -> actualMinutes
        planned -> plannedMinutes
        else -> 0
    }
    fun trainingState(today: LocalDate): WeekDayTrainingState = when {
        completed -> WeekDayTrainingState.DONE
        extra -> WeekDayTrainingState.EXTRA
        pending(today) -> WeekDayTrainingState.PENDING
        missed(today) -> WeekDayTrainingState.MISSED
        else -> WeekDayTrainingState.EMPTY
    }
}

@Immutable
enum class WeekDayTrainingState { DONE, PENDING, EXTRA, MISSED, EMPTY }

@Immutable
data class ProgressSummary(
    val totalSessions: Int,
    val totalMinutes: Int,
    val sessionsThisWeek: Int,
    val minutesThisWeek: Int,
    val currentStreak: Int,
    val completedExercises: Int,
    val completedSets: Int,
    val completedReps: Int,
    val lastSession: WorkoutSession?,
)

@Immutable
data class WeeklyStreakRow(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val sessionCount: Int,
    val minutes: Int,
) {
    val completed: Boolean get() = sessionCount > 0
}

fun weeklyTrainingStatus(
    state: LiftAppState,
    referenceDate: LocalDate = LocalDate.now(),
): List<WeekDayStatus> {
    val monday = referenceDate.minusDays((referenceDate.dayOfWeek.value - 1).toLong())
    val labels = listOf("L", "M", "X", "J", "V", "S", "D")
    val sessionsByDate = mutableMapOf<LocalDate, MutableList<WorkoutSession>>()
    state.sessions.forEach { session ->
        val date = session.date.toIsoDateOrNull() ?: return@forEach
        sessionsByDate.getOrPut(date) { mutableListOf() } += session
    }

    return labels.mapIndexed { index, label ->
        val date = monday.plusDays(index.toLong())
        val plannedRoutineIds = mutableSetOf<String>()
        var plannedMinutes = 0
        state.routines.forEach { routine ->
            if (routine.isActiveOn(date) && date.dayOfWeek.value in routine.trainingDays) {
                plannedRoutineIds += routine.id
                plannedMinutes += routine.durationMinutes.coerceAtLeast(0)
            }
        }
        val sessions = sessionsByDate[date].orEmpty()
        WeekDayStatus(
            label = label,
            date = date,
            plannedRoutineIds = plannedRoutineIds,
            completedRoutineIds = sessions.map { it.routineId }.toSet(),
            plannedMinutes = plannedMinutes,
            actualMinutes = sessions.sumOf { it.minutes.coerceAtLeast(0) },
        )
    }
}

fun progressSummary(
    state: LiftAppState,
    referenceDate: LocalDate = LocalDate.now(),
): ProgressSummary {
    val monday = referenceDate.minusDays((referenceDate.dayOfWeek.value - 1).toLong())
    val sunday = monday.plusDays(6)
    var totalMinutes = 0
    var sessionsThisWeek = 0
    var minutesThisWeek = 0
    var completedExercises = 0
    var completedSets = 0
    var completedReps = 0
    var lastSession: WorkoutSession? = null
    var lastSessionDate: LocalDate? = null

    state.sessions.forEach { session ->
        totalMinutes += session.minutes
        completedExercises += session.completedExercises
        completedSets += session.completedSets.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.completedSetCount() }
        completedReps += session.completedReps.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.completedRepCount() }

        val date = session.date.toIsoDateOrNull()
        if (date != null) {
            if (!date.isBefore(monday) && !date.isAfter(sunday)) {
                sessionsThisWeek += 1
                minutesThisWeek += session.minutes
            }
            if (lastSessionDate == null || date.isAfter(lastSessionDate)) {
                lastSessionDate = date
                lastSession = session
            }
        }
    }

    return ProgressSummary(
        totalSessions = state.sessions.size,
        totalMinutes = totalMinutes,
        sessionsThisWeek = sessionsThisWeek,
        minutesThisWeek = minutesThisWeek,
        currentStreak = weeklyTrainingStreak(state, referenceDate),
        completedExercises = completedExercises,
        completedSets = completedSets,
        completedReps = completedReps,
        lastSession = lastSession,
    )
}

fun weeklyStreakRows(
    state: LiftAppState,
    referenceDate: LocalDate = LocalDate.now(),
    weeks: Int = 8,
): List<WeeklyStreakRow> {
    val currentMonday = referenceDate.minusDays((referenceDate.dayOfWeek.value - 1).toLong())
    val rowCount = weeks.coerceAtLeast(1)
    val rows = List(rowCount) { offset ->
        val start = currentMonday.minusWeeks(offset.toLong())
        MutableWeeklyStreakRow(start = start, end = start.plusDays(6))
    }
    val oldest = rows.last().start

    state.sessions.forEach { session ->
        val date = session.date.toIsoDateOrNull() ?: return@forEach
        if (date.isBefore(oldest) || date.isAfter(referenceDate)) return@forEach
        val offset = ((currentMonday.toEpochDay() - date.minusDays((date.dayOfWeek.value - 1).toLong()).toEpochDay()) / 7).toInt()
        val row = rows.getOrNull(offset) ?: return@forEach
        row.sessionCount += 1
        row.minutes += session.minutes
    }

    return rows.map { row ->
        WeeklyStreakRow(
            weekStart = row.start,
            weekEnd = row.end,
            sessionCount = row.sessionCount,
            minutes = row.minutes,
        )
    }
}

fun weeklyTrainingStreak(
    state: LiftAppState,
    referenceDate: LocalDate = LocalDate.now(),
): Int = weeklyStreakRows(state, referenceDate, weeks = 16)
    .takeWhile { it.completed }
    .count()

private data class MutableWeeklyStreakRow(
    val start: LocalDate,
    val end: LocalDate,
    var sessionCount: Int = 0,
    var minutes: Int = 0,
)

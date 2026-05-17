package com.example.app_de_ejercicios.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class WeekDayStatus(
    val label: String,
    val date: LocalDate,
    val plannedRoutineIds: Set<String>,
    val completedRoutineIds: Set<String>,
) {
    val planned: Boolean get() = plannedRoutineIds.isNotEmpty()
    val completed: Boolean get() = planned && completedRoutineIds.any { it in plannedRoutineIds }
    fun missed(today: LocalDate): Boolean = planned && date.isBefore(today) && !completed
}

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

fun weeklyTrainingStatus(
    state: EthosAppState,
    referenceDate: LocalDate = LocalDate.now(),
): List<WeekDayStatus> {
    val monday = referenceDate.minusDays((referenceDate.dayOfWeek.value - 1).toLong())
    val labels = listOf("L", "M", "X", "J", "V", "S", "D")
    val completedByDate = state.sessions
        .mapNotNull { session -> session.date.toIsoDateOrNull()?.let { date -> date to session.routineId } }
        .groupBy({ it.first }, { it.second })

    return labels.mapIndexed { index, label ->
        val date = monday.plusDays(index.toLong())
        val plannedRoutineIds = state.routines
            .filter { routine -> routine.isActiveOn(date) && date.dayOfWeek.value in routine.trainingDays }
            .map { it.id }
            .toSet()
        WeekDayStatus(
            label = label,
            date = date,
            plannedRoutineIds = plannedRoutineIds,
            completedRoutineIds = completedByDate[date].orEmpty().toSet(),
        )
    }
}

fun progressSummary(
    state: EthosAppState,
    referenceDate: LocalDate = LocalDate.now(),
): ProgressSummary {
    val monday = referenceDate.minusDays((referenceDate.dayOfWeek.value - 1).toLong())
    val sunday = monday.plusDays(6)
    val sessionsWithDate = state.sessions.mapNotNull { session ->
        session.date.toIsoDateOrNull()?.let { date -> date to session }
    }
    val weekSessions = sessionsWithDate
        .filter { (date, _) -> !date.isBefore(monday) && !date.isAfter(sunday) }
        .map { it.second }
    val lastSession = sessionsWithDate.maxByOrNull { it.first }?.second
    return ProgressSummary(
        totalSessions = state.sessions.size,
        totalMinutes = state.sessions.sumOf { it.minutes },
        sessionsThisWeek = weekSessions.size,
        minutesThisWeek = weekSessions.sumOf { it.minutes },
        currentStreak = currentTrainingStreak(sessionsWithDate.map { it.first }),
        completedExercises = state.sessions.sumOf { it.completedExercises },
        completedSets = state.sessions.sumOf { session ->
            session.completedSets.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.completedSetCount() }
        },
        completedReps = state.sessions.sumOf { session ->
            session.completedReps.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.completedRepCount() }
        },
        lastSession = lastSession,
    )
}

private fun currentTrainingStreak(dates: List<LocalDate>): Int {
    val uniqueDates = dates.distinct().sortedDescending()
    if (uniqueDates.isEmpty()) return 0
    var streak = 1
    var previous = uniqueDates.first()
    uniqueDates.drop(1).forEach { date ->
        val gap = ChronoUnit.DAYS.between(date, previous)
        if (gap == 1L) {
            streak += 1
            previous = date
        } else if (gap > 1L) {
            return streak
        }
    }
    return streak
}

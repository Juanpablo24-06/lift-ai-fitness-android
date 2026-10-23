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
    fun displayMinutes(today: LocalDate): Int = when {
        actualMinutes > 0 -> actualMinutes
        pending(today) -> plannedMinutes
        else -> 0
    }
    fun trainingState(today: LocalDate): WeekDayTrainingState = when {
        completed -> WeekDayTrainingState.DONE
        extra -> WeekDayTrainingState.EXTRA
        pending(today) -> WeekDayTrainingState.PENDING
        else -> WeekDayTrainingState.EMPTY
    }
}

@Immutable
enum class WeekDayTrainingState { DONE, PENDING, EXTRA, EMPTY }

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
    val completedRoutineIds = List(7) { mutableSetOf<String>() }
    val actualMinutes = IntArray(7)
    state.sessions.forEach { session ->
        val date = session.date.toIsoDateOrNull() ?: return@forEach
        val offset = date.toEpochDay() - monday.toEpochDay()
        if (offset in 0L..6L) {
            val index = offset.toInt()
            completedRoutineIds[index] += session.routineId
            actualMinutes[index] += session.actualMinutes()
        }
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
        WeekDayStatus(
            label = label,
            date = date,
            plannedRoutineIds = plannedRoutineIds,
            completedRoutineIds = completedRoutineIds[index],
            plannedMinutes = plannedMinutes,
            actualMinutes = actualMinutes[index],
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
    val completedWeeks = mutableSetOf<Long>()

    state.sessions.forEach { session ->
        totalMinutes += session.actualMinutes()
        completedExercises += session.actualCompletedExerciseCount()
        completedSets += session.actualCompletedSetCount()
        completedReps += session.actualCompletedRepCount()

        val date = session.date.toIsoDateOrNull()
        if (date != null) {
            if (!date.isAfter(referenceDate)) completedWeeks += date.weekOffsetFrom(monday)
            if (!date.isBefore(monday) && !date.isAfter(sunday)) {
                sessionsThisWeek += 1
                minutesThisWeek += session.actualMinutes()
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
        currentStreak = consecutiveWeekCount(completedWeeks),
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
        val offset = date.weekOffsetFrom(currentMonday).toInt()
        val row = rows.getOrNull(offset) ?: return@forEach
        row.sessionCount += 1
        row.minutes += session.actualMinutes()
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
): Int {
    val monday = referenceDate.minusDays((referenceDate.dayOfWeek.value - 1).toLong())
    val completedWeeks = mutableSetOf<Long>()
    state.sessions.forEach { session ->
        val date = session.date.toIsoDateOrNull() ?: return@forEach
        if (!date.isAfter(referenceDate)) completedWeeks += date.weekOffsetFrom(monday)
    }
    return consecutiveWeekCount(completedWeeks)
}

private fun LocalDate.weekOffsetFrom(monday: LocalDate): Long =
    (monday.toEpochDay() - toEpochDay() + dayOfWeek.value - 1L) / 7L

private fun consecutiveWeekCount(completedWeeks: Set<Long>): Int {
    var count = 0
    while (count.toLong() in completedWeeks) count++
    return count
}

private data class MutableWeeklyStreakRow(
    val start: LocalDate,
    val end: LocalDate,
    var sessionCount: Int = 0,
    var minutes: Int = 0,
)

/**
 * Session aggregates are persisted for compatibility, but logs are the source of truth
 * whenever they exist. This keeps progress details correct for sessions saved by newer
 * flows even if an older aggregate is missing or stale.
 */
fun WorkoutSession.actualMinutes(): Int = minutes.coerceAtLeast(0)

fun WorkoutSession.actualCompletedExerciseCount(): Int =
    if (exerciseLogs.isNotEmpty()) {
        exerciseLogs.count { it.completedSetCount() > 0 }
    } else {
        completedExercises.coerceAtLeast(0)
    }

fun WorkoutSession.actualCompletedSetCount(): Int =
    if (exerciseLogs.isNotEmpty()) {
        exerciseLogs.sumOf { it.completedSetCount() }
    } else {
        completedSets.coerceAtLeast(0)
    }

fun WorkoutSession.actualCompletedRepCount(): Int =
    if (exerciseLogs.isNotEmpty()) {
        exerciseLogs.sumOf { it.actualCompletedRepCount() }
    } else {
        completedReps.coerceAtLeast(0)
    }

fun WorkoutExerciseLog.actualCompletedRepCount(): Int =
    if (setLogs.isEmpty()) repsCompleted.coerceAtLeast(0)
    else setLogs.sumOf { if (it.completed) it.repsCompleted.coerceAtLeast(0) else 0 }

fun WorkoutExerciseLog.actualCompletedDurationSeconds(): Int =
    if (setLogs.isEmpty()) durationSeconds.coerceAtLeast(0)
    else setLogs.sumOf { if (it.completed) it.durationSeconds.coerceAtLeast(0) else 0 }

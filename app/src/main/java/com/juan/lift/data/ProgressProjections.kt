package com.juan.lift.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ExerciseVolumeRow(
    val exercise: SavedExercise?,
    val exerciseId: String,
    val sets: Int,
    val reps: Int,
    val durationSeconds: Int,
    val warmupSets: Int,
    val mainSets: Int,
)

private data class MutableExerciseVolume(
    var sets: Int = 0,
    var reps: Int = 0,
    var durationSeconds: Int = 0,
    var warmupSets: Int = 0,
    var mainSets: Int = 0,
)

data class ProgressNotebookData(
    val hasData: Boolean,
    val monthLabel: String,
    val totalExerciseMarks: Int,
    val totalMinutes: Int,
    val activeDates: Set<String>,
    val gridDates: List<String>,
    val tracePoints: List<Float>,
)

data class DataTruthStats(
    val sessions: Int,
    val completedExercises: Int,
    val completedSets: Int,
    val hasSetDetail: Boolean,
)

data class SessionPeriodStats(
    val weekMinutes: Int,
    val monthMinutes: Int,
    val monthExercises: Int,
)

fun progressNotebookData(sessions: List<WorkoutSession>, today: LocalDate): ProgressNotebookData {
    val chronological = sessionsMostRecentFirst(sessions).reversed()
    val recent = chronological.takeLast(6)
    val maxMinutes = recent.maxOfOrNull { it.actualMinutes() }?.coerceAtLeast(1) ?: 1
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val gridStart = monday.minusWeeks(3)
    return ProgressNotebookData(
        hasData = sessions.isNotEmpty(),
        monthLabel = monthLabel(today),
        totalExerciseMarks = sessions.sumOf { it.actualCompletedExerciseCount() },
        totalMinutes = sessions.sumOf { it.actualMinutes() },
        activeDates = sessions.mapNotNull { it.date.toIsoDateOrNull()?.toString() }.toSet(),
        gridDates = (0 until 28).map { gridStart.plusDays(it.toLong()).toString() },
        tracePoints = recent.map { session -> 0.85f - (session.actualMinutes().toFloat() / maxMinutes.toFloat()) * 0.55f },
    )
}

fun dataTruthStats(sessions: List<WorkoutSession>): DataTruthStats =
    DataTruthStats(
        sessions = sessions.size,
        completedExercises = sessions.sumOf { it.actualCompletedExerciseCount() },
        completedSets = sessions.sumOf { it.actualCompletedSetCount() },
        hasSetDetail = sessions.any { it.exerciseLogs.isNotEmpty() },
    )

fun sessionPeriodStats(sessions: List<WorkoutSession>, today: LocalDate): SessionPeriodStats {
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val monthStart = today.withDayOfMonth(1)
    var weekMinutes = 0
    var monthMinutes = 0
    var monthExercises = 0
    sessions.forEach { session ->
        val date = session.date.toIsoDateOrNull() ?: return@forEach
        if (!date.isBefore(monthStart) && !date.isAfter(today)) {
            monthMinutes += session.actualMinutes()
            monthExercises += session.actualCompletedExerciseCount()
        }
        if (!date.isBefore(monday) && !date.isAfter(today)) {
            weekMinutes += session.actualMinutes()
        }
    }
    return SessionPeriodStats(
        weekMinutes = weekMinutes,
        monthMinutes = monthMinutes,
        monthExercises = monthExercises,
    )
}

fun exerciseVolumeRows(state: LiftAppState, exerciseCatalog: ExerciseCatalogSnapshot): List<ExerciseVolumeRow> {
    val volumeByExercise = LinkedHashMap<String, MutableExerciseVolume>()
    state.sessions.forEach { session ->
        session.exerciseLogs.forEach { log ->
            val completedSets = log.completedSetCount()
            val completedReps = log.actualCompletedRepCount()
            val completedDuration = log.actualCompletedDurationSeconds()
            if (completedSets == 0 && completedReps == 0 && completedDuration == 0) return@forEach
            val volume = volumeByExercise.getOrPut(log.exerciseId) { MutableExerciseVolume() }
            volume.sets += completedSets
            volume.reps += completedReps
            volume.durationSeconds += completedDuration
            when (log.section) {
                RoutineExerciseSection.WARMUP -> volume.warmupSets += completedSets
                RoutineExerciseSection.MAIN -> volume.mainSets += completedSets
            }
        }
    }

    return volumeByExercise
        .map { (exerciseId, volume) ->
            ExerciseVolumeRow(
                exercise = exerciseCatalog.find(exerciseId),
                exerciseId = exerciseId,
                sets = volume.sets,
                reps = volume.reps,
                durationSeconds = volume.durationSeconds,
                warmupSets = volume.warmupSets,
                mainSets = volume.mainSets,
            )
        }
        .sortedWith(compareByDescending<ExerciseVolumeRow> { it.sets }.thenBy { it.exercise?.name ?: it.exerciseId })
}

fun sessionsMostRecentFirst(sessions: List<WorkoutSession>): List<WorkoutSession> =
    sessions.sortedWith(
        compareByDescending<WorkoutSession> { it.date.toIsoDateOrNull() ?: LocalDate.MIN }
            .thenByDescending { it.id },
    )

private fun monthLabel(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-ES"))).replaceFirstChar { it.uppercase() }

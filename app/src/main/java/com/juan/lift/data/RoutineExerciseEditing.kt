package com.juan.lift.data

import kotlin.math.abs

val RoutineRestValues: List<Int> = (5..300 step 5).toList()

fun normalizeRoutineRestSeconds(seconds: Int): Int =
    RoutineRestValues.minBy { abs(it - seconds) }

fun formatRoutineRest(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val minutes = safe / 60
    val remainingSeconds = safe % 60
    return when {
        minutes == 0 -> "$remainingSeconds s"
        remainingSeconds == 0 -> "$minutes min"
        else -> "$minutes min $remainingSeconds s"
    }
}

/**
 * Compact label for active-session surfaces: seconds below one minute stay in seconds,
 * while longer rests use the exact mm:ss value.
 */
fun formatRoutineRestCompact(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return if (safe < 60) {
        "${safe}s"
    } else {
        "${safe / 60}:${(safe % 60).toString().padStart(2, '0')}"
    }
}

fun RoutineExercise.withRoutineRestSeconds(seconds: Int): RoutineExercise {
    val normalizedRest = normalizeRoutineRestSeconds(seconds)
    return copy(
        restSeconds = normalizedRest,
        setPlans = effectiveSetPlans().map { it.copy(restSeconds = normalizedRest) },
    )
}

fun RoutineExercise.withRoutineSetPlans(plans: List<RoutineSetPlan>): RoutineExercise {
    val fallback = effectiveSetPlans().firstOrNull() ?: RoutineSetPlan(restSeconds = restSeconds)
    val normalized = plans
        .ifEmpty { listOf(fallback) }
        .mapIndexed { index, plan -> plan.copy(setNumber = index + 1, restSeconds = restSeconds) }
    return copy(
        sets = normalized.size,
        reps = normalized.first().reps,
        durationSeconds = normalized.first().durationSeconds,
        setPlans = normalized,
    )
}

fun RoutineExercise.withUpdatedRoutineSetPlan(index: Int, plan: RoutineSetPlan): RoutineExercise {
    val plans = effectiveSetPlans().toMutableList()
    if (index !in plans.indices) return this
    plans[index] = plan
    return withRoutineSetPlans(plans)
}

fun RoutineExercise.withMovedRoutineSetPlan(fromIndex: Int, toIndex: Int): RoutineExercise {
    val plans = effectiveSetPlans().toMutableList()
    if (fromIndex !in plans.indices || toIndex !in plans.indices || fromIndex == toIndex) return this
    val plan = plans.removeAt(fromIndex)
    plans.add(toIndex, plan)
    return withRoutineSetPlans(plans)
}

data class RoutineSetFieldVisibility(
    val repetitions: Boolean,
    val duration: Boolean,
    val weight: Boolean,
    val assistance: Boolean,
    val distance: Boolean,
)

fun fieldsForTrackingMode(mode: TrackingMode): RoutineSetFieldVisibility = when (mode) {
    TrackingMode.WEIGHT_REPS -> RoutineSetFieldVisibility(true, false, true, false, false)
    TrackingMode.BODYWEIGHT_REPS -> RoutineSetFieldVisibility(true, false, false, false, false)
    TrackingMode.BODYWEIGHT_ADDED_WEIGHT -> RoutineSetFieldVisibility(true, false, true, false, false)
    TrackingMode.BODYWEIGHT_ASSISTED -> RoutineSetFieldVisibility(true, false, false, true, false)
    TrackingMode.DURATION -> RoutineSetFieldVisibility(false, true, false, false, false)
    TrackingMode.DURATION_WEIGHT -> RoutineSetFieldVisibility(false, true, true, false, false)
    TrackingMode.DISTANCE_DURATION -> RoutineSetFieldVisibility(false, true, false, false, true)
    TrackingMode.WEIGHT_DISTANCE -> RoutineSetFieldVisibility(false, false, true, false, true)
}

fun RoutineExercise.editorSummary(exercise: SavedExercise?): String {
    val plans = effectiveSetPlans()
    val setsText = "${plans.size} ${if (plans.size == 1) "serie" else "series"}"
    val mode = exercise?.trackingMode ?: TrackingMode.BODYWEIGHT_REPS
    val fields = fieldsForTrackingMode(mode)
    val workText = when {
        fields.duration -> plans.map { it.durationSeconds }.rangeLabel("s")
        fields.repetitions ->
            plans.mapNotNull { plan -> plan.reps.ifBlank { reps.ifBlank { "12" } }.toIntOrNull() }.rangeLabel("reps")
        else -> ""
    }
    val weightText = if (fields.weight || fields.assistance) {
        plans.mapNotNull { it.weightText.weightNumberOrNull() }.weightRangeLabel()
    } else {
        ""
    }
    val distanceText = if (fields.distance) {
        plans.map { it.distanceText }.filter { it.isNotBlank() }.distinct().joinToString("–")
    } else {
        ""
    }
    return listOf(setsText, workText, weightText, distanceText, formatRoutineRest(restSeconds))
        .filter { it.isNotBlank() }
        .joinToString(" · ")
}

private fun String.weightNumberOrNull(): Double? = Regex("\\d+(?:[.,]\\d+)?")
    .find(this)
    ?.value
    ?.replace(',', '.')
    ?.toDoubleOrNull()

private fun List<Double>.weightRangeLabel(): String {
    if (isEmpty()) return "kg"
    val minimum = minOrNull() ?: return "kg"
    val maximum = maxOrNull() ?: return "kg"
    fun Double.compact(): String = if (this % 1.0 == 0.0) toInt().toString() else toString()
    return if (minimum == maximum) "${minimum.compact()} kg" else "${minimum.compact()}–${maximum.compact()} kg"
}

private fun List<Int>.rangeLabel(suffix: String): String {
    if (isEmpty()) return ""
    val minimum = minOrNull() ?: return ""
    val maximum = maxOrNull() ?: return ""
    return if (minimum == maximum) "$minimum $suffix" else "$minimum–$maximum $suffix"
}

package com.juan.lift.data

import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.UUID

object LiftStateCodec {
    private const val VERSION = "lift_state_v1"
    private val legacyRoutineExerciseIdsRegex = Regex("\\d+")

    fun encode(state: LiftAppState): String = buildString {
        append(VERSION).append('\n')
        line("onboarding", state.onboardingCompleted.toString())
        line("active", state.activeRoutineId.orEmpty())
        with(state.profile) {
            line("profile", name, avatar.name, objective, equipment.joinToString(","), units.name, theme.name, notificationsEnabled.toString(), reminderTime, reminderDays.joinToString(","), dynamicColorEnabled.toString(), colorTheme.name)
        }
        state.routines.forEach {
            line("routine", it.id, it.name, it.objective, it.level, it.daysPerWeek.toString(), it.durationMinutes.toString(), it.trainingDays.joinToString(","), it.suggestedTime, encodeRoutineExercises(it.exercises), it.restSeconds.toString(), it.isEnabled.toString(), it.startDate, it.endDate)
        }
        state.customExercises.forEach {
            line("exercise", it.id, it.name, it.type, it.mainMuscle, it.secondaryMuscles, it.equipment, it.registerMethod, it.restSeconds.toString(), it.illustration, it.isCustom.toString(), it.defaultSets.toString(), it.defaultReps, it.durationSeconds.toString(), it.trackingMode.name, it.description, it.difficulty, it.instructions.joinToString("\n"))
        }
        state.measures.forEach {
            line("measure", it.id, it.date, it.weight, it.waist, it.chest, it.arm, it.leg, it.hip, it.note)
        }
        state.sessions.forEach {
            line("session", it.id, it.routineId, it.date, it.minutes.toString(), it.completedExercises.toString(), it.completedSets.toString(), it.completedReps.toString(), encodeExerciseLogs(it.exerciseLogs))
        }
    }

    fun decode(raw: String?): LiftAppState {
        if (raw.isNullOrBlank()) return LiftAppState()
        val lines = raw.lineSequence().filter { it.isNotBlank() }.iterator()
        if (!lines.hasNext() || lines.next() != VERSION) return LiftAppState()
        var onboarding = false
        var active: String? = null
        var profile = LiftProfile()
        val routines = mutableListOf<SavedRoutine>()
        val exercises = mutableListOf<SavedExercise>()
        val measures = mutableListOf<BodyMeasure>()
        val sessions = mutableListOf<WorkoutSession>()

        while (lines.hasNext()) {
            val parts = lines.next().unpackLineParts()
            when (parts.firstOrNull()) {
                "onboarding" -> onboarding = parts.getOrElse(1) { "false" }.toBoolean()
                "active" -> active = parts.getOrNull(1)?.takeIf { it.isNotBlank() }
                "profile" -> profile = LiftProfile(
                    name = parts.getOrElse(1) { "" },
                    avatar = enumValue(parts.getOrNull(2), AvatarChoice.NEUTRAL),
                    objective = parts.getOrElse(3) { "" },
                    equipment = parts.getOrElse(4) { "" }.splitCsvSet(),
                    units = enumValue(parts.getOrNull(5), UnitPreference.KG),
                    theme = enumValue(parts.getOrNull(6), ThemePreference.DARK),
                    notificationsEnabled = parts.getOrElse(7) { "true" }.toBoolean(),
                    reminderTime = parts.getOrElse(8) { "08:00" },
                    reminderDays = parts.getOrElse(9) { "" }.splitCsvInts(),
                    dynamicColorEnabled = parts.getOrElse(10) { "false" }.toBoolean(),
                    colorTheme = enumValue(parts.getOrNull(11), ColorThemePreference.GREEN),
                )
                "routine" -> routines += SavedRoutine(
                    id = parts.idOrNew(1, "routine"),
                    name = parts.getOrElse(2) { "" },
                    objective = parts.getOrElse(3) { "" },
                    level = parts.getOrElse(4) { "" },
                    daysPerWeek = parts.getOrElse(5) { "0" }.toIntOrNull() ?: 0,
                    durationMinutes = parts.getOrElse(6) { "0" }.toIntOrNull() ?: 0,
                    trainingDays = parts.getOrElse(7) { "" }.splitCsvInts(),
                    suggestedTime = parts.getOrElse(8) { "" },
                    exercises = decodeRoutineExercises(parts.getOrElse(9) { "" }, parts.getOrElse(10) { "60" }.toIntOrNull() ?: 60),
                    restSeconds = parts.getOrElse(10) { "60" }.toIntOrNull() ?: 60,
                    isEnabled = parts.getOrElse(11) { "true" }.toBoolean(),
                    startDate = parts.getOrElse(12) { "" },
                    endDate = parts.getOrElse(13) { "" },
                )
                "exercise" -> exercises += SavedExercise(
                    id = parts.idOrNew(1, "exercise"),
                    name = parts.getOrElse(2) { "" },
                    type = parts.getOrElse(3) { "" },
                    mainMuscle = parts.getOrElse(4) { "" },
                    secondaryMuscles = parts.getOrElse(5) { "" },
                    equipment = parts.getOrElse(6) { "" },
                    registerMethod = parts.getOrElse(7) { "" },
                    restSeconds = parts.getOrElse(8) { "60" }.toIntOrNull() ?: 60,
                    illustration = parts.getOrElse(9) { "lift_dumbbell_single" },
                    isCustom = parts.getOrElse(10) { "true" }.toBoolean(),
                    defaultSets = parts.getOrElse(11) { "3" }.toIntOrNull() ?: 3,
                    defaultReps = parts.getOrElse(12) { "12" },
                    durationSeconds = parts.getOrElse(13) { "45" }.toIntOrNull() ?: 45,
                    trackingMode = enumValue(parts.getOrNull(14), TrackingMode.REPS),
                    description = parts.getOrElse(15) { "" },
                    difficulty = parts.getOrElse(16) { "" },
                    instructions = parts.getOrElse(17) { "" }.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList(),
                )
                "measure" -> measures += BodyMeasure(
                    id = parts.idOrNew(1, "measure"),
                    date = parts.getOrElse(2) { "" },
                    weight = parts.getOrElse(3) { "" },
                    waist = parts.getOrElse(4) { "" },
                    chest = parts.getOrElse(5) { "" },
                    arm = parts.getOrElse(6) { "" },
                    leg = parts.getOrElse(7) { "" },
                    hip = parts.getOrElse(8) { "" },
                    note = parts.getOrElse(9) { "" },
                )
                "session" -> sessions += WorkoutSession(
                    id = parts.idOrNew(1, "session"),
                    routineId = parts.getOrElse(2) { "" },
                    date = parts.getOrElse(3) { "" },
                    minutes = parts.getOrElse(4) { "0" }.toIntOrNull() ?: 0,
                    completedExercises = parts.getOrElse(5) { "0" }.toIntOrNull() ?: 0,
                    completedSets = parts.getOrElse(6) { "0" }.toIntOrNull() ?: 0,
                    completedReps = parts.getOrElse(7) { "0" }.toIntOrNull() ?: 0,
                    exerciseLogs = decodeExerciseLogs(parts.getOrElse(8) { "" }),
                )
            }
        }
        val normalizedRoutines = routines.withUniqueRoutineIds("routine")
        return LiftAppState(
            onboarding,
            profile,
            normalizedRoutines,
            exercises.withUniqueExerciseIds("exercise"),
            measures.withUniqueMeasureIds("measure"),
            sessions.withUniqueSessionIds("session"),
            active.takeIf { id -> normalizedRoutines.any { it.id == id } },
        )
    }

    fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID()}"

    private fun StringBuilder.line(vararg values: String) {
        append(values.joinToString("|") { pack(it) }).append('\n')
    }

    private fun pack(value: String): String = Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray(StandardCharsets.UTF_8))
    private fun unpack(value: String): String = String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8)
    private fun safeUnpack(value: String): String? = runCatching { unpack(value) }.getOrNull()
    private fun String.unpackLineParts(): List<String> {
        if (isBlank()) return emptyList()
        val parts = ArrayList<String>(count { it == '|' } + 1)
        var start = 0
        for (index in indices) {
            if (this[index] == '|') {
                parts += safeUnpack(substring(start, index)).orEmpty()
                start = index + 1
            }
        }
        parts += safeUnpack(substring(start)).orEmpty()
        return parts
    }
    private fun List<String>.idOrNew(index: Int, prefix: String): String = getOrNull(index)?.takeIf { it.isNotBlank() } ?: newId(prefix)

    private fun List<SavedRoutine>.withUniqueRoutineIds(prefix: String): List<SavedRoutine> {
        val seen = mutableSetOf<String>()
        return mapIndexed { index, item ->
            val id = item.id.uniqueId(prefix, index, seen)
            if (id == item.id) item else item.copy(id = id)
        }
    }

    private fun List<SavedExercise>.withUniqueExerciseIds(prefix: String): List<SavedExercise> {
        val seen = mutableSetOf<String>()
        return mapIndexed { index, item ->
            val id = item.id.uniqueId(prefix, index, seen)
            if (id == item.id) item else item.copy(id = id)
        }
    }

    private fun List<BodyMeasure>.withUniqueMeasureIds(prefix: String): List<BodyMeasure> {
        val seen = mutableSetOf<String>()
        return mapIndexed { index, item ->
            val id = item.id.uniqueId(prefix, index, seen)
            if (id == item.id) item else item.copy(id = id)
        }
    }

    private fun List<WorkoutSession>.withUniqueSessionIds(prefix: String): List<WorkoutSession> {
        val seen = mutableSetOf<String>()
        return mapIndexed { index, item ->
            val id = item.id.uniqueId(prefix, index, seen)
            if (id == item.id) item else item.copy(id = id)
        }
    }

    private fun String.uniqueId(prefix: String, index: Int, seen: MutableSet<String>): String {
        val base = takeIf { it.isNotBlank() } ?: "${prefix}_restored_$index"
        return if (seen.add(base)) base else "${base}_$index"
    }

    private inline fun <reified T : Enum<T>> enumValue(value: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == value } ?: fallback

    private fun String.splitCsvList(): List<String> = split(',').map { it.trim() }.filter { it.isNotBlank() }
    private fun String.splitCsvSet(): Set<String> = splitCsvList().toSet()
    private fun String.splitCsvInts(): Set<Int> = splitCsvList().mapNotNull { it.toIntOrNull() }.toSet()

    private fun encodeRoutineExercises(items: List<RoutineExercise>): String = items.joinToString(";") { item ->
        listOf(
            item.exerciseId,
            item.restSeconds.toString(),
            item.sets.toString(),
            item.reps,
            item.durationSeconds.toString(),
            item.section.name,
            encodeSetPlans(item.effectiveSetPlans()),
        ).joinToString(",")
    }

    private fun decodeRoutineExercises(value: String, defaultRest: Int): List<RoutineExercise> {
        if (value.isBlank()) return emptyList()
        if (!value.contains(';') && value.split(',').all { !it.trim().matches(legacyRoutineExerciseIdsRegex) }) {
            return value.splitCsvList().map {
                val legacy = RoutineExercise(exerciseId = it, restSeconds = defaultRest)
                legacy.copy(setPlans = legacy.effectiveSetPlans())
            }
        }
        return value.split(';')
            .map { raw -> raw.split(',') }
            .filter { it.firstOrNull()?.isNotBlank() == true }
            .map {
                val legacy = RoutineExercise(
                    exerciseId = it.getOrElse(0) { "" },
                    restSeconds = it.getOrElse(1) { defaultRest.toString() }.toIntOrNull() ?: defaultRest,
                    sets = it.getOrElse(2) { "3" }.toIntOrNull() ?: 3,
                    reps = it.getOrElse(3) { "12" },
                    durationSeconds = it.getOrElse(4) { "45" }.toIntOrNull() ?: 45,
                    section = enumValue(it.getOrNull(5), RoutineExerciseSection.MAIN),
                )
                legacy.copy(setPlans = it.getOrNull(6)?.let(::decodeSetPlans).orEmpty().ifEmpty { legacy.effectiveSetPlans() })
            }
    }

    private fun encodeSetPlans(plans: List<RoutineSetPlan>): String = plans.joinToString("~") { plan ->
        listOf(
            plan.setNumber.toString(),
            pack(plan.reps),
            plan.durationSeconds.toString(),
            pack(plan.weightText),
            plan.restSeconds.toString(),
        ).joinToString("^")
    }

    private fun decodeSetPlans(value: String): List<RoutineSetPlan> {
        if (value.isBlank()) return emptyList()
        return value.split('~')
            .map { raw -> raw.split('^') }
            .filter { it.firstOrNull()?.isNotBlank() == true }
            .map {
                RoutineSetPlan(
                    setNumber = it.getOrElse(0) { "1" }.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                    reps = it.getOrNull(1)?.let(::safeUnpack).orEmpty(),
                    durationSeconds = it.getOrElse(2) { "45" }.toIntOrNull() ?: 45,
                    weightText = it.getOrNull(3)?.let(::safeUnpack).orEmpty(),
                    restSeconds = it.getOrElse(4) { "60" }.toIntOrNull() ?: 60,
                )
            }
    }

    private fun encodeExerciseLogs(logs: List<WorkoutExerciseLog>): String = logs.joinToString(";") { log ->
        listOf(
            log.exerciseId,
            log.section.name,
            log.setsCompleted.toString(),
            log.repsCompleted.toString(),
            log.durationSeconds.toString(),
            log.weightText,
            encodeWorkoutSetLogs(log.effectiveSetLogs()),
        ).joinToString(",")
    }

    private fun decodeExerciseLogs(value: String): List<WorkoutExerciseLog> {
        if (value.isBlank()) return emptyList()
        return value.split(';')
            .map { raw -> raw.split(',') }
            .filter { it.firstOrNull()?.isNotBlank() == true }
            .map {
                val legacy = WorkoutExerciseLog(
                    exerciseId = it.getOrElse(0) { "" },
                    section = enumValue(it.getOrNull(1), RoutineExerciseSection.MAIN),
                    setsCompleted = it.getOrElse(2) { "0" }.toIntOrNull() ?: 0,
                    repsCompleted = it.getOrElse(3) { "0" }.toIntOrNull() ?: 0,
                    durationSeconds = it.getOrElse(4) { "0" }.toIntOrNull() ?: 0,
                    weightText = it.getOrElse(5) { "" },
                )
                legacy.copy(setLogs = it.getOrNull(6)?.let(::decodeWorkoutSetLogs).orEmpty())
            }
    }

    private fun encodeWorkoutSetLogs(logs: List<WorkoutSetLog>): String = logs.joinToString("~") { log ->
        listOf(
            log.setNumber.toString(),
            log.repsCompleted.toString(),
            log.durationSeconds.toString(),
            pack(log.weightText),
            log.restSeconds.toString(),
            log.completed.toString(),
        ).joinToString("^")
    }

    private fun decodeWorkoutSetLogs(value: String): List<WorkoutSetLog> {
        if (value.isBlank()) return emptyList()
        return value.split('~')
            .map { raw -> raw.split('^') }
            .filter { it.firstOrNull()?.isNotBlank() == true }
            .map {
                WorkoutSetLog(
                    setNumber = it.getOrElse(0) { "1" }.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                    repsCompleted = it.getOrElse(1) { "0" }.toIntOrNull() ?: 0,
                    durationSeconds = it.getOrElse(2) { "0" }.toIntOrNull() ?: 0,
                    weightText = it.getOrNull(3)?.let(::safeUnpack).orEmpty(),
                    restSeconds = it.getOrElse(4) { "0" }.toIntOrNull() ?: 0,
                    completed = it.getOrElse(5) { "true" }.toBoolean(),
                )
            }
    }
}

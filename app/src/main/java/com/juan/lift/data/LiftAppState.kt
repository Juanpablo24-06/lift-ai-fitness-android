package com.juan.lift.data

import androidx.compose.runtime.Immutable
import com.juan.lift.config.ExerciseDatabase
import com.juan.lift.types.Equipment
import com.juan.lift.types.Exercise
import com.juan.lift.types.ExerciseType
import java.time.LocalDate
import java.util.Locale

enum class AvatarChoice { MAN, WOMAN, NEUTRAL }
enum class UnitPreference { KG, LB }
enum class ThemePreference { LIGHT, DARK, SYSTEM }
enum class ColorThemePreference { GREEN, VIOLET_ORANGE, RED_BLUE }
enum class TrackingMode {
    WEIGHT_REPS,
    BODYWEIGHT_REPS,
    BODYWEIGHT_ADDED_WEIGHT,
    BODYWEIGHT_ASSISTED,
    DURATION,
    DURATION_WEIGHT,
    DISTANCE_DURATION,
    WEIGHT_DISTANCE,
}

enum class ExerciseVisualType { DEFAULT, ICON, IMAGE }

enum class ExerciseEquipment {
    NONE,
    DUMBBELLS,
    BARBELL_PLATES,
    KETTLEBELL,
    STRENGTH_MACHINE,
    CABLES,
    RESISTANCE_BANDS,
    BENCH_BOX,
    PULLUP_DIP_BARS,
    SUSPENSION,
    MEDICINE_BALL,
    CARDIO_MACHINE,
    ADDED_WEIGHT,
    OTHER,
}
enum class RoutineExerciseSection { WARMUP, MAIN }

@Immutable
data class LiftProfile(
    val name: String = "",
    val avatar: AvatarChoice = AvatarChoice.NEUTRAL,
    val objective: String = "",
    val equipment: Set<String> = emptySet(),
    val units: UnitPreference = UnitPreference.KG,
    val theme: ThemePreference = ThemePreference.DARK,
    val dynamicColorEnabled: Boolean = false,
    val colorTheme: ColorThemePreference = ColorThemePreference.GREEN,
    val notificationsEnabled: Boolean = true,
    val reminderTime: String = "08:00",
    val reminderDays: Set<Int> = emptySet(),
)

@Immutable
data class SavedExercise(
    val id: String,
    val name: String,
    val type: String,
    val mainMuscle: String,
    val secondaryMuscles: String = "",
    val equipment: String,
    val registerMethod: String,
    val restSeconds: Int,
    val illustration: String = "lift_dumbbell_single",
    val isCustom: Boolean = true,
    val defaultSets: Int = 3,
    val defaultReps: String = "12",
    val durationSeconds: Int = 45,
    val trackingMode: TrackingMode = TrackingMode.BODYWEIGHT_REPS,
    val description: String = "",
    val difficulty: String = "",
    val instructions: List<String> = emptyList(),
    val visualType: ExerciseVisualType = ExerciseVisualType.DEFAULT,
    val visualReference: String = "",
    val equipmentType: ExerciseEquipment? = null,
    val customEquipment: String = "",
    val primaryMuscleCustom: String = "",
    val secondaryMuscleNames: List<String> = emptyList(),
    val visualScale: Float = 1f,
    val visualOffsetX: Float = 0f,
    val visualOffsetY: Float = 0f,
    /** Original catalog name and aliases kept out of the visible UI for search. */
    val searchAliases: List<String> = emptyList(),
)

@Immutable
data class RoutineExercise(
    val exerciseId: String,
    val restSeconds: Int = 60,
    val sets: Int = 3,
    val reps: String = "12",
    val durationSeconds: Int = 45,
    val section: RoutineExerciseSection = RoutineExerciseSection.MAIN,
    val setPlans: List<RoutineSetPlan> = emptyList(),
)

@Immutable
data class RoutineSetPlan(
    val setNumber: Int = 1,
    val reps: String = "12",
    val durationSeconds: Int = 45,
    val weightText: String = "",
    val distanceText: String = "",
    val restSeconds: Int = 60,
)

@Immutable
data class SavedRoutine(
    val id: String,
    val name: String,
    val objective: String,
    val level: String,
    val daysPerWeek: Int,
    val durationMinutes: Int,
    val trainingDays: Set<Int>,
    val suggestedTime: String,
    val exercises: List<RoutineExercise>,
    val restSeconds: Int,
    val isEnabled: Boolean = true,
    val startDate: String = "",
    val endDate: String = "",
) {
    val exerciseIds: List<String> get() = exercises.map { it.exerciseId }
    val hasTrainingDays: Boolean get() = trainingDays.isNotEmpty()

    fun isActiveOn(date: LocalDate): Boolean {
        val start = startDate.toIsoDateOrNull()
        val end = endDate.toIsoDateOrNull()
        return isEnabled && hasTrainingDays &&
            (start == null || !date.isBefore(start)) &&
            (end == null || !date.isAfter(end))
    }
}

@Immutable
data class BodyMeasure(
    val id: String,
    val date: String,
    val weight: String = "",
    val waist: String = "",
    val chest: String = "",
    val arm: String = "",
    val leg: String = "",
    val hip: String = "",
    val note: String = "",
    val weightUnit: UnitPreference = UnitPreference.KG,
)

@Immutable
data class WorkoutSession(
    val id: String,
    val routineId: String,
    val date: String,
    val minutes: Int,
    val completedExercises: Int,
    val completedSets: Int = 0,
    val completedReps: Int = 0,
    val exerciseLogs: List<WorkoutExerciseLog> = emptyList(),
)

@Immutable
data class WorkoutExerciseLog(
    val exerciseId: String,
    val section: RoutineExerciseSection = RoutineExerciseSection.MAIN,
    val setsCompleted: Int = 0,
    val repsCompleted: Int = 0,
    val durationSeconds: Int = 0,
    val weightText: String = "",
    val distanceText: String = "",
    val setLogs: List<WorkoutSetLog> = emptyList(),
    val note: String = "",
)

@Immutable
data class WorkoutSetLog(
    val setNumber: Int = 1,
    val repsCompleted: Int = 0,
    val durationSeconds: Int = 0,
    val weightText: String = "",
    val distanceText: String = "",
    val restSeconds: Int = 0,
    val completed: Boolean = true,
)

@Immutable
data class LiftAppState(
    val onboardingCompleted: Boolean = false,
    val profile: LiftProfile = LiftProfile(),
    val routines: List<SavedRoutine> = emptyList(),
    val customExercises: List<SavedExercise> = emptyList(),
    val measures: List<BodyMeasure> = emptyList(),
    val sessions: List<WorkoutSession> = emptyList(),
    val activeRoutineId: String? = null,
) {
    val hasRealProgress: Boolean get() = sessions.isNotEmpty() || measures.isNotEmpty()
    val activeRoutine: SavedRoutine?
        get() {
            val today = LocalDate.now()
            return routines.firstOrNull {
                it.id == activeRoutineId && it.exercises.isNotEmpty() && it.isActiveOn(today)
            } ?: routines.firstOrNull { it.exercises.isNotEmpty() && it.isActiveOn(today) }
        }
}

object BaseExercises {
    private val catalogIdSanitizerRegex = Regex("[^a-z0-9]+")
    private val repsNumberRegex = Regex("\\d+")

    private val legacyCore: List<SavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) { listOf(
        SavedExercise("base_sentadilla_silla", "Sentadilla a silla", "Fuerza", "Piernas", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 45, illustration = "lift_exercise_sentadilla_silla", isCustom = false, description = "Fortalece piernas y glúteos usando una silla como referencia para controlar profundidad y postura."),
        SavedExercise("base_sentadilla_goblet", "Sentadilla goblet", "Fuerza", "Piernas", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 75, illustration = "lift_exercise_sentadilla_goblet", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Trabaja piernas, glúteos y core sosteniendo una mancuerna al frente para mantener el torso estable."),
        SavedExercise("base_remo_una_mano_mancuerna", "Remo a una mano con mancuerna", "Fuerza", "Espalda", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 75, illustration = "lift_exercise_remo_una_mano_mancuerna", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Fortalece espalda y brazos con apoyo unilateral, ayudando a corregir desequilibrios entre lados."),
        SavedExercise("base_remo_inclinado_mancuernas", "Remo inclinado con mancuernas", "Fuerza", "Espalda", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 75, illustration = "lift_exercise_remo_inclinado_mancuernas", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Desarrolla espalda media y control de cadera manteniendo el tronco inclinado y estable."),
        SavedExercise("base_flexiones_pared", "Flexiones contra pared", "Fuerza", "Pecho", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 45, illustration = "lift_exercise_flexiones_pared", isCustom = false, description = "Activa pecho, hombros y brazos con una variante suave ideal para empezar o calentar."),
        SavedExercise("base_flexiones_inclinadas", "Flexiones inclinadas", "Fuerza", "Pecho", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 60, illustration = "lift_exercise_flexiones_inclinadas", isCustom = false, description = "Trabaja empuje de torso con menor carga que una flexión en el suelo, manteniendo alineación completa."),
        SavedExercise("base_puente_gluteos", "Puente de glúteos", "Fuerza", "Glúteos", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 45, illustration = "lift_exercise_puente_gluteos", isCustom = false, description = "Activa glúteos y cadena posterior elevando la cadera con control desde el suelo."),
        SavedExercise("base_puente_gluteo_una_pierna", "Puente de glúteo a una pierna", "Fuerza", "Glúteos", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 60, illustration = "lift_exercise_puente_gluteo_una_pierna", isCustom = false, description = "Aumenta la intensidad del puente y mejora estabilidad de cadera trabajando una pierna por vez."),
        SavedExercise("base_peso_muerto_rumano_mancuernas", "Peso muerto rumano con mancuernas", "Fuerza", "Piernas", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 90, illustration = "lift_exercise_peso_muerto_rumano_mancuernas", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Fortalece isquiotibiales, glúteos y espalda baja con patrón de bisagra de cadera."),
        SavedExercise("base_curl_biceps_mancuernas", "Curl de bíceps con mancuernas", "Fuerza", "Bíceps", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 60, illustration = "lift_exercise_curl_biceps_mancuernas", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Aísla bíceps y antebrazo controlando el movimiento sin balancear el torso."),
        SavedExercise("base_elevacion_lateral_hombro", "Elevación lateral de hombro", "Fuerza", "Hombros", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 60, illustration = "lift_exercise_elevacion_lateral_hombro", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Trabaja deltoides laterales para mejorar estabilidad y forma de los hombros."),
        SavedExercise("base_plancha_antebrazos", "Plancha de antebrazos", "Core", "Core", equipment = "Mat", registerMethod = "Tiempo", restSeconds = 45, illustration = "lift_exercise_plancha_antebrazos", isCustom = false, defaultReps = "", durationSeconds = 45, trackingMode = TrackingMode.DURATION, description = "Desarrolla resistencia del core manteniendo una línea firme desde hombros hasta talones."),
        SavedExercise("base_plancha_lateral_rodillas", "Plancha lateral con rodillas apoyadas", "Core", "Core", equipment = "Mat", registerMethod = "Tiempo", restSeconds = 45, illustration = "lift_exercise_plancha_lateral_rodillas", isCustom = false, defaultReps = "", durationSeconds = 30, trackingMode = TrackingMode.DURATION, description = "Fortalece oblicuos y estabilidad lateral con una variante accesible apoyada en rodillas."),
        SavedExercise("base_bird_dog", "Extensión alterna en cuadrupedia", "Core", "Core", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 30, illustration = "lift_exercise_bird_dog", isCustom = false, description = "Mejora coordinación, estabilidad lumbar y control de core alternando brazo y pierna opuestos.", searchAliases = listOf("Bird-dog")),
        SavedExercise("base_dead_bug", "Extensión contralateral tumbado", "Core", "Core", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 30, illustration = "lift_exercise_dead_bug", isCustom = false, description = "Entrena core profundo manteniendo la espalda estable mientras mueves brazos y piernas.", searchAliases = listOf("Dead bug")),
        SavedExercise("base_wall_slides", "Deslizamientos en pared", "Movilidad", "Hombros", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 30, illustration = "lift_exercise_wall_slides", isCustom = false, description = "Mejora movilidad de hombros y postura deslizando brazos contra la pared con control.", searchAliases = listOf("Wall slides")),
        SavedExercise("base_apertura_toracica_suelo", "Apertura torácica en el suelo", "Movilidad", "Espalda", equipment = "Mat", registerMethod = "Tiempo", restSeconds = 30, illustration = "lift_exercise_apertura_toracica_suelo", isCustom = false, defaultReps = "", durationSeconds = 40, trackingMode = TrackingMode.DURATION, description = "Libera tensión del torso y mejora rotación torácica con un movimiento suave desde el suelo."),
        SavedExercise("base_elevacion_lateral_pierna_tumbado", "Elevación lateral de pierna tumbado", "Fuerza", "Glúteos", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 45, illustration = "lift_exercise_elevacion_lateral_pierna_tumbado", isCustom = false, description = "Activa glúteo medio y estabilidad de cadera elevando la pierna de lado con control."),
        SavedExercise("base_abduccion_cadera_tobillera", "Abducción de cadera con tobillera", "Resistencia", "Glúteos", equipment = "Tobillera", registerMethod = "Resistencia", restSeconds = 60, illustration = "lift_exercise_abduccion_cadera_tobillera", isCustom = false, trackingMode = TrackingMode.BODYWEIGHT_ASSISTED, description = "Fortalece abductores y glúteo medio usando resistencia externa para controlar la cadera."),
        SavedExercise("base_elevacion_talones_pie", "Elevación de talones de pie", "Fuerza", "Pantorrillas", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 45, illustration = "lift_exercise_elevacion_talones_pie", isCustom = false, description = "Trabaja pantorrillas y estabilidad de tobillo elevando los talones desde una postura firme."),
    ) }

    val all: List<SavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        (legacyCore + ExerciseDatabase.all.map { it.toSavedExercise() })
            .distinctBy { it.id }
            .sortedWith(compareBy<SavedExercise> { it.type }.thenBy { it.name.lowercase(Locale.ROOT) })
    }

    private fun Exercise.toSavedExercise(): SavedExercise {
        val mode = trackingModeFor(type, defaultReps, equipment)
        val localizedName = name.toSpanishExerciseName(aliases)
        return SavedExercise(
            id = "catalog_${id.safeCatalogId()}",
            name = localizedName.displayName,
            type = type.displayName,
            mainMuscle = muscleGroups.firstOrNull()?.displayName ?: "General",
            secondaryMuscles = muscleGroups.drop(1).joinToString(", ") { it.displayName },
            equipment = equipment.displayName,
            registerMethod = registerMethodFor(mode),
            restSeconds = restFor(type, difficulty.displayName),
            illustration = illustrationFor(name),
            isCustom = false,
            defaultSets = defaultSets.coerceAtLeast(1),
            defaultReps = defaultReps,
            durationSeconds = durationFor(defaultReps),
            trackingMode = mode,
            description = description.takeIf { it.length > 40 } ?: generatedExerciseDescription(
                type = type,
                muscleGroups = muscleGroups.map { it.displayName },
                equipment = equipment,
            ),
            difficulty = difficulty.displayName,
            instructions = instructions,
            searchAliases = localizedName.searchAliases,
        )
    }

    private fun generatedExerciseDescription(
        type: ExerciseType,
        muscleGroups: List<String>,
        equipment: Equipment,
    ): String {
        val base = "Movimiento de ${type.displayName.lowercase(Locale.ROOT)} para trabajar " +
            muscleGroups.joinToString(", ") { it.lowercase(Locale.ROOT) }
        return when (equipment) {
            Equipment.NINGUNO -> "$base sin equipo."
            Equipment.OTRO -> "$base."
            else -> "$base usando ${equipment.displayName.lowercase(Locale.ROOT)}."
        }
    }

    private fun String.safeCatalogId(): String = lowercase(Locale.ROOT)
        .replace(catalogIdSanitizerRegex, "_")
        .trim('_')
        .ifBlank { "exercise" }

    private fun String.toSpanishExerciseName(aliases: List<String> = emptyList()): LocalizedExerciseName =
        localizeExerciseName(this, aliases)

    private fun trackingModeFor(type: ExerciseType, reps: String, equipment: Equipment): TrackingMode = when {
        reps.containsDistance() && reps.containsDuration() -> TrackingMode.DISTANCE_DURATION
        reps.containsDuration() && equipment in weightedEquipment -> TrackingMode.DURATION_WEIGHT
        reps.containsDuration() -> TrackingMode.DURATION
        type == ExerciseType.CARDIO && reps.isBlank() -> TrackingMode.DURATION
        equipment == Equipment.BANDA_ELASTICA -> TrackingMode.BODYWEIGHT_ASSISTED
        equipment in weightedEquipment -> TrackingMode.WEIGHT_REPS
        else -> TrackingMode.BODYWEIGHT_REPS
    }

    private fun String.containsDuration(): Boolean =
        contains("seg", ignoreCase = true) ||
            contains("min", ignoreCase = true) ||
            contains(':')

    private fun String.containsDistance(): Boolean =
        contains(" km", ignoreCase = true) ||
            contains(" metro", ignoreCase = true) ||
            contains(" m ", ignoreCase = true)

    private val weightedEquipment = setOf(
        Equipment.MANCUERNAS,
        Equipment.BARRA,
        Equipment.CABLE,
        Equipment.MAQUINA,
        Equipment.PESA_RUSA,
        Equipment.BALON_MEDICINAL,
        Equipment.BARRA_EZ,
    )

    private fun registerMethodFor(mode: TrackingMode): String = when (mode) {
        TrackingMode.DURATION -> "Duración"
        TrackingMode.WEIGHT_REPS -> "Peso + repeticiones"
        TrackingMode.BODYWEIGHT_REPS -> "Peso corporal y repeticiones"
        TrackingMode.BODYWEIGHT_ADDED_WEIGHT -> "Peso corporal con peso añadido"
        TrackingMode.BODYWEIGHT_ASSISTED -> "Peso corporal asistido"
        TrackingMode.DURATION_WEIGHT -> "Duración y peso"
        TrackingMode.DISTANCE_DURATION -> "Distancia y duración"
        TrackingMode.WEIGHT_DISTANCE -> "Peso y distancia"
    }

    private fun restFor(type: ExerciseType, difficulty: String): Int = when {
        type == ExerciseType.ESTIRAMIENTO || type == ExerciseType.MOVILIDAD -> 30
        difficulty == "Avanzado" -> 90
        difficulty == "Intermedio" -> 75
        else -> 60
    }

    private fun durationFor(reps: String): Int {
        val number = repsNumberRegex.find(reps)?.value?.toIntOrNull()
        return when {
            reps.contains("min", ignoreCase = true) -> (number ?: 1) * 60
            reps.contains("seg", ignoreCase = true) -> number ?: 45
            else -> 45
        }
    }

    private fun illustrationFor(name: String): String = when {
        name.contains("squat", ignoreCase = true) || name.contains("sentadilla", ignoreCase = true) -> "lift_exercise_sentadilla_silla"
        name.contains("row", ignoreCase = true) || name.contains("remo", ignoreCase = true) -> "lift_exercise_remo_inclinado_mancuernas"
        name.contains("curl", ignoreCase = true) -> "lift_exercise_curl_biceps_mancuernas"
        name.contains("plank", ignoreCase = true) || name.contains("plancha", ignoreCase = true) -> "lift_exercise_plancha_antebrazos"
        name.contains("bridge", ignoreCase = true) || name.contains("puente", ignoreCase = true) -> "lift_exercise_puente_gluteos"
        name.contains("deadlift", ignoreCase = true) || name.contains("peso muerto", ignoreCase = true) -> "lift_exercise_peso_muerto_rumano_mancuernas"
        else -> "lift_dumbbell_single"
    }
}

object LiftValidators {
    fun validateRoutine(routine: SavedRoutine): String? {
        val start = routine.startDate.toIsoDateOrNull()
        val end = routine.endDate.toIsoDateOrNull()
        return when {
            routine.name.isBlank() -> "Escribe un nombre para la rutina."
            routine.exercises.isEmpty() -> "Añade al menos un ejercicio a la rutina."
            routine.startDate.isNotBlank() && start == null -> "Usa inicio con formato AAAA-MM-DD."
            routine.endDate.isNotBlank() && end == null -> "Usa fin con formato AAAA-MM-DD."
            start != null && end != null && end.isBefore(start) -> "La fecha de fin no puede ser anterior al inicio."
            else -> null
        }
    }
}

fun RoutineExercise.effectiveSetPlans(): List<RoutineSetPlan> =
    setPlans
        .takeIf { it.isNotEmpty() }
        ?.sortedBy { it.setNumber }
        ?: (1..sets.coerceAtLeast(1)).map { number ->
            RoutineSetPlan(
                setNumber = number,
                reps = reps,
                durationSeconds = durationSeconds,
                restSeconds = restSeconds,
            )
        }

fun WorkoutExerciseLog.effectiveSetLogs(): List<WorkoutSetLog> =
    setLogs
        .takeIf { it.isNotEmpty() }
        ?.sortedBy { it.setNumber }
        ?: (1..setsCompleted.coerceAtLeast(0)).map { number ->
            WorkoutSetLog(
                setNumber = number,
                repsCompleted = if (setsCompleted > 0) repsCompleted / setsCompleted else repsCompleted,
                durationSeconds = if (setsCompleted > 0) durationSeconds / setsCompleted else durationSeconds,
                weightText = weightText,
                distanceText = distanceText,
            )
        }

fun WorkoutExerciseLog.completedSetCount(): Int =
    setLogs.takeIf { it.isNotEmpty() }?.count { it.completed } ?: setsCompleted

fun WorkoutExerciseLog.completedRepCount(): Int =
    setLogs.takeIf { it.isNotEmpty() }?.sumOf { it.repsCompleted } ?: repsCompleted

fun WorkoutExerciseLog.completedDurationSeconds(): Int =
    setLogs.takeIf { it.isNotEmpty() }?.sumOf { it.durationSeconds } ?: durationSeconds

fun String.toIsoDateOrNull(): LocalDate? = runCatching {
    if (isBlank()) null else LocalDate.parse(this)
}.getOrNull()

package com.juan.lift.ui.screens.flows

import com.juan.lift.data.ExerciseEquipment
import com.juan.lift.data.ExerciseVisualType
import com.juan.lift.data.LiftStateCodec
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.TrackingMode
import java.util.UUID

data class ExerciseInstructionDraft(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "",
)

data class ExerciseCreationState(
    val name: String = "",
    val visualType: ExerciseVisualType = ExerciseVisualType.DEFAULT,
    val visualReference: String = "",
    val visualScale: Float = 1f,
    val visualOffsetX: Float = 0f,
    val visualOffsetY: Float = 0f,
    val equipment: ExerciseEquipment? = null,
    val customEquipment: String = "",
    val primaryMuscle: String? = null,
    val customPrimaryMuscle: String = "",
    val secondaryMuscles: List<String> = emptyList(),
    val trackingMode: TrackingMode? = null,
    val description: String = "",
    val difficulty: String = "",
    val defaultSets: String = "3",
    val defaultReps: String = "12",
    val durationSeconds: String = "45",
    val restSeconds: String = "60",
    val instructions: List<ExerciseInstructionDraft> = listOf(ExerciseInstructionDraft()),
    val submitInProgress: Boolean = false,
    val error: String = "",
    val selectorText: String = "",
    val selectorError: String = "",
    val pendingSecondaryMuscles: List<String> = emptyList(),
) {
    fun selectPrimaryMuscle(value: String, customValue: String = ""): ExerciseCreationState {
        val next = copy(primaryMuscle = value, customPrimaryMuscle = customValue)
        return next.copy(secondaryMuscles = secondaryMuscles.filterNot { it.equals(next.resolvedPrimaryMuscle(), ignoreCase = true) })
    }

    fun resolvedEquipment(): String = if (equipment == ExerciseEquipment.OTHER) customEquipment.trim()
        else equipment?.let(::equipmentLabel).orEmpty()

    fun resolvedPrimaryMuscle(): String =
        if (primaryMuscle == OtherMuscleOption) customPrimaryMuscle.trim() else primaryMuscle.orEmpty()

    fun validate(existingNames: Collection<String>): String? {
        val cleanName = name.trim()
        val selectedMode = trackingMode
        return when {
            cleanName.isBlank() -> "Escribe un nombre válido."
            existingNames.any { it.trim().equals(cleanName, ignoreCase = true) } ->
                "Ya existe un ejercicio con ese nombre."
            equipment == null -> "Selecciona el equipamiento."
            equipment == ExerciseEquipment.OTHER && customEquipment.isBlank() ->
                "Escribe el nombre del equipamiento."
            resolvedPrimaryMuscle().isBlank() -> "Selecciona el grupo muscular primario."
            selectedMode == null -> "Selecciona el tipo de ejercicio."
            defaultSets.toIntOrNull()?.let { it in 1..20 } != true -> "Las series deben estar entre 1 y 20."
            fieldsForTracking(selectedMode).repetitions &&
                defaultReps.toIntOrNull()?.let { it in 1..999 } != true ->
                "Las repeticiones deben estar entre 1 y 999."
            fieldsForTracking(selectedMode).duration &&
                durationSeconds.toIntOrNull()?.let { it in 5..3600 } != true ->
                "La duración debe estar entre 5 y 3600 segundos."
            restSeconds.toIntOrNull()?.let { it in 5..300 } != true ->
                "El descanso debe estar entre 5 y 300 segundos."
            else -> null
        }
    }

    fun toSavedExercise(id: String = LiftStateCodec.newId("exercise")): SavedExercise {
        val mode = requireNotNull(trackingMode)
        val secondary = secondaryMuscles
            .map(String::trim)
            .filter(String::isNotBlank)
            .distinctBy(String::lowercase)
        return SavedExercise(
            id = id,
            name = name.trim(),
            type = "Personalizado",
            mainMuscle = resolvedPrimaryMuscle(),
            secondaryMuscles = secondary.joinToString(", "),
            equipment = resolvedEquipment(),
            registerMethod = trackingModeLabel(mode),
            restSeconds = restSeconds.toInt(),
            illustration = visualReference.takeIf { visualType == ExerciseVisualType.ICON }.orEmpty(),
            isCustom = true,
            defaultSets = defaultSets.toInt(),
            defaultReps = if (fieldsForTracking(mode).repetitions) defaultReps else "",
            durationSeconds = if (fieldsForTracking(mode).duration) durationSeconds.toInt() else 0,
            trackingMode = mode,
            description = description.trim(),
            difficulty = difficulty.trim(),
            instructions = instructions.map { it.text.trim() }.filter(String::isNotBlank),
            visualType = visualType,
            visualReference = visualReference,
            equipmentType = equipment,
            customEquipment = customEquipment.trim(),
            primaryMuscleCustom = customPrimaryMuscle.trim(),
            secondaryMuscleNames = secondary,
            visualScale = visualScale,
            visualOffsetX = visualOffsetX,
            visualOffsetY = visualOffsetY,
        )
    }

    fun hasUserData(): Boolean =
        name.isNotBlank() ||
            visualType != ExerciseVisualType.DEFAULT ||
            equipment != null ||
            primaryMuscle != null ||
            secondaryMuscles.isNotEmpty() ||
            trackingMode != null ||
            description.isNotBlank() ||
            difficulty.isNotBlank() ||
            defaultSets != "3" ||
            defaultReps != "12" ||
            durationSeconds != "45" ||
            restSeconds != "60" ||
            instructions.any { it.text.isNotBlank() }
}

data class TrackingFields(
    val repetitions: Boolean,
    val duration: Boolean,
    val weight: Boolean,
    val assistance: Boolean,
    val distance: Boolean,
)

private val trackingFieldsByMode = TrackingMode.entries.associateWith { mode ->
    when (mode) {
        TrackingMode.WEIGHT_REPS -> TrackingFields(true, false, true, false, false)
        TrackingMode.BODYWEIGHT_REPS -> TrackingFields(true, false, false, false, false)
        TrackingMode.BODYWEIGHT_ADDED_WEIGHT -> TrackingFields(true, false, true, false, false)
        TrackingMode.BODYWEIGHT_ASSISTED -> TrackingFields(true, false, false, true, false)
        TrackingMode.DURATION -> TrackingFields(false, true, false, false, false)
        TrackingMode.DURATION_WEIGHT -> TrackingFields(false, true, true, false, false)
        TrackingMode.DISTANCE_DURATION -> TrackingFields(false, true, false, false, true)
        TrackingMode.WEIGHT_DISTANCE -> TrackingFields(false, false, true, false, true)
    }
}

fun fieldsForTracking(mode: TrackingMode): TrackingFields = trackingFieldsByMode.getValue(mode)

const val OtherMuscleOption = "Otro"

val ExerciseMuscleOptions = listOf(
    "Pecho",
    "Espalda",
    "Hombros",
    "Trapecios",
    "Bíceps",
    "Tríceps",
    "Antebrazos",
    "Abdominales y core",
    "Zona lumbar",
    "Glúteos",
    "Cuádriceps",
    "Isquiotibiales",
    "Aductores",
    "Abductores y cadera",
    "Pantorrillas",
    "Cuerpo completo",
    OtherMuscleOption,
)

val ExerciseEquipmentOptions = ExerciseEquipment.entries

val ExerciseDifficultyOptions = listOf("Principiante", "Intermedio", "Avanzado")

fun equipmentLabel(value: ExerciseEquipment): String = when (value) {
    ExerciseEquipment.NONE -> "Ninguno"
    ExerciseEquipment.DUMBBELLS -> "Mancuernas"
    ExerciseEquipment.BARBELL_PLATES -> "Barra y discos"
    ExerciseEquipment.KETTLEBELL -> "Kettlebell"
    ExerciseEquipment.STRENGTH_MACHINE -> "Máquina de fuerza"
    ExerciseEquipment.CABLES -> "Polea o cables"
    ExerciseEquipment.RESISTANCE_BANDS -> "Bandas elásticas"
    ExerciseEquipment.BENCH_BOX -> "Banco o cajón"
    ExerciseEquipment.PULLUP_DIP_BARS -> "Barra de dominadas o paralelas"
    ExerciseEquipment.SUSPENSION -> "TRX o suspensión"
    ExerciseEquipment.MEDICINE_BALL -> "Balón medicinal"
    ExerciseEquipment.CARDIO_MACHINE -> "Máquina cardiovascular"
    ExerciseEquipment.ADDED_WEIGHT -> "Lastre"
    ExerciseEquipment.OTHER -> "Otro"
}

fun trackingModeLabel(mode: TrackingMode): String = when (mode) {
    TrackingMode.WEIGHT_REPS -> "Peso y repeticiones"
    TrackingMode.BODYWEIGHT_REPS -> "Peso corporal y repeticiones"
    TrackingMode.BODYWEIGHT_ADDED_WEIGHT -> "Peso corporal con peso añadido"
    TrackingMode.BODYWEIGHT_ASSISTED -> "Peso corporal asistido"
    TrackingMode.DURATION -> "Duración"
    TrackingMode.DURATION_WEIGHT -> "Duración y peso"
    TrackingMode.DISTANCE_DURATION -> "Distancia y duración"
    TrackingMode.WEIGHT_DISTANCE -> "Peso y distancia"
}

fun trackingModeExample(mode: TrackingMode): String = when (mode) {
    TrackingMode.WEIGHT_REPS -> "Press de banca, remo o sentadilla con carga"
    TrackingMode.BODYWEIGHT_REPS -> "Flexiones, abdominales o sentadillas sin carga"
    TrackingMode.BODYWEIGHT_ADDED_WEIGHT -> "Dominadas o fondos con lastre"
    TrackingMode.BODYWEIGHT_ASSISTED -> "Dominadas asistidas o ejercicios con banda"
    TrackingMode.DURATION -> "Plancha, estiramiento o respiración"
    TrackingMode.DURATION_WEIGHT -> "Farmer hold o sentadilla isométrica con peso"
    TrackingMode.DISTANCE_DURATION -> "Correr, remar o pedalear"
    TrackingMode.WEIGHT_DISTANCE -> "Caminata del granjero o arrastre de trineo"
}

fun suggestedTrackingModes(equipment: ExerciseEquipment?): Set<TrackingMode> = when (equipment) {
    ExerciseEquipment.NONE -> setOf(TrackingMode.BODYWEIGHT_REPS, TrackingMode.DURATION, TrackingMode.DISTANCE_DURATION)
    ExerciseEquipment.DUMBBELLS,
    ExerciseEquipment.BARBELL_PLATES,
    ExerciseEquipment.STRENGTH_MACHINE,
    ExerciseEquipment.CABLES -> setOf(TrackingMode.WEIGHT_REPS, TrackingMode.DURATION_WEIGHT)
    ExerciseEquipment.KETTLEBELL,
    ExerciseEquipment.MEDICINE_BALL -> setOf(TrackingMode.WEIGHT_REPS, TrackingMode.DURATION_WEIGHT, TrackingMode.WEIGHT_DISTANCE)
    ExerciseEquipment.RESISTANCE_BANDS -> setOf(TrackingMode.BODYWEIGHT_ASSISTED, TrackingMode.BODYWEIGHT_REPS, TrackingMode.DURATION)
    ExerciseEquipment.PULLUP_DIP_BARS,
    ExerciseEquipment.SUSPENSION -> setOf(TrackingMode.BODYWEIGHT_REPS, TrackingMode.BODYWEIGHT_ASSISTED, TrackingMode.DURATION)
    ExerciseEquipment.ADDED_WEIGHT -> setOf(TrackingMode.BODYWEIGHT_ADDED_WEIGHT, TrackingMode.WEIGHT_DISTANCE)
    ExerciseEquipment.CARDIO_MACHINE -> setOf(TrackingMode.DISTANCE_DURATION, TrackingMode.DURATION)
    ExerciseEquipment.BENCH_BOX -> setOf(TrackingMode.BODYWEIGHT_REPS, TrackingMode.DURATION)
    else -> emptySet()
}

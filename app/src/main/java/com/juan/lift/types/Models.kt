package com.juan.lift.types

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import java.time.LocalDate

// ── Enums ────────────────────────────────────────────────────────────────

enum class MuscleGroup(val displayName: String) {
    PECHO("Pecho"), ESPALDA("Espalda"), HOMBROS("Hombros"),
    BICEPS("Bíceps"), TRICEPS("Tríceps"), CORE("Core"),
    CUADRICEPS("Cuádriceps"), ISQUIOTIBIALES("Isquiotibiales"),
    GLUTEOS("Glúteos"), PANTORRILLAS("Pantorrillas"),
    LUMBAR("Lumbar"), OBLICUOS("Oblicuos"),
    ANTEBRAZOS("Antebrazos"), ABDUCTORES("Abductores"),
    ADUCTORES("Aductores"), DORSALES("Dorsales"),
    ESPALDA_MEDIA("Espalda media"), TRAPECIOS("Trapecios"),
    CUELLO("Cuello"), FULL_BODY("Cuerpo Completo")
}

enum class Equipment(val displayName: String) {
    NINGUNO("Sin equipo"), MANCUERNAS("Mancuernas"),
    MAT_YOGA("Mat de yoga"), BANDA_ELASTICA("Banda elástica"),
    BARRA("Barra"), BANCO("Banco"), CABLE("Cable"),
    MAQUINA("Máquina"), PESA_RUSA("Pesa rusa"),
    BALON_MEDICINAL("Balón medicinal"), FITBALL("Fitball"),
    RODILLO_FOAM("Rodillo de espuma"), BARRA_EZ("Barra EZ"),
    OTRO("Otro")
}

enum class ExerciseType(val displayName: String) {
    FUERZA("Fuerza"), MOVILIDAD("Movilidad"), CARDIO("Cardio"),
    POSTURA("Postura"), CORE("Core"), ESTIRAMIENTO("Estiramiento")
}

enum class Restriction(val displayName: String) {
    SIN_SALTO("Sin saltos"), SIN_OVERHEAD("Sin overhead"),
    RODILLA_SENSIBLE("Rodilla sensible"), HOMBRO_SENSIBLE("Hombro sensible"),
    APTO_CASA("Apto para casa"), MANCUERNAS_LIGERAS("Mancuernas ligeras")
}

enum class DayType(val displayName: String) {
    FUERZA_A("Fuerza A"), FUERZA_B("Fuerza B"),
    POSTURA("Postura"), MOVILIDAD("Movilidad"),
    DESCANSO_ACTIVO("Descanso Activo"), CARDIO("Ritual Cardio")
}

enum class ExerciseStatus { PENDIENTE, HECHO, SALTADO, DOLOR }

enum class Difficulty(val displayName: String) {
    PRINCIPIANTE("Principiante"), INTERMEDIO("Intermedio"), AVANZADO("Avanzado")
}

enum class IntensityLevel(val displayName: String) {
    BAJA("Baja"), MEDIA("Media"), ALTA("Alta")
}

enum class ProfileAvatarStyle(val displayName: String) {
    HOMBRE("Hombre"), MUJER("Mujer")
}

// ── Exercise ─────────────────────────────────────────────────────────────

@Immutable
data class Exercise(
    val id: String,
    val name: String,
    val muscleGroups: List<MuscleGroup>,
    val equipment: Equipment = Equipment.NINGUNO,
    val type: ExerciseType = ExerciseType.FUERZA,
    val difficulty: Difficulty = Difficulty.PRINCIPIANTE,
    val safeFor: List<Restriction> = emptyList(),
    val description: String = "",
    val instructions: List<String> = emptyList(),
    val defaultSets: Int = 3,
    val defaultReps: String = "12",
    val isCustom: Boolean = false,
    val aliases: List<String> = emptyList(),
)

// ── Routine / Weekly Plan ────────────────────────────────────────────────

@Immutable
data class PlannedExercise(
    val exercise: Exercise,
    val sets: Int = 3,
    val reps: String = "12",
    val restSeconds: Int = 60,
)

@Immutable
data class DayPlan(
    val dayOfWeek: DayOfWeek,
    val dayType: DayType,
    val label: String,
    val exercises: List<PlannedExercise> = emptyList(),
    val warmup: PlannedExercise? = null,
    val estimatedMinutes: Int = 45,
    val intensity: IntensityLevel = IntensityLevel.MEDIA,
)

@Immutable
data class WeekPlan(
    val weekNumber: Int = 1,
    val name: String = "Enfoque",
    val days: List<DayPlan> = emptyList(),
)

// ── Active Session ───────────────────────────────────────────────────────

@Immutable
data class CompletedSet(
    val setNumber: Int,
    val reps: Int = 0,
    val weight: Float? = null,
    val durationSeconds: Int? = null,
)

@Immutable
data class SessionExercise(
    val planned: PlannedExercise,
    val status: ExerciseStatus = ExerciseStatus.PENDIENTE,
    val completedSets: List<CompletedSet> = emptyList(),
    val rpe: Int? = null,
    val painLevel: Int? = null,
    val note: String? = null,
)

// ── History / Progress ───────────────────────────────────────────────────

@Immutable
data class SessionLog(
    val id: String,
    val date: LocalDate,
    val dayType: DayType,
    val dayLabel: String,
    val exercises: List<LoggedExercise> = emptyList(),
    val totalMinutes: Int = 0,
    val wasStable: Boolean = false,
    val notes: String? = null,
)

@Immutable
data class LoggedExercise(
    val exerciseId: String,
    val exerciseName: String,
    val status: ExerciseStatus,
    val sets: List<CompletedSet> = emptyList(),
    val rpe: Int? = null,
    val painLevel: Int? = null,
    val note: String? = null,
)

// ── User Profile ─────────────────────────────────────────────────────────

@Immutable
data class SensitiveArea(
    val name: String,
    val severity: String,
)

@Immutable
data class UserProfile(
    val name: String = "Usuario",
    val avatarStyle: ProfileAvatarStyle = ProfileAvatarStyle.HOMBRE,
    val level: Difficulty = Difficulty.PRINCIPIANTE,
    val goals: List<String> = emptyList(),
    val sensitiveAreas: List<SensitiveArea> = emptyList(),
    val availableEquipment: List<Equipment> = emptyList(),
    val defaultRestSeconds: Int = 60,
    val notificationSound: String = "Zen Chime",
    val useMetric: Boolean = true,
    val activeDays: List<DayOfWeek> = emptyList(),
)

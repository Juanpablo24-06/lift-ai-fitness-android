package com.example.app_de_ejercicios.data

import java.time.LocalDate

enum class AvatarChoice { MAN, WOMAN, NEUTRAL }
enum class UnitPreference { KG, LB }
enum class ThemePreference { LIGHT, DARK, SYSTEM }
enum class TrackingMode { REPS, TIME, WEIGHT_REPS, RESISTANCE }

data class EthosProfile(
    val name: String = "",
    val avatar: AvatarChoice = AvatarChoice.NEUTRAL,
    val objective: String = "",
    val equipment: Set<String> = emptySet(),
    val units: UnitPreference = UnitPreference.KG,
    val theme: ThemePreference = ThemePreference.DARK,
    val dynamicColorEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val reminderTime: String = "08:00",
    val reminderDays: Set<Int> = emptySet(),
)

data class SavedExercise(
    val id: String,
    val name: String,
    val type: String,
    val mainMuscle: String,
    val secondaryMuscles: String = "",
    val equipment: String,
    val registerMethod: String,
    val restSeconds: Int,
    val illustration: String = "ethos_dumbbell_single",
    val isCustom: Boolean = true,
    val defaultSets: Int = 3,
    val defaultReps: String = "12",
    val durationSeconds: Int = 45,
    val trackingMode: TrackingMode = TrackingMode.REPS,
    val description: String = "",
)

data class RoutineExercise(
    val exerciseId: String,
    val restSeconds: Int = 60,
    val sets: Int = 3,
    val reps: String = "12",
    val durationSeconds: Int = 45,
)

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
    fun isActiveOn(date: LocalDate): Boolean {
        val start = startDate.toIsoDateOrNull()
        val end = endDate.toIsoDateOrNull()
        return isEnabled && (start == null || !date.isBefore(start)) && (end == null || !date.isAfter(end))
    }
}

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
)

data class WorkoutSession(
    val id: String,
    val routineId: String,
    val date: String,
    val minutes: Int,
    val completedExercises: Int,
)

data class EthosAppState(
    val onboardingCompleted: Boolean = true,
    val profile: EthosProfile = EthosProfile(),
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
            return routines.firstOrNull { it.id == activeRoutineId && it.isActiveOn(today) }
                ?: routines.firstOrNull { it.isActiveOn(today) }
        }
}

object BaseExercises {
    val all = listOf(
        SavedExercise("base_sentadilla_silla", "Sentadilla a silla", "Fuerza", "Piernas", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 45, illustration = "ethos_exercise_sentadilla_silla", isCustom = false, description = "Fortalece piernas y glúteos usando una silla como referencia para controlar profundidad y postura."),
        SavedExercise("base_sentadilla_goblet", "Sentadilla goblet", "Fuerza", "Piernas", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 75, illustration = "ethos_exercise_sentadilla_goblet", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Trabaja piernas, glúteos y core sosteniendo una mancuerna al frente para mantener el torso estable."),
        SavedExercise("base_remo_una_mano_mancuerna", "Remo a una mano con mancuerna", "Fuerza", "Espalda", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 75, illustration = "ethos_exercise_remo_una_mano_mancuerna", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Fortalece espalda y brazos con apoyo unilateral, ayudando a corregir desequilibrios entre lados."),
        SavedExercise("base_remo_inclinado_mancuernas", "Remo inclinado con mancuernas", "Fuerza", "Espalda", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 75, illustration = "ethos_exercise_remo_inclinado_mancuernas", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Desarrolla espalda media y control de cadera manteniendo el tronco inclinado y estable."),
        SavedExercise("base_flexiones_pared", "Flexiones contra pared", "Fuerza", "Pecho", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 45, illustration = "ethos_exercise_flexiones_pared", isCustom = false, description = "Activa pecho, hombros y brazos con una variante suave ideal para empezar o calentar."),
        SavedExercise("base_flexiones_inclinadas", "Flexiones inclinadas", "Fuerza", "Pecho", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 60, illustration = "ethos_exercise_flexiones_inclinadas", isCustom = false, description = "Trabaja empuje de torso con menor carga que una flexión en el suelo, manteniendo alineación completa."),
        SavedExercise("base_puente_gluteos", "Puente de glúteos", "Fuerza", "Glúteos", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 45, illustration = "ethos_exercise_puente_gluteos", isCustom = false, description = "Activa glúteos y cadena posterior elevando la cadera con control desde el suelo."),
        SavedExercise("base_puente_gluteo_una_pierna", "Puente de glúteo a una pierna", "Fuerza", "Glúteos", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 60, illustration = "ethos_exercise_puente_gluteo_una_pierna", isCustom = false, description = "Aumenta la intensidad del puente y mejora estabilidad de cadera trabajando una pierna por vez."),
        SavedExercise("base_peso_muerto_rumano_mancuernas", "Peso muerto rumano con mancuernas", "Fuerza", "Piernas", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 90, illustration = "ethos_exercise_peso_muerto_rumano_mancuernas", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Fortalece isquiotibiales, glúteos y espalda baja con patrón de bisagra de cadera."),
        SavedExercise("base_curl_biceps_mancuernas", "Curl de bíceps con mancuernas", "Fuerza", "Bíceps", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 60, illustration = "ethos_exercise_curl_biceps_mancuernas", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Aísla bíceps y antebrazo controlando el movimiento sin balancear el torso."),
        SavedExercise("base_elevacion_lateral_hombro", "Elevación lateral de hombro", "Fuerza", "Hombros", equipment = "Mancuernas", registerMethod = "Peso + repeticiones", restSeconds = 60, illustration = "ethos_exercise_elevacion_lateral_hombro", isCustom = false, trackingMode = TrackingMode.WEIGHT_REPS, description = "Trabaja deltoides laterales para mejorar estabilidad y forma de los hombros."),
        SavedExercise("base_plancha_antebrazos", "Plancha de antebrazos", "Core", "Core", equipment = "Mat", registerMethod = "Tiempo", restSeconds = 45, illustration = "ethos_exercise_plancha_antebrazos", isCustom = false, defaultReps = "", durationSeconds = 45, trackingMode = TrackingMode.TIME, description = "Desarrolla resistencia del core manteniendo una línea firme desde hombros hasta talones."),
        SavedExercise("base_plancha_lateral_rodillas", "Plancha lateral con rodillas apoyadas", "Core", "Core", equipment = "Mat", registerMethod = "Tiempo", restSeconds = 45, illustration = "ethos_exercise_plancha_lateral_rodillas", isCustom = false, defaultReps = "", durationSeconds = 30, trackingMode = TrackingMode.TIME, description = "Fortalece oblicuos y estabilidad lateral con una variante accesible apoyada en rodillas."),
        SavedExercise("base_bird_dog", "Bird-dog", "Core", "Core", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 30, illustration = "ethos_exercise_bird_dog", isCustom = false, description = "Mejora coordinación, estabilidad lumbar y control de core alternando brazo y pierna opuestos."),
        SavedExercise("base_dead_bug", "Dead bug", "Core", "Core", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 30, illustration = "ethos_exercise_dead_bug", isCustom = false, description = "Entrena core profundo manteniendo la espalda estable mientras mueves brazos y piernas."),
        SavedExercise("base_wall_slides", "Wall slides", "Movilidad", "Hombros", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 30, illustration = "ethos_exercise_wall_slides", isCustom = false, description = "Mejora movilidad de hombros y postura deslizando brazos contra la pared con control."),
        SavedExercise("base_apertura_toracica_suelo", "Apertura torácica en el suelo", "Movilidad", "Espalda", equipment = "Mat", registerMethod = "Tiempo", restSeconds = 30, illustration = "ethos_exercise_apertura_toracica_suelo", isCustom = false, defaultReps = "", durationSeconds = 40, trackingMode = TrackingMode.TIME, description = "Libera tensión del torso y mejora rotación torácica con un movimiento suave desde el suelo."),
        SavedExercise("base_elevacion_lateral_pierna_tumbado", "Elevación lateral de pierna tumbado", "Fuerza", "Glúteos", equipment = "Mat", registerMethod = "Repeticiones", restSeconds = 45, illustration = "ethos_exercise_elevacion_lateral_pierna_tumbado", isCustom = false, description = "Activa glúteo medio y estabilidad de cadera elevando la pierna de lado con control."),
        SavedExercise("base_abduccion_cadera_tobillera", "Abducción de cadera con tobillera", "Resistencia", "Glúteos", equipment = "Tobillera", registerMethod = "Resistencia", restSeconds = 60, illustration = "ethos_exercise_abduccion_cadera_tobillera", isCustom = false, trackingMode = TrackingMode.RESISTANCE, description = "Fortalece abductores y glúteo medio usando resistencia externa para controlar la cadera."),
        SavedExercise("base_elevacion_talones_pie", "Elevación de talones de pie", "Fuerza", "Pantorrillas", equipment = "Sin equipo", registerMethod = "Repeticiones", restSeconds = 45, illustration = "ethos_exercise_elevacion_talones_pie", isCustom = false, description = "Trabaja pantorrillas y estabilidad de tobillo elevando los talones desde una postura firme."),
    )
}

object EthosValidators {
    fun validateRoutine(routine: SavedRoutine): String? {
        val start = routine.startDate.toIsoDateOrNull()
        val end = routine.endDate.toIsoDateOrNull()
        return when {
            routine.name.isBlank() -> "Escribe un nombre para la rutina."
            routine.trainingDays.isEmpty() -> "Elige al menos un día de entrenamiento."
            routine.exercises.isEmpty() -> "Añade al menos un ejercicio."
            routine.startDate.isNotBlank() && start == null -> "Usa inicio con formato AAAA-MM-DD."
            routine.endDate.isNotBlank() && end == null -> "Usa fin con formato AAAA-MM-DD."
            start != null && end != null && end.isBefore(start) -> "La fecha de fin no puede ser anterior al inicio."
            else -> null
        }
    }
}

fun String.toIsoDateOrNull(): LocalDate? = runCatching {
    if (isBlank()) null else LocalDate.parse(this)
}.getOrNull()

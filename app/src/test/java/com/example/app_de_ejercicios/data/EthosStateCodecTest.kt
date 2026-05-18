package com.example.app_de_ejercicios.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EthosStateCodecTest {
    @Test
    fun roundTripPreservesUserCreatedData() {
        val state = EthosAppState(
            onboardingCompleted = true,
            profile = EthosProfile(
                name = "Ana Vera",
                avatar = AvatarChoice.WOMAN,
                objective = "Ganar fuerza",
                equipment = setOf("Mancuernas", "Bandas"),
                units = UnitPreference.KG,
                theme = ThemePreference.DARK,
                dynamicColorEnabled = true,
                colorTheme = ColorThemePreference.RED_BLUE,
                notificationsEnabled = false,
                reminderTime = "08:15",
                reminderDays = setOf(1, 3, 5),
            ),
            routines = listOf(
                SavedRoutine(
                    id = "r1",
                    name = "Casa",
                    objective = "Salud",
                    level = "Principiante",
                    daysPerWeek = 3,
                    durationMinutes = 45,
                    trainingDays = setOf(1, 3, 5),
                    suggestedTime = "07:30",
                    exercises = listOf(
                        RoutineExercise(
                            "base_sentadilla_goblet",
                            restSeconds = 75,
                            sets = 4,
                            reps = "10",
                            setPlans = listOf(
                                RoutineSetPlan(1, reps = "10", weightText = "12 kg", restSeconds = 75),
                                RoutineSetPlan(2, reps = "10", weightText = "12 kg", restSeconds = 75),
                                RoutineSetPlan(3, reps = "8", weightText = "14 kg", restSeconds = 90),
                                RoutineSetPlan(4, reps = "8", weightText = "14 kg", restSeconds = 90),
                            ),
                        ),
                        RoutineExercise(
                            "custom_1",
                            restSeconds = 30,
                            sets = 2,
                            durationSeconds = 45,
                            setPlans = listOf(
                                RoutineSetPlan(1, reps = "", durationSeconds = 45, restSeconds = 30),
                                RoutineSetPlan(2, reps = "", durationSeconds = 45, restSeconds = 30),
                            ),
                        ),
                    ),
                    restSeconds = 60,
                    startDate = "2026-05-04",
                    endDate = "2026-06-01",
                ),
                SavedRoutine(
                    id = "r2",
                    name = "Movilidad",
                    objective = "Recuperación",
                    level = "Suave",
                    daysPerWeek = 2,
                    durationMinutes = 25,
                    trainingDays = setOf(2, 5),
                    suggestedTime = "19:00",
                    exercises = listOf(
                        RoutineExercise(
                            "base_wall_slides",
                            setPlans = listOf(
                                RoutineSetPlan(1, reps = "12"),
                                RoutineSetPlan(2, reps = "12"),
                                RoutineSetPlan(3, reps = "12"),
                            ),
                        ),
                    ),
                    restSeconds = 45,
                    isEnabled = false,
                ),
            ),
            customExercises = listOf(
                SavedExercise(
                    id = "custom_1",
                    name = "Respiración baja",
                    type = "Movilidad",
                    mainMuscle = "Core",
                    equipment = "Sin equipo",
                    registerMethod = "Tiempo",
                    restSeconds = 30,
                    illustration = "ethos_plant",
                    defaultSets = 2,
                    defaultReps = "",
                    durationSeconds = 45,
                    trackingMode = TrackingMode.TIME,
                    description = "Respiración guiada para activar el core sin impacto.",
                    difficulty = "Principiante",
                    instructions = listOf("Respira por nariz.", "Mantén costillas suaves."),
                ),
            ),
            measures = listOf(BodyMeasure(id = "m1", date = "2026-04-26", weight = "72.4", waist = "80", note = "Inicio")),
            sessions = listOf(
                WorkoutSession(
                    id = "s1",
                    routineId = "r1",
                    date = "2026-04-26",
                    minutes = 38,
                    completedExercises = 2,
                    completedSets = 2,
                    completedReps = 20,
                    exerciseLogs = listOf(
                        WorkoutExerciseLog(
                            exerciseId = "base_sentadilla_goblet",
                            setsCompleted = 2,
                            repsCompleted = 20,
                            weightText = "12 kg",
                            setLogs = listOf(
                                WorkoutSetLog(1, repsCompleted = 10, weightText = "12 kg", restSeconds = 75),
                                WorkoutSetLog(2, repsCompleted = 10, weightText = "12 kg", restSeconds = 75),
                            ),
                        ),
                    ),
                ),
            ),
        )

        val decoded = EthosStateCodec.decode(EthosStateCodec.encode(state))

        assertEquals(state, decoded)
        assertTrue(decoded.hasRealProgress)
    }

    @Test
    fun defaultStateStartsWithOnboardingAndStableEthosTheme() {
        val state = EthosStateCodec.decode(null)

        assertFalse(state.onboardingCompleted)
        assertEquals(ThemePreference.DARK, state.profile.theme)
        assertEquals(ColorThemePreference.GREEN, state.profile.colorTheme)
        assertFalse(state.profile.dynamicColorEnabled)
    }

    @Test
    fun decoderPreservesStoredThemePreference() {
        val state = EthosAppState(
            onboardingCompleted = true,
            profile = EthosProfile(name = "Ana", theme = ThemePreference.DARK),
        )

        val decoded = EthosStateCodec.decode(EthosStateCodec.encode(state))

        assertEquals(ThemePreference.DARK, decoded.profile.theme)
    }

    @Test
    fun decoderPreservesStoredColorThemePreference() {
        val state = EthosAppState(
            onboardingCompleted = true,
            profile = EthosProfile(name = "Ana", colorTheme = ColorThemePreference.VIOLET_ORANGE),
        )

        val decoded = EthosStateCodec.decode(EthosStateCodec.encode(state))

        assertEquals(ColorThemePreference.VIOLET_ORANGE, decoded.profile.colorTheme)
    }

    @Test
    fun decoderPreservesOnboardingFlagValue() {
        val decoded = EthosStateCodec.decode(
            EthosStateCodec.encode(EthosAppState(onboardingCompleted = false)),
        )

        assertFalse(decoded.onboardingCompleted)
    }

    @Test
    fun generatedIdsAreUniqueForFastCreations() {
        val ids = List(100) { EthosStateCodec.newId("routine") }

        assertEquals(100, ids.toSet().size)
        assertTrue(ids.all { it.startsWith("routine_") })
    }

    @Test
    fun activeRoutineIgnoresDisabledRoutines() {
        val disabled = SavedRoutine(
            id = "disabled",
            name = "Pausada",
            objective = "Movilidad",
            level = "Suave",
            daysPerWeek = 2,
            durationMinutes = 25,
            trainingDays = setOf(2, 5),
            suggestedTime = "19:00",
            exercises = listOf(RoutineExercise("base_wall_slides")),
            restSeconds = 45,
            isEnabled = false,
        )
        val enabled = disabled.copy(id = "enabled", name = "Activa", isEnabled = true)
        val state = EthosAppState(routines = listOf(disabled, enabled), activeRoutineId = disabled.id)

        assertEquals(enabled, state.activeRoutine)
    }

    @Test
    fun activeRoutineIgnoresFutureScheduledRoutines() {
        val future = SavedRoutine(
            id = "future",
            name = "Luego",
            objective = "Movilidad",
            level = "Suave",
            daysPerWeek = 2,
            durationMinutes = 25,
            trainingDays = setOf(2, 5),
            suggestedTime = "19:00",
            exercises = listOf(RoutineExercise("base_wall_slides")),
            restSeconds = 45,
            startDate = "2999-01-01",
        )
        val active = future.copy(id = "active", name = "Ahora", startDate = "")
        val state = EthosAppState(routines = listOf(future, active), activeRoutineId = future.id)

        assertEquals(active, state.activeRoutine)
    }

    @Test
    fun decoderRestoresBlankAndDuplicateIds() {
        val routine = SavedRoutine(
            id = "",
            name = "Base",
            objective = "Salud",
            level = "Principiante",
            daysPerWeek = 2,
            durationMinutes = 35,
            trainingDays = setOf(1, 4),
            suggestedTime = "07:30",
            exercises = listOf(RoutineExercise("base_wall_slides")),
            restSeconds = 45,
        )
        val state = EthosAppState(
            routines = listOf(routine, routine.copy(id = "same"), routine.copy(id = "same", name = "Otra")),
        )

        val decoded = EthosStateCodec.decode(EthosStateCodec.encode(state))

        assertEquals(3, decoded.routines.size)
        assertTrue(decoded.routines.all { it.id.isNotBlank() })
        assertEquals(3, decoded.routines.map { it.id }.toSet().size)
    }

    @Test
    fun decoderIgnoresCorruptedStoredLines() {
        val decoded = EthosStateCodec.decode("ethos_state_v1\nnot-base64\n")

        assertTrue(decoded.routines.isEmpty())
        assertTrue(decoded.customExercises.isEmpty())
    }

    @Test
    fun routineValidationRejectsInvalidSchedule() {
        val valid = SavedRoutine(
            id = "r1",
            name = "Base",
            objective = "Salud",
            level = "Principiante",
            daysPerWeek = 2,
            durationMinutes = 35,
            trainingDays = setOf(1, 4),
            suggestedTime = "07:30",
            exercises = listOf(RoutineExercise("base_wall_slides")),
            restSeconds = 45,
        )

        assertEquals("Usa inicio con formato AAAA-MM-DD.", EthosValidators.validateRoutine(valid.copy(startDate = "mañana")))
        assertEquals("Usa fin con formato AAAA-MM-DD.", EthosValidators.validateRoutine(valid.copy(endDate = "fin")))
        assertEquals(
            "La fecha de fin no puede ser anterior al inicio.",
            EthosValidators.validateRoutine(valid.copy(startDate = "2026-05-10", endDate = "2026-05-01")),
        )
    }

    @Test
    fun routineValidationRejectsMissingRequiredData() {
        val valid = SavedRoutine(
            id = "r1",
            name = "Base",
            objective = "Salud",
            level = "Principiante",
            daysPerWeek = 2,
            durationMinutes = 35,
            trainingDays = setOf(1, 4),
            suggestedTime = "07:30",
            exercises = listOf(RoutineExercise("base_wall_slides")),
            restSeconds = 45,
        )

        assertEquals("Escribe un nombre para la rutina.", EthosValidators.validateRoutine(valid.copy(name = "")))
        assertEquals("Elige al menos un día de entrenamiento.", EthosValidators.validateRoutine(valid.copy(trainingDays = emptySet())))
        assertEquals("Añade al menos un ejercicio principal.", EthosValidators.validateRoutine(valid.copy(exercises = emptyList())))
        assertEquals(null, EthosValidators.validateRoutine(valid))
    }

    @Test
    fun durationEstimateUsesTimeRepsRestAndTransitions() {
        val strength = SavedExercise(
            id = "strength",
            name = "Fuerza",
            type = "Fuerza",
            mainMuscle = "Piernas",
            equipment = "Sin equipo",
            registerMethod = "Repeticiones",
            restSeconds = 60,
        )
        val timed = strength.copy(
            id = "timed",
            name = "Plancha",
            registerMethod = "Tiempo",
            trackingMode = TrackingMode.TIME,
            durationSeconds = 30,
        )
        val routine = SavedRoutine(
            id = "r1",
            name = "Base",
            objective = "",
            level = "",
            daysPerWeek = 1,
            durationMinutes = 0,
            trainingDays = setOf(1),
            suggestedTime = "07:30",
            exercises = listOf(
                RoutineExercise(
                    exerciseId = "strength",
                    restSeconds = 60,
                    sets = 2,
                    reps = "10",
                    setPlans = listOf(
                        RoutineSetPlan(1, reps = "10", restSeconds = 60),
                        RoutineSetPlan(2, reps = "8", restSeconds = 60),
                    ),
                ),
                RoutineExercise(
                    exerciseId = "timed",
                    sets = 1,
                    durationSeconds = 30,
                    setPlans = listOf(RoutineSetPlan(1, reps = "", durationSeconds = 30)),
                ),
            ),
            restSeconds = 60,
        )

        val seconds = estimateRoutineDurationSeconds(routine) { id -> listOf(strength, timed).firstOrNull { it.id == id } }

        assertEquals(177, seconds)
        assertEquals(3, estimateRoutineDurationMinutes(routine, listOf(strength, timed)))
    }

    @Test
    fun baseExerciseCatalogUsesLargeOfflineLibraryAndDescriptions() {
        assertTrue(BaseExercises.all.size >= 100)
        assertEquals(BaseExercises.all.size, BaseExercises.all.map { it.id }.toSet().size)
        assertTrue(BaseExercises.all.all { it.description.length > 40 })
        assertTrue(BaseExercises.all.any { it.instructions.isNotEmpty() })
        assertTrue(BaseExercises.all.any { it.equipment == "Sin equipo" })
        assertTrue(BaseExercises.all.any { it.type == "Movilidad" || it.type == "Estiramiento" })
    }

}

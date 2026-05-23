package com.juan.lift.config

import com.juan.lift.types.*
import java.text.Normalizer
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale

object AppDefaults {
    const val REST_SECONDS = 60
    const val WARMUP_MINUTES = 5
    const val SESSION_MINUTES = 45
}

object ExerciseDatabase {
    private val coreExercises: List<Exercise> by lazy(LazyThreadSafetyMode.NONE) { listOf(
        Exercise("e01", "Sentadilla Goblet", listOf(MuscleGroup.CUADRICEPS, MuscleGroup.GLUTEOS), Equipment.MANCUERNAS, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.MANCUERNAS_LIGERAS, Restriction.SIN_OVERHEAD, Restriction.SIN_SALTO), "Sentadilla sosteniendo una mancuerna frente al pecho.", listOf("Sostén la mancuerna a la altura del pecho", "Baja controladamente flexionando rodillas", "Mantén el torso erguido"), 3, "12"),
        Exercise("e02", "Flexiones", listOf(MuscleGroup.PECHO, MuscleGroup.TRICEPS), Equipment.NINGUNO, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.MANCUERNAS_LIGERAS), "Flexión de brazos clásica en el suelo.", listOf("Manos al ancho de hombros", "Baja el pecho al suelo", "Empuja de vuelta controladamente"), 3, "RPE 8"),
        Exercise("e03", "Plancha Abdominal", listOf(MuscleGroup.CORE), Equipment.MAT_YOGA, ExerciseType.CORE, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.RODILLA_SENSIBLE), "Isométrico de core en posición prona.", listOf("Antebrazos y puntas de los pies apoyados", "Cuerpo en línea recta", "Mantén la posición"), 2, "45 seg"),
        Exercise("e04", "Remo con Mancuerna", listOf(MuscleGroup.ESPALDA, MuscleGroup.BICEPS), Equipment.MANCUERNAS, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.MANCUERNAS_LIGERAS, Restriction.SIN_SALTO, Restriction.RODILLA_SENSIBLE), "Remo unilateral apoyado en banco o silla.", listOf("Apoya una mano y rodilla en banco", "Tira la mancuerna hacia la cadera", "Controla el descenso"), 3, "12"),
        Exercise("e05", "Puente de Glúteos", listOf(MuscleGroup.GLUTEOS, MuscleGroup.LUMBAR), Equipment.MAT_YOGA, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.RODILLA_SENSIBLE, Restriction.HOMBRO_SENSIBLE), "Elevación de cadera acostado boca arriba.", listOf("Pies apoyados, rodillas flexionadas", "Eleva la cadera apretando glúteos", "Baja controladamente"), 3, "15"),
        Exercise("e06", "Plancha Lateral", listOf(MuscleGroup.OBLICUOS, MuscleGroup.CORE), Equipment.MAT_YOGA, ExerciseType.CORE, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.RODILLA_SENSIBLE), "Isométrico lateral para oblicuos.", listOf("Apóyate sobre un antebrazo", "Mantén el cuerpo en línea", "Alterna lados"), 2, "30 seg"),
        Exercise("e07", "Apertura Torácica", listOf(MuscleGroup.HOMBROS, MuscleGroup.ESPALDA), Equipment.MAT_YOGA, ExerciseType.MOVILIDAD, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE, Restriction.RODILLA_SENSIBLE), "Rotación torácica para mejorar postura.", listOf("En cuadrupedia o acostado de lado", "Rota el torso abriendo el brazo", "Sigue la mano con la mirada"), 2, "10"),
        Exercise("e08", "Flexiones Diamante", listOf(MuscleGroup.TRICEPS, MuscleGroup.PECHO), Equipment.NINGUNO, ExerciseType.FUERZA, Difficulty.INTERMEDIO, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO), "Flexión con manos juntas en forma de diamante.", listOf("Manos formando un triángulo bajo el pecho", "Baja el pecho controladamente", "Empuja de vuelta"), 3, "10"),
        Exercise("e09", "Bird Dog", listOf(MuscleGroup.CORE, MuscleGroup.ESPALDA), Equipment.MAT_YOGA, ExerciseType.CORE, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE, Restriction.RODILLA_SENSIBLE), "Extensión contralateral en cuadrupedia.", listOf("En cuadrupedia estable", "Extiende brazo y pierna opuestos", "Mantén el core firme"), 3, "10"),
        Exercise("e10", "Curl con Mancuernas", listOf(MuscleGroup.BICEPS), Equipment.MANCUERNAS, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.MANCUERNAS_LIGERAS, Restriction.SIN_SALTO, Restriction.RODILLA_SENSIBLE), "Curl de bíceps clásico.", listOf("Brazos a los lados, codos fijos", "Flexiona levantando las mancuernas", "Baja controladamente"), 3, "12"),
        Exercise("e11", "Dead Bug", listOf(MuscleGroup.CORE), Equipment.MAT_YOGA, ExerciseType.CORE, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE, Restriction.RODILLA_SENSIBLE), "Anti-extensión de core boca arriba.", listOf("Acostado boca arriba, brazos arriba", "Extiende brazo y pierna opuestos", "Espalda baja pegada al suelo"), 3, "10"),
        Exercise("e12", "Movilidad Articular", listOf(MuscleGroup.FULL_BODY), Equipment.NINGUNO, ExerciseType.MOVILIDAD, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE, Restriction.RODILLA_SENSIBLE), "Flujo suave de movilidad articular general.", listOf("Círculos de cuello y hombros", "Rotaciones de cadera", "Flexiones de tobillo"), 1, "5 min"),
        Exercise("e13", "Cat-Cow", listOf(MuscleGroup.ESPALDA, MuscleGroup.CORE), Equipment.MAT_YOGA, ExerciseType.MOVILIDAD, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE, Restriction.RODILLA_SENSIBLE), "Gato-Vaca para movilidad espinal.", listOf("En cuadrupedia", "Arquea y redondea la espalda", "Respira con el movimiento"), 2, "10"),
        Exercise("e14", "Elevación Lateral", listOf(MuscleGroup.HOMBROS), Equipment.MANCUERNAS, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.MANCUERNAS_LIGERAS, Restriction.SIN_SALTO, Restriction.RODILLA_SENSIBLE), "Elevación lateral de hombros con mancuernas.", listOf("Brazos a los lados", "Eleva hasta la altura de hombros", "Baja controladamente"), 3, "12"),
        Exercise("e15", "Caminata Suave", listOf(MuscleGroup.FULL_BODY), Equipment.NINGUNO, ExerciseType.CARDIO, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE, Restriction.RODILLA_SENSIBLE), "Caminata consciente a ritmo moderado.", listOf("Ritmo sostenible", "Respiración nasal", "Postura erguida"), 1, "30 min"),
        Exercise("e16", "Zancada Estática", listOf(MuscleGroup.CUADRICEPS, MuscleGroup.GLUTEOS), Equipment.NINGUNO, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE), "Zancada sin desplazamiento.", listOf("Un pie adelante, otro atrás", "Baja la rodilla trasera al suelo", "Sube controladamente"), 3, "10"),
        Exercise("e17", "Superman", listOf(MuscleGroup.ESPALDA, MuscleGroup.LUMBAR), Equipment.MAT_YOGA, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.RODILLA_SENSIBLE), "Extensión de espalda boca abajo.", listOf("Acostado boca abajo", "Eleva brazos y piernas del suelo", "Mantén 2 segundos arriba"), 3, "12"),
        Exercise("e18", "Rotación Externa", listOf(MuscleGroup.HOMBROS), Equipment.BANDA_ELASTICA, ExerciseType.MOVILIDAD, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.HOMBRO_SENSIBLE, Restriction.RODILLA_SENSIBLE), "Rotación externa del hombro con banda.", listOf("Codo pegado al torso a 90°", "Rota el antebrazo hacia afuera", "Control en todo el rango"), 3, "15"),
        Exercise("e19", "Peso Muerto Rumano", listOf(MuscleGroup.ISQUIOTIBIALES, MuscleGroup.GLUTEOS), Equipment.MANCUERNAS, ExerciseType.FUERZA, Difficulty.INTERMEDIO, listOf(Restriction.APTO_CASA, Restriction.MANCUERNAS_LIGERAS, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE), "Hip hinge con mancuernas.", listOf("Pies al ancho de cadera", "Empuja la cadera hacia atrás", "Mancuernas deslizan por los muslos"), 3, "12"),
        Exercise("e20", "Sentadilla Isométrica", listOf(MuscleGroup.CUADRICEPS), Equipment.NINGUNO, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE), "Sentadilla estática contra la pared.", listOf("Espalda contra la pared", "Baja hasta 90° de rodillas", "Mantén la posición"), 3, "30 seg"),
        Exercise("e21", "Elevación de Pantorrillas", listOf(MuscleGroup.PANTORRILLAS), Equipment.NINGUNO, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE), "Elevación de talones de pie.", listOf("De pie, pies al ancho de cadera", "Sube a puntillas", "Baja controladamente"), 3, "15"),
        Exercise("e22", "Flujo de Caderas", listOf(MuscleGroup.GLUTEOS, MuscleGroup.ISQUIOTIBIALES), Equipment.MAT_YOGA, ExerciseType.MOVILIDAD, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.SIN_OVERHEAD, Restriction.HOMBRO_SENSIBLE, Restriction.RODILLA_SENSIBLE), "Secuencia de movilidad de cadera.", listOf("90/90, pigeon, frog", "Transiciones suaves", "Respira profundamente"), 2, "8"),
        Exercise("e23", "Press de Hombros", listOf(MuscleGroup.HOMBROS, MuscleGroup.TRICEPS), Equipment.MANCUERNAS, ExerciseType.FUERZA, Difficulty.INTERMEDIO, listOf(Restriction.APTO_CASA, Restriction.MANCUERNAS_LIGERAS, Restriction.SIN_SALTO, Restriction.RODILLA_SENSIBLE), "Press militar sentado con mancuernas.", listOf("Sentado, mancuernas a la altura de orejas", "Presiona hacia arriba", "Baja controladamente"), 3, "10"),
        Exercise("e24", "Face Pull con Banda", listOf(MuscleGroup.ESPALDA, MuscleGroup.HOMBROS), Equipment.BANDA_ELASTICA, ExerciseType.FUERZA, Difficulty.PRINCIPIANTE, listOf(Restriction.APTO_CASA, Restriction.SIN_SALTO, Restriction.RODILLA_SENSIBLE, Restriction.HOMBRO_SENSIBLE), "Tirón facial con banda elástica.", listOf("Banda a la altura de la cara", "Tira hacia atrás separando los codos", "Aprieta escápulas"), 3, "15"),
    ) }

    val all: List<Exercise> by lazy(LazyThreadSafetyMode.NONE) {
        (coreExercises + exerciseLibraryData)
            .distinctBy { it.id }
    }

    fun getById(id: String): Exercise? = all.find { it.id == id }

    fun filter(
        query: String = "",
        restrictions: List<Restriction> = emptyList(),
        muscleGroup: MuscleGroup? = null,
        equipment: Equipment? = null,
        type: ExerciseType? = null,
        difficulty: Difficulty? = null,
    ): List<Exercise> {
        if (
            query.isBlank() &&
            restrictions.isEmpty() &&
            muscleGroup == null &&
            equipment == null &&
            type == null &&
            difficulty == null
        ) {
            return all
        }

        val queryTerms = normalizeSearchText(query)
            .split(' ')
            .filter { it.isNotBlank() }

        return indexedAll
            .asSequence()
            .filter { indexed ->
                (queryTerms.isEmpty() || queryTerms.all { it in indexed.searchableText }) &&
                    (restrictions.isEmpty() || restrictions.all { it in indexed.exercise.safeFor }) &&
                    (muscleGroup == null || muscleGroup in indexed.exercise.muscleGroups) &&
                    (equipment == null || indexed.exercise.equipment == equipment) &&
                    (type == null || indexed.exercise.type == type) &&
                    (difficulty == null || indexed.exercise.difficulty == difficulty)
            }
            .map { it.exercise }
            .toList()
    }

    private val combiningMarksRegex = Regex("\\p{Mn}+")
    private val nonAlphanumericRegex = Regex("[^\\p{L}\\p{Nd}]+")

    private data class IndexedExercise(
        val exercise: Exercise,
        val searchableText: String,
    )

    private val indexedAll: List<IndexedExercise> by lazy(LazyThreadSafetyMode.NONE) {
        all.map { exercise ->
            IndexedExercise(exercise, buildSearchableText(exercise))
        }
    }

    private fun buildSearchableText(exercise: Exercise): String = normalizeSearchText(
        buildString {
            append(exercise.name)
            append(' ')
            append(exercise.description)
            append(' ')
            append(exercise.aliases.joinToString(" "))
            append(' ')
            append(exercise.muscleGroups.joinToString(" ") { it.displayName })
            append(' ')
            append(exercise.equipment.displayName)
            append(' ')
            append(exercise.type.displayName)
            append(' ')
            append(exercise.difficulty.displayName)
            append(' ')
            append(exercise.safeFor.joinToString(" ") { it.displayName })
            append(' ')
            append(exercise.instructions.joinToString(" "))
        },
    )

    private fun normalizeSearchText(value: String): String = Normalizer
        .normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(combiningMarksRegex, "")
        .replace(nonAlphanumericRegex, " ")
        .trim()
        .replace(Regex("\\s+"), " ")
}

object SampleData {

    val profile = UserProfile(
        name = "Juan",
        avatarStyle = ProfileAvatarStyle.HOMBRE,
        level = Difficulty.PRINCIPIANTE,
        goals = listOf("Movilidad Articular", "Fuerza Funcional"),
        sensitiveAreas = listOf(
            SensitiveArea("Hombro (Derecho)", "Moderado"),
            SensitiveArea("Rodilla (Izquierda)", "Recuperado"),
        ),
        availableEquipment = listOf(Equipment.MANCUERNAS, Equipment.MAT_YOGA),
        activeDays = listOf(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY,
        ),
    )

    private val db = ExerciseDatabase.all

    val warmup = PlannedExercise(db.first { it.id == "e12" }, 1, "5 min", 0)

    val todayPlan = DayPlan(
        dayOfWeek = LocalDate.now().dayOfWeek,
        dayType = DayType.FUERZA_A,
        label = "Fuerza A (Básico)",
        warmup = warmup,
        exercises = listOf(
            PlannedExercise(db.first { it.id == "e01" }, 3, "12", 60),
            PlannedExercise(db.first { it.id == "e02" }, 3, "RPE 8", 60),
            PlannedExercise(db.first { it.id == "e03" }, 2, "45 seg", 45),
            PlannedExercise(db.first { it.id == "e04" }, 3, "12", 60),
            PlannedExercise(db.first { it.id == "e05" }, 3, "15", 45),
        ),
        estimatedMinutes = 45,
        intensity = IntensityLevel.MEDIA,
    )

    val weekPlan = WeekPlan(
        weekNumber = 12,
        name = "Enfoque",
        days = listOf(
            todayPlan,
            DayPlan(DayOfWeek.TUESDAY, DayType.POSTURA, "Postura", listOf(PlannedExercise(db.first { it.id == "e07" }, 2, "10", 30)), warmup, 20, IntensityLevel.BAJA),
            DayPlan(DayOfWeek.WEDNESDAY, DayType.DESCANSO_ACTIVO, "Descanso Activo", listOf(PlannedExercise(db.first { it.id == "e15" }, 1, "30 min", 0)), null, 30, IntensityLevel.BAJA),
            DayPlan(DayOfWeek.THURSDAY, DayType.FUERZA_B, "Fuerza B", listOf(PlannedExercise(db.first { it.id == "e19" }, 3, "12", 60), PlannedExercise(db.first { it.id == "e23" }, 3, "10", 60), PlannedExercise(db.first { it.id == "e06" }, 2, "30 seg", 45)), warmup, 40, IntensityLevel.MEDIA),
            DayPlan(DayOfWeek.FRIDAY, DayType.MOVILIDAD, "Movilidad", listOf(PlannedExercise(db.first { it.id == "e22" }, 2, "8", 30), PlannedExercise(db.first { it.id == "e13" }, 2, "10", 30)), warmup, 25, IntensityLevel.BAJA),
            DayPlan(DayOfWeek.SATURDAY, DayType.CARDIO, "Ritual Cardio", listOf(PlannedExercise(db.first { it.id == "e15" }, 1, "30 min", 0)), null, 30, IntensityLevel.BAJA),
        ),
    )

    val sessionLogs = listOf(
        SessionLog("s01", LocalDate.now().minusDays(1), DayType.POSTURA, "Movilidad de Cadera", listOf(
            LoggedExercise("e22", "Flujo de Caderas", ExerciseStatus.HECHO, listOf(CompletedSet(1, 8), CompletedSet(2, 8)), 6, 0, null),
        ), 22, true),
        SessionLog("s02", LocalDate.now().minusDays(2), DayType.FUERZA_A, "Empuje Estructural", listOf(
            LoggedExercise("e08", "Flexiones Diamante", ExerciseStatus.HECHO, listOf(CompletedSet(1, 12), CompletedSet(2, 12), CompletedSet(3, 12)), 8, 0, "Hombro estable, sin molestias."),
            LoggedExercise("e20", "Sentadilla Isométrica", ExerciseStatus.HECHO, listOf(CompletedSet(1, 0, null, 45), CompletedSet(2, 0, null, 45)), 7, 1, null),
        ), 38, true),
    )

    val currentStreak = 14
    val completionPercent = 92
    val stabilityPercent = 88
}

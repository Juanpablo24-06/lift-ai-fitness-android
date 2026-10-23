package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseNameLocalizerTest {
    @Test
    fun localizesWholePhrasesWithoutMixedEnglishFragments() {
        val localized = localizeExerciseName("Standing_Front_Barbell_Raise_Over_Head")

        assertEquals("Elevación frontal de pie por encima de la cabeza con barra", localized.displayName)
        assertFalse(localized.displayName.contains("over", ignoreCase = true))
        assertFalse(localized.displayName.contains("barbell", ignoreCase = true))
    }

    @Test
    fun keepsAcceptedTechnicalNamesWhileLocalizingEquipment() {
        assertEquals(
            "Hip thrust con barra",
            localizeExerciseName("Barbell_Hip_Thrust").displayName,
        )
        assertEquals(
            "Press de banca con mancuerna",
            localizeExerciseName("Dumbbell_Bench_Press").displayName,
        )
    }

    @Test
    fun localizesCommonCardioAndPlyometricNamesNaturally() {
        assertEquals(
            "Salto diagonal alterno a una pierna",
            localizeExerciseName("Alternating Leg Diagonal Bound").displayName,
        )
        assertEquals(
            "Pase de pecho con balón medicinal",
            localizeExerciseName("Medicine Ball Chest Pass").displayName,
        )
        assertEquals("Sprint en banco", localizeExerciseName("Bench Sprint").displayName)
        assertEquals("Bicicleta reclinada", localizeExerciseName("Recumbent Bike").displayName)
        assertEquals("Ciclismo", localizeExerciseName("Bicycling").displayName)
        assertEquals("Apertura en máquina", localizeExerciseName("Butterfly").displayName)
        assertEquals("Talón al glúteo a una pierna", localizeExerciseName("Single Leg Butt Kick").displayName)
        assertEquals("Impulso a una pierna", localizeExerciseName("Single Leg Push-off").displayName)
        assertEquals("Salto alterno en cajón", localizeExerciseName("Box Skip").displayName)
        assertEquals(
            "Estiramiento dorsal por encima de la cabeza",
            localizeExerciseName("Overhead Lat").displayName,
        )
        assertEquals(
            "Lanzamiento de balón al suelo por encima de la cabeza",
            localizeExerciseName("Overhead Slam").displayName,
        )
        assertEquals(
            "Estiramiento de tríceps por encima de la cabeza",
            localizeExerciseName("Overhead Triceps").displayName,
        )
        assertEquals(
            "Sentadilla con barra a banco",
            localizeExerciseName("Barbell Squat To A Bench").displayName,
        )
        assertEquals("Abrazo con balón", localizeExerciseName("Hug A Ball").displayName)
    }

    @Test
    fun preservesSourceNameAndAliasesOnlyAsSearchMetadata() {
        val localized = localizeExerciseName(
            sourceName = "Standing_Barbell_Press",
            sourceAliases = listOf("press de pie con barra", "Standing Barbell Press"),
        )

        assertEquals("Press de pie con barra", localized.displayName)
        assertEquals(
            listOf(
                "Standing_Barbell_Press",
                "press de pie con barra",
                "Standing Barbell Press",
                "StandingBarbellPress",
                "pressdepieconbarra",
            ),
            localized.searchAliases,
        )
    }

    @Test
    fun baseCatalogSearchStillMatchesOriginalEnglishTerms() {
        val catalog = exerciseCatalogSnapshot(emptyList())
        val expected = catalog.baseExercises.first { exercise ->
            exercise.searchAliases.any { alias -> alias.contains("Over Head", ignoreCase = true) }
        }

        val results = catalog.filterBaseExercises(query = "overhead", limit = 20)

        assertTrue(results.any { it.id == expected.id })
        assertFalse(expected.name.contains("overhead", ignoreCase = true))
    }

    @Test
    fun baseCatalogHasNoCommonEnglishPositionOrEquipmentWords() {
        val commonEnglish = Regex(
            "\\b(?:barbell|dumbbells?|machine|bench|overhead|standing|seated|lying|incline|decline|kneeling|front|rear|side|" +
                "single|double|reverse|alternating|weighted|bodyweight|with|from|behind|above|below|" +
                "push[- ]?up|pull[- ]?up|sit[- ]?up|deadlift|squat|lunge|raise|extension|stretch|row|" +
                "dumbbell|cable|kettlebell|hamstring|shoulder|chest|back|butt|kick|off|skip|lat|slam|triceps|" +
                "hands|quick|step|release|response)\\b",
            RegexOption.IGNORE_CASE,
        )
        val residuals = BaseExercises.all
            .filter { commonEnglish.containsMatchIn(it.name) }
            .map { it.name }

        assertTrue("Términos ingleses residuales: ${residuals.take(20)}", residuals.isEmpty())
    }
}

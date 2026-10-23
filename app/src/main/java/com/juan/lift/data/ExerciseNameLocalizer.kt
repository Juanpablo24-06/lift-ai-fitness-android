package com.juan.lift.data

import java.util.Locale

/**
 * Localiza nombres del catálogo sin modificar el texto fuente que se usa para buscar.
 * Las reglas trabajan por frases completas para no producir traducciones parciales.
 */
internal data class LocalizedExerciseName(
    val displayName: String,
    val searchAliases: List<String>,
)

internal fun localizeExerciseName(
    sourceName: String,
    sourceAliases: List<String> = emptyList(),
): LocalizedExerciseName {
    val displayName = ExerciseNameLocalizer.localize(sourceName)
    val originalAliases = listOf(sourceName) + sourceAliases
    val compactAliases = originalAliases.map { value -> value.filter(Char::isLetterOrDigit) }
    val searchAliases = (originalAliases + compactAliases)
        .asSequence()
        .map(String::trim)
        .filter(String::isNotBlank)
        .distinctBy { it.lowercase(Locale.ROOT) }
        .toList()
    return LocalizedExerciseName(displayName = displayName, searchAliases = searchAliases)
}

private object ExerciseNameLocalizer {
    private val separatorRegex = Regex("[_\\-–—(),]+")
    private val whitespaceRegex = Regex("\\s+")
    private val tokenRegex = Regex("\\d+(?:/\\d+)+|[\\p{L}\\p{Nd}]+")

    private data class PhraseRule(val source: String, val target: String) {
        val pattern = Regex(
            "(?<![\\p{L}\\p{Nd}])${Regex.escape(source)}(?![\\p{L}\\p{Nd}])",
            RegexOption.IGNORE_CASE,
        )
    }

    private val phraseRules = listOf(
        PhraseRule("butterfly", "apertura en máquina"),
        PhraseRule("crunch hands overhead", "abdominal con brazos por encima de la cabeza"),
        PhraseRule("carioca quick step", "paso carioca rápido"),
        PhraseRule("chest push with run release", "pase de pecho con carrera"),
        PhraseRule("chest push from 3 point stance", "pase de pecho desde apoyo de tres puntos"),
        PhraseRule("chest push multiple response", "pase de pecho con respuesta múltiple"),
        PhraseRule("chest push single response", "pase de pecho con respuesta única"),
        PhraseRule("box jump multiple response", "saltos reactivos al cajón"),
        PhraseRule("calf stretch hands against wall", "estiramiento de pantorrilla con manos contra la pared"),
        PhraseRule("barbell step ups", "subidas al cajón con barra"),
        PhraseRule("dumbbell step ups", "subidas al cajón con mancuernas"),
        PhraseRule("step mill", "escaladora"),
        PhraseRule("quick leap", "salto rápido"),
        PhraseRule("cable rope overhead triceps extension", "extensión de tríceps por encima de la cabeza en polea con cuerda"),
        PhraseRule("standing overhead barbell triceps extension", "extensión de tríceps de pie por encima de la cabeza con barra"),
        PhraseRule("smith machine overhead shoulder press", "press de hombros por encima de la cabeza en máquina Smith"),
        PhraseRule("triceps overhead extension with rope", "extensión de tríceps por encima de la cabeza con cuerda"),
        PhraseRule("speed band overhead triceps", "extensión rápida de tríceps por encima de la cabeza con banda"),
        PhraseRule("seated overhead stretch", "estiramiento sentado por encima de la cabeza"),
        PhraseRule("single leg butt kick", "talón al glúteo a una pierna"),
        PhraseRule("double leg butt kick", "talones al glúteo con ambas piernas"),
        PhraseRule("single leg push off", "impulso a una pierna"),
        PhraseRule("catch and overhead throw", "recepción y lanzamiento por encima de la cabeza"),
        PhraseRule("overhead lat", "estiramiento dorsal por encima de la cabeza"),
        PhraseRule("overhead slam", "lanzamiento de balón al suelo por encima de la cabeza"),
        PhraseRule("overhead stretch", "estiramiento por encima de la cabeza"),
        PhraseRule("overhead triceps", "estiramiento de tríceps por encima de la cabeza"),
        PhraseRule("speed box squat", "sentadilla explosiva a cajón"),
        PhraseRule("speed squats", "sentadillas explosivas"),
        PhraseRule("box skip", "salto alterno en cajón"),
        PhraseRule("scissor kick", "tijeras"),
        PhraseRule("butt lift bridge", "elevación de cadera en puente"),
        PhraseRule("butt ups", "elevaciones de cadera"),
        PhraseRule("off of a dumbbell", "sobre una mancuerna"),
        PhraseRule("off pins", "desde soportes"),
        PhraseRule("alternating leg diagonal bound", "salto diagonal alterno a una pierna"),
        PhraseRule("medicine ball chest pass", "pase de pecho con balón medicinal"),
        PhraseRule("palms down dumbbell wrist curl over a bench", "curl de muñeca con palmas abajo y mancuerna sobre banco"),
        PhraseRule("palms down wrist curl over a bench", "curl de muñeca con palmas abajo sobre banco"),
        PhraseRule("palms up barbell wrist curl over a bench", "curl de muñeca con palmas arriba y barra sobre banco"),
        PhraseRule("palms up dumbbell wrist curl over a bench", "curl de muñeca con palmas arriba y mancuerna sobre banco"),
        PhraseRule("incline dumbbell flyes with a twist", "aperturas inclinadas con mancuernas y giro"),
        PhraseRule("front barbell squat to a bench", "sentadilla frontal con barra a banco"),
        PhraseRule("barbell squat to a bench", "sentadilla con barra a banco"),
        PhraseRule("dumbbell squat to a bench", "sentadilla con mancuernas a banco"),
        PhraseRule("calf raise on a dumbbell", "elevación de talones sobre mancuerna"),
        PhraseRule("hug a ball", "abrazo con balón"),
        PhraseRule("bicycling stationary", "bicicleta estática"),
        PhraseRule("recumbent bike", "bicicleta reclinada"),
        PhraseRule("bench sprint", "sprint en banco"),
        PhraseRule("bicycling", "ciclismo"),
        PhraseRule("standing front barbell raise over head", "elevación frontal de pie por encima de la cabeza con barra"),
        PhraseRule("see saw press", "press alterno"),
        PhraseRule("lower back curl", "curl lumbar"),
        PhraseRule("high cable curl", "curl en polea alta"),
        PhraseRule("drag curl", "curl de arrastre"),
        PhraseRule("concentration curls", "curl concentrado"),
        PhraseRule("overhead triceps extension", "extensión de tríceps por encima de la cabeza"),
        PhraseRule("standing dumbbell straight arm front delt raise above head", "elevación frontal de hombros de pie por encima de la cabeza con mancuerna"),
        PhraseRule("straight arm front delt raise above head", "elevación frontal de hombros por encima de la cabeza"),
        PhraseRule("wide grip rear pull up", "dominada con agarre amplio posterior"),
        PhraseRule("close grip push up", "flexión con agarre cerrado"),
        PhraseRule("push up", "flexión"),
        PhraseRule("pushup", "flexión"),
        PhraseRule("pull up", "dominada"),
        PhraseRule("pullup", "dominada"),
        PhraseRule("chin up", "dominada supina"),
        PhraseRule("chinup", "dominada supina"),
        PhraseRule("sit up", "abdominal"),
        PhraseRule("situp", "abdominal"),
        PhraseRule("ab rollout", "despliegue abdominal"),
        PhraseRule("ab roller", "rueda abdominal"),
        PhraseRule("hip thrust", "hip thrust"),
        PhraseRule("glute ham raise", "elevación de glúteos e isquiotibiales"),
        PhraseRule("glute bridge", "puente de glúteos"),
        PhraseRule("leg press", "prensa de piernas"),
        PhraseRule("leg curl", "curl de piernas"),
        PhraseRule("leg extension", "extensión de piernas"),
        PhraseRule("calf press", "prensa de pantorrillas"),
        PhraseRule("calf raise", "elevación de talones"),
        PhraseRule("hamstring curl", "curl de isquiotibiales"),
        PhraseRule("rear delt fly", "apertura posterior de hombros"),
        PhraseRule("rear delt raise", "elevación posterior de hombros"),
        PhraseRule("front delt raise", "elevación frontal de hombros"),
        PhraseRule("lateral raise", "elevación lateral"),
        PhraseRule("shoulder press", "press de hombros"),
        PhraseRule("chest press", "press de pecho"),
        PhraseRule("bench press", "press de banca"),
        PhraseRule("triceps extension", "extensión de tríceps"),
        PhraseRule("tricep extension", "extensión de tríceps"),
        PhraseRule("biceps curl", "curl de bíceps"),
        PhraseRule("bicep curl", "curl de bíceps"),
        PhraseRule("hammer curl", "curl martillo"),
        PhraseRule("preacher curl", "curl predicador"),
        PhraseRule("concentration curl", "curl concentrado"),
        PhraseRule("triceps kickback", "patada de tríceps"),
        PhraseRule("tricep kickback", "patada de tríceps"),
        PhraseRule("cable crossover", "cruce de poleas"),
        PhraseRule("face pull", "tirón a la cara"),
        PhraseRule("good morning", "buenos días"),
        PhraseRule("wood chop", "leñador"),
        PhraseRule("side bend", "inclinación lateral"),
        PhraseRule("reverse fly", "apertura inversa"),
        PhraseRule("cable rope", "polea con cuerda"),
        PhraseRule("battle ropes", "cuerdas de batalla"),
        PhraseRule("jump rope", "salto de cuerda"),
        PhraseRule("rope climb", "trepa de cuerda"),
        PhraseRule("box jump", "salto al cajón"),
        PhraseRule("step up", "subida al cajón"),
        PhraseRule("split squat", "sentadilla dividida"),
        PhraseRule("pistol squat", "sentadilla a una pierna"),
        PhraseRule("hack squat", "sentadilla hack"),
        PhraseRule("front squat", "sentadilla frontal"),
        PhraseRule("full squat", "sentadilla completa"),
        PhraseRule("chair squat", "sentadilla a silla"),
        PhraseRule("wall sit", "sentadilla isométrica"),
        PhraseRule("reverse lunge", "zancada inversa"),
        PhraseRule("walking lunge", "zancada caminando"),
        PhraseRule("overhead squat", "sentadilla por encima de la cabeza"),
        PhraseRule("bulgarian split", "búlgaro dividido"),
        PhraseRule("romanian deadlift", "peso muerto rumano"),
        PhraseRule("sumo deadlift", "peso muerto sumo"),
        PhraseRule("deadlift", "peso muerto"),
        PhraseRule("clean and press", "cargada y empuje"),
        PhraseRule("hang clean", "cargada colgante"),
        PhraseRule("power clean", "cargada de potencia"),
        PhraseRule("snatch", "arranque"),
        PhraseRule("windmill", "molino"),
        PhraseRule("crunches", "crunch"),
        PhraseRule("flyes", "aperturas"),
        PhraseRule("flyes", "aperturas"),
        PhraseRule("flye", "apertura"),
        PhraseRule("fly", "apertura"),
        PhraseRule("pushdown", "jalón de tríceps"),
        PhraseRule("pulldown", "jalón al pecho"),
        PhraseRule("pullover", "pullover"),
        PhraseRule("plank", "plancha"),
        PhraseRule("air bike", "bicicleta de aire"),
        PhraseRule("treadmill", "cinta de correr"),
        PhraseRule("stationary bike", "bicicleta estática"),
        PhraseRule("running", "carrera"),
        PhraseRule("sprint", "sprint"),
        PhraseRule("jump squat", "sentadilla con salto"),
        PhraseRule("kettlebell", "pesa rusa"),
        PhraseRule("medicine ball", "balón medicinal"),
        PhraseRule("stability ball", "fitball"),
        PhraseRule("resistance band", "banda elástica"),
        PhraseRule("smith machine", "máquina Smith"),
        PhraseRule("ez bar", "barra EZ"),
        PhraseRule("over head", "por encima de la cabeza"),
        PhraseRule("overhead", "por encima de la cabeza"),
        PhraseRule("behind the head", "detrás de la cabeza"),
        PhraseRule("behind head", "detrás de la cabeza"),
        PhraseRule("behind the neck", "detrás del cuello"),
        PhraseRule("behind neck", "detrás del cuello"),
        PhraseRule("behind the back", "detrás de la espalda"),
        PhraseRule("on the knees", "de rodillas"),
        PhraseRule("on knees", "de rodillas"),
        PhraseRule("all fours", "cuadrupedia"),
        PhraseRule("one arm", "a un brazo"),
        PhraseRule("two arm", "a dos brazos"),
        PhraseRule("one leg", "a una pierna"),
        PhraseRule("two leg", "a dos piernas"),
        PhraseRule("single leg", "a una pierna"),
        PhraseRule("two hand", "a dos manos"),
        PhraseRule("close grip", "agarre cerrado"),
        PhraseRule("wide grip", "agarre amplio"),
        PhraseRule("medium grip", "agarre medio"),
        PhraseRule("neutral grip", "agarre neutro"),
        PhraseRule("palms in", "palmas hacia dentro"),
        PhraseRule("palms up", "palmas hacia arriba"),
        PhraseRule("bent over", "inclinado"),
        PhraseRule("lying against", "tumbado sobre"),
        PhraseRule("from bench", "desde banco"),
        PhraseRule("with bands", "con bandas"),
        PhraseRule("with band", "con banda"),
    ).sortedByDescending { it.source.length }

    private val tokenTranslations = mapOf(
        "barbell" to "barra",
        "bar" to "barra",
        "dumbbell" to "mancuerna",
        "dumbbells" to "mancuernas",
        "cable" to "polea",
        "machine" to "máquina",
        "bench" to "banco",
        "band" to "banda",
        "bands" to "bandas",
        "plate" to "disco",
        "plates" to "discos",
        "rope" to "cuerda",
        "ball" to "balón",
        "bosu" to "bosu",
        "box" to "cajón",
        "smith" to "smith",
        "mat" to "mat",
        "weighted" to "con peso",
        "bodyweight" to "peso corporal",
        "assisted" to "asistida",
        "unassisted" to "sin asistencia",
        "alternate" to "alterno",
        "alternating" to "alterno",
        "double" to "doble",
        "single" to "unilateral",
        "reverse" to "inverso",
        "backward" to "hacia atrás",
        "forward" to "hacia delante",
        "front" to "frontal",
        "rear" to "posterior",
        "side" to "lateral",
        "upper" to "superior",
        "lower" to "inferior",
        "standing" to "de pie",
        "seated" to "sentado",
        "sitting" to "sentado",
        "lying" to "tumbado",
        "prone" to "boca abajo",
        "supine" to "boca arriba",
        "incline" to "inclinado",
        "decline" to "declinado",
        "kneeling" to "de rodillas",
        "upright" to "vertical",
        "bent" to "inclinado",
        "shoulder" to "hombro",
        "shoulders" to "hombros",
        "chest" to "pecho",
        "back" to "espalda",
        "arm" to "brazo",
        "arms" to "brazos",
        "leg" to "pierna",
        "legs" to "piernas",
        "head" to "cabeza",
        "neck" to "cuello",
        "wrist" to "muñeca",
        "ankle" to "tobillo",
        "elbow" to "codo",
        "forearm" to "antebrazo",
        "deltoid" to "deltoides",
        "delt" to "hombro",
        "glute" to "glúteo",
        "glutes" to "glúteos",
        "hamstring" to "isquiotibial",
        "hamstrings" to "isquiotibiales",
        "quad" to "cuádriceps",
        "quads" to "cuádriceps",
        "calf" to "pantorrilla",
        "calves" to "pantorrillas",
        "adductor" to "aductor",
        "adductors" to "aductores",
        "abductor" to "abductor",
        "abductors" to "abductores",
        "gastrocnemius" to "gemelo",
        "soleus" to "sóleo",
        "tibialis" to "tibial",
        "press" to "press",
        "curl" to "curl",
        "curls" to "curl",
        "raise" to "elevación",
        "raises" to "elevaciones",
        "extension" to "extensión",
        "extensions" to "extensiones",
        "stretch" to "estiramiento",
        "stretches" to "estiramientos",
        "lunge" to "zancada",
        "lunges" to "zancadas",
        "row" to "remo",
        "rows" to "remos",
        "squat" to "sentadilla",
        "squats" to "sentadillas",
        "crunch" to "crunch",
        "plank" to "plancha",
        "bridge" to "puente",
        "bridges" to "puentes",
        "dip" to "fondo",
        "dips" to "fondos",
        "kickback" to "patada atrás",
        "kickbacks" to "patadas atrás",
        "swing" to "balanceo",
        "swings" to "balanceos",
        "clean" to "cargada",
        "snatch" to "arranque",
        "jerk" to "envión",
        "power" to "potencia",
        "throw" to "lanzamiento",
        "throws" to "lanzamientos",
        "jump" to "salto",
        "jumps" to "saltos",
        "hop" to "salto",
        "hops" to "saltos",
        "walking" to "caminando",
        "walk" to "caminata",
        "run" to "carrera",
        "bike" to "bicicleta",
        "cycling" to "ciclismo",
        "bicycling" to "ciclismo",
        "stationary" to "estática",
        "recumbent" to "reclinada",
        "bound" to "salto",
        "pass" to "pase",
        "triceps" to "tríceps",
        "lat" to "dorsal",
        "slam" to "lanzamiento al suelo",
        "skip" to "salto alterno",
        "kick" to "patada",
        "butt" to "glúteo",
        "speed" to "explosivo",
        "catch" to "recepción",
        "off" to "",
        "rotation" to "rotación",
        "rotations" to "rotaciones",
        "twist" to "giro",
        "twists" to "giros",
        "circle" to "círculo",
        "circles" to "círculos",
        "rollout" to "despliegue",
        "roller" to "rueda",
        "shrug" to "encogimiento",
        "shrugs" to "encogimientos",
        "trainer" to "entrenador",
        "drill" to "ejercicio",
        "touches" to "toques",
        "touch" to "toque",
        "toe" to "punta del pie",
        "toes" to "puntas de los pies",
        "floor" to "suelo",
        "wall" to "pared",
        "chair" to "silla",
        "towel" to "toalla",
        "straight" to "recto",
        "extended" to "extendido",
        "extension" to "extensión",
        "rotator" to "rotador",
        "mobility" to "movilidad",
        "skater" to "patinador",
        "skating" to "patinaje",
        "swimming" to "natación",
        "sledgehammer" to "mazo",
        "hammer" to "martillo",
        "russian" to "ruso",
        "cuban" to "cubano",
        "wood" to "leñador",
        "atlas" to "atlas",
        "stone" to "piedra",
        "stones" to "piedras",
        "sled" to "trineo",
        "drag" to "arrastre",
        "pull" to "tirón",
        "push" to "empuje",
        "rope" to "cuerda",
        "and" to "y",
        "with" to "",
        "the" to "",
        "an" to "",
        // Phrase rules also produce the Spanish preposition "a", so preserve it.
        // The finite catalog entries that use the English article are handled above.
        "a" to "a",
        "of" to "de",
        "from" to "desde",
        "on" to "en",
        "to" to "a",
        "for" to "para",
        "against" to "contra",
        "at" to "en",
        "above" to "por encima de",
        "below" to "debajo de",
        "inner" to "interno",
        "outer" to "externo",
        "long" to "largo",
        "short" to "corto",
        "wide" to "amplio",
        "close" to "cerrado",
        "medium" to "medio",
        "neutral" to "neutro",
        "deep" to "profundo",
        "high" to "alto",
        "low" to "bajo",
        "full" to "completo",
        "deficit" to "con déficit",
        "stiff" to "rígido",
        "good" to "buenos",
        "morning" to "días",
        "vertical" to "vertical",
    )

    private val movementPhrases = listOf(
        "elevación de glúteos e isquiotibiales",
        "extensión de tríceps por encima de la cabeza",
        "apertura posterior de hombros",
        "elevación posterior de hombros",
        "elevación frontal de hombros",
        "elevación de talones",
        "curl de isquiotibiales",
        "curl de bíceps",
        "extensión de piernas",
        "curl de piernas",
        "press de banca",
        "press de hombros",
        "press de pecho",
        "prensa de pantorrillas",
        "prensa de piernas",
        "peso muerto rumano",
        "peso muerto",
        "puente de glúteos",
        "sentadilla por encima de la cabeza",
        "sentadilla a una pierna",
        "sentadilla frontal",
        "sentadilla dividida",
        "sentadilla completa",
        "sentadilla isométrica",
        "sentadilla",
        "zancada inversa",
        "zancada caminando",
        "zancada",
        "dominada supina",
        "dominada",
        "flexión",
        "abdominal",
        "despliegue abdominal",
        "rueda abdominal",
        "extensión de tríceps",
        "patada de tríceps",
        "inclinación lateral",
        "cruce de poleas",
        "tirón a la cara",
        "estiramiento",
        "apertura",
        "aperturas",
        "puente",
        "plancha",
        "remo",
        "press",
        "curl",
        "elevación",
        "extensión",
        "fondo",
        "fondos",
        "patada atrás",
        "balanceo",
        "cargada",
        "arranque",
        "envión",
        "lanzamiento",
        "crunch",
        "giro",
        "rotación",
        "salto",
        "caminata",
        "carrera",
        "bicicleta",
        "encogimiento",
        "pullover",
        "hip thrust",
        "molino",
    ).map { it.split(' ') }

    private val equipmentPhrases = listOf(
        listOf("máquina", "smith") to "máquina Smith",
        listOf("pesa", "rusa") to "pesa rusa",
        listOf("balón", "medicinal") to "balón medicinal",
        listOf("banda", "elástica") to "banda elástica",
        listOf("mancuernas") to "mancuernas",
        listOf("mancuerna") to "mancuerna",
        listOf("barra", "ez") to "barra EZ",
        listOf("barra") to "barra",
        listOf("polea") to "polea",
        listOf("máquina") to "máquina",
        listOf("banco") to "banco",
        listOf("pesa", "corporal") to "peso corporal",
        listOf("peso") to "peso",
        listOf("bandas") to "bandas",
        listOf("banda") to "banda",
        listOf("cuerda") to "cuerda",
        listOf("discos") to "discos",
        listOf("disco") to "disco",
        listOf("balón") to "balón",
        listOf("fitball") to "fitball",
        listOf("cajón") to "cajón",
    )

    fun localize(sourceName: String): String {
        val source = normalizeSource(sourceName)
        if (source.isBlank()) return sourceName.trim()

        phraseRules.firstOrNull { rule -> rule.source == source }?.let { exactRule ->
            return capitalize(exactRule.target)
        }

        var translated = source
        phraseRules.forEach { rule ->
            translated = rule.pattern.replace(translated, " ${rule.target} ")
        }

        val tokens = tokenRegex.findAll(translated)
            .map { tokenTranslations[it.value] ?: it.value }
            .flatMap { tokenRegex.findAll(it).map { nested -> nested.value } }
            .filter { it.isNotBlank() }
            .toList()
        return assemble(tokens)
    }

    private fun normalizeSource(sourceName: String): String = sourceName
        .replace('’', '\'')
        .lowercase(Locale.ROOT)
        .replace(separatorRegex, " ")
        .replace(whitespaceRegex, " ")
        .trim()

    private fun assemble(tokens: List<String>): String {
        if (tokens.isEmpty()) return ""
        val head = findMovement(tokens)
        if (head == null) return capitalize(tokens.joinToString(" ").cleanSpaces())

        val remaining = tokens.toMutableList()
        repeat(head.length) { remaining.removeAt(head.start) }
        val equipment = mutableListOf<String>()
        equipmentPhrases.forEach { (phrase, label) ->
            var index = findPhrase(remaining, phrase)
            while (index >= 0) {
                repeat(phrase.size) { remaining.removeAt(index) }
                equipment += label
                index = findPhrase(remaining, phrase)
            }
        }

        val modifiers = remaining
            .filterNot { it in setOf("con", "y") && equipment.isNotEmpty() }
            .joinToString(" ")
            .cleanSpaces()
            .replace("de pie frontal", "frontal de pie")
            .replace("sentado frontal", "frontal sentado")
            .replace("tumbado frontal", "frontal tumbado")
            .trim()
        val suffix = equipment.distinct().joinToString(" y ").takeIf { it.isNotBlank() }?.let { "con $it" }
        return listOf(head.phrase.joinToString(" "), modifiers, suffix)
            .filterNot { it.isNullOrBlank() }
            .joinToString(" ")
            .cleanSpaces()
            .let(::capitalize)
    }

    private data class MovementMatch(val start: Int, val length: Int, val phrase: List<String>)

    private fun findMovement(tokens: List<String>): MovementMatch? {
        movementPhrases.forEach { phrase ->
            val start = findPhrase(tokens, phrase)
            if (start >= 0) return MovementMatch(start, phrase.size, phrase)
        }
        return null
    }

    private fun findPhrase(tokens: List<String>, phrase: List<String>): Int {
        if (phrase.isEmpty() || phrase.size > tokens.size) return -1
        return (0..tokens.size - phrase.size).firstOrNull { start ->
            tokens.subList(start, start + phrase.size) == phrase
        } ?: -1
    }

    private fun String.cleanSpaces(): String = replace(whitespaceRegex, " ").trim()

    private fun capitalize(value: String): String = value.replaceFirstChar { char ->
        if (char.isLowerCase()) char.titlecase(Locale.ROOT) else char.toString()
    }
}

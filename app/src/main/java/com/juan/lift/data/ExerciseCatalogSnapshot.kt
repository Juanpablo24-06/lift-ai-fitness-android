package com.juan.lift.data

import java.text.Normalizer
import java.util.Locale

class ExerciseCatalogSnapshot(
    val baseExercises: List<SavedExercise>,
    val customExercises: List<SavedExercise>,
) {
    private val baseExerciseIds: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        baseExercises.mapTo(HashSet(baseExercises.size)) { it.id }
    }
    private val customOnlyExercises: List<SavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        if (customExercises.isEmpty()) {
            emptyList()
        } else {
            val seenIds = HashSet(baseExerciseIds)
            buildList {
                customExercises.forEach { exercise ->
                    if (seenIds.add(exercise.id)) add(exercise)
                }
            }
        }
    }
    val all: List<SavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        if (customOnlyExercises.isEmpty()) baseExercises else baseExercises + customOnlyExercises
    }
    private val baseById: Map<String, SavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) { baseExercises.associateBy { it.id } }
    private val customById: Map<String, SavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) { customOnlyExercises.associateBy { it.id } }
    val byId: Map<String, SavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        if (customById.isEmpty()) {
            baseById
        } else {
            buildMap(baseById.size + customById.size) {
                putAll(baseById)
                putAll(customById)
            }
        }
    }
    val baseCount: Int = baseExercises.size
    val totalCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) { baseCount + customOnlyExercises.size }

    private val allIndex: List<IndexedSavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) { all.toSearchIndex() }
    private val baseIndex: List<IndexedSavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) { baseExercises.toSearchIndex() }
    private val customIndex: List<IndexedSavedExercise> by lazy(LazyThreadSafetyMode.PUBLICATION) { customExercises.toSearchIndex() }
    private val allGroups: ExerciseFilterGroups by lazy(LazyThreadSafetyMode.PUBLICATION) { all.toFilterGroups() }
    private val baseGroups: ExerciseFilterGroups by lazy(LazyThreadSafetyMode.PUBLICATION) { baseExercises.toFilterGroups() }
    private val customGroups: ExerciseFilterGroups by lazy(LazyThreadSafetyMode.PUBLICATION) { customExercises.toFilterGroups() }

    fun find(id: String): SavedExercise? = baseById[id] ?: customById[id]

    fun prewarmSearchIndexes() {
        allIndex.size
        baseIndex.size
        customIndex.size
        allGroups.byFilter.size
        baseGroups.byFilter.size
        customGroups.byFilter.size
    }

    fun filterExercises(
        query: String = "",
        filter: String = "Todos",
        limit: Int = Int.MAX_VALUE,
    ): List<SavedExercise> = all.fastAllFiltered(query = query, filter = filter, limit = limit)
        ?: allGroups.fastFiltered(query = query, filter = filter, limit = limit)
        ?: allIndex.filtered(query = query, filter = filter, limit = limit)

    fun filterBaseExercises(
        query: String = "",
        filter: String = "Todos",
        limit: Int = Int.MAX_VALUE,
    ): List<SavedExercise> = baseExercises.fastAllFiltered(query = query, filter = filter, limit = limit)
        ?: baseGroups.fastFiltered(query = query, filter = filter, limit = limit)
        ?: baseIndex.filtered(query = query, filter = filter, limit = limit)

    fun filterCustomExercises(
        query: String = "",
        filter: String = "Todos",
        limit: Int = Int.MAX_VALUE,
    ): List<SavedExercise> = customExercises.fastAllFiltered(query = query, filter = filter, limit = limit)
        ?: customGroups.fastFiltered(query = query, filter = filter, limit = limit)
        ?: customIndex.filtered(query = query, filter = filter, limit = limit)
}

fun exerciseCatalogSnapshot(customExercises: List<SavedExercise>): ExerciseCatalogSnapshot =
    ExerciseCatalogSnapshotCache.snapshot(customExercises)

private object ExerciseCatalogSnapshotCache {
    private val baseOnlySnapshot: ExerciseCatalogSnapshot by lazy(LazyThreadSafetyMode.PUBLICATION) {
        ExerciseCatalogSnapshot(
            baseExercises = BaseExercises.all,
            customExercises = emptyList(),
        )
    }

    private val lock = Any()

    @Volatile
    private var lastCustomExercises: List<SavedExercise>? = null

    @Volatile
    private var lastSnapshot: ExerciseCatalogSnapshot? = null

    fun snapshot(customExercises: List<SavedExercise>): ExerciseCatalogSnapshot {
        if (customExercises.isEmpty()) return baseOnlySnapshot

        val cached = lastSnapshot
        if (cached != null && lastCustomExercises === customExercises) return cached

        return synchronized(lock) {
            val current = lastSnapshot
            if (current != null && lastCustomExercises === customExercises) {
                current
            } else {
                ExerciseCatalogSnapshot(
                    baseExercises = BaseExercises.all,
                    customExercises = customExercises,
                ).also { snapshot ->
                    lastCustomExercises = customExercises
                    lastSnapshot = snapshot
                }
            }
        }
    }
}

private data class IndexedSavedExercise(
    val exercise: SavedExercise,
    val searchableText: String,
    val type: String,
    val mainMuscle: String,
    val secondaryMuscles: String,
    val equipment: String,
)

private data class ExerciseFilterGroups(
    val all: List<SavedExercise>,
    val byFilter: Map<String, List<SavedExercise>>,
)

private fun List<SavedExercise>.toFilterGroups(): ExerciseFilterGroups {
    val filters = LinkedHashMap<String, MutableList<SavedExercise>>()
    fun add(filter: String, exercise: SavedExercise) {
        if (filter.isBlank()) return
        filters.getOrPut(filter) { mutableListOf() }.add(exercise)
    }

    forEach { exercise ->
        val type = exercise.type.normalizedSearchText()
        val mainMuscle = exercise.mainMuscle.normalizedSearchText()
        val equipment = exercise.equipment.normalizedSearchText()
        add(type, exercise)
        add(mainMuscle, exercise)
        add(equipment, exercise)
        if (equipment == "sin equipo") add("sin equipo", exercise)
        exercise.secondaryMuscles
            .normalizedSearchText()
            .split(' ')
            .filterTo(mutableSetOf()) { it.isNotBlank() }
            .forEach { add(it, exercise) }
    }

    return ExerciseFilterGroups(
        all = this,
        byFilter = filters.mapValues { (_, exercises) -> exercises.distinctBy { it.id } },
    )
}

private fun List<SavedExercise>.toSearchIndex(): List<IndexedSavedExercise> =
    map { exercise ->
        IndexedSavedExercise(
            exercise = exercise,
            searchableText = buildSearchableText(exercise),
            type = exercise.type.normalizedSearchText(),
            mainMuscle = exercise.mainMuscle.normalizedSearchText(),
            secondaryMuscles = exercise.secondaryMuscles.normalizedSearchText(),
            equipment = exercise.equipment.normalizedSearchText(),
        )
    }

private fun List<IndexedSavedExercise>.filtered(
    query: String,
    filter: String,
    limit: Int,
): List<SavedExercise> {
    val queryTerms = query.normalizedSearchText()
        .split(' ')
        .filter { it.isNotBlank() }
    val normalizedFilter = filter.normalizedSearchText()
    return asSequence()
        .filter { indexed ->
            indexed.matchesFilter(normalizedFilter) &&
                queryTerms.all { term -> term in indexed.searchableText }
        }
        .map { it.exercise }
        .let { sequence ->
            if (limit == Int.MAX_VALUE) sequence else sequence.take(limit.coerceAtLeast(0))
        }
        .toList()
}

private fun ExerciseFilterGroups.fastFiltered(
    query: String,
    filter: String,
    limit: Int,
): List<SavedExercise>? {
    if (query.isNotBlank()) return null
    val normalizedFilter = filter.normalizedSearchText()
    val source = if (normalizedFilter.isBlank() || normalizedFilter == "todos") {
        all
    } else {
        byFilter[normalizedFilter].orEmpty()
    }
    val sequence = source.asSequence()
    return if (limit == Int.MAX_VALUE) sequence.toList() else sequence.take(limit.coerceAtLeast(0)).toList()
}

private fun List<SavedExercise>.fastAllFiltered(
    query: String,
    filter: String,
    limit: Int,
): List<SavedExercise>? {
    if (query.isNotBlank()) return null
    val normalizedFilter = filter.normalizedSearchText()
    if (normalizedFilter.isNotBlank() && normalizedFilter != "todos") return null
    return if (limit == Int.MAX_VALUE) toList() else asSequence().take(limit.coerceAtLeast(0)).toList()
}

private fun IndexedSavedExercise.matchesFilter(filter: String): Boolean = when {
    filter.isBlank() || filter == "todos" -> true
    filter == "sin equipo" -> equipment == "sin equipo"
    type == filter -> true
    mainMuscle == filter -> true
    filter in mainMuscle -> true
    filter in secondaryMuscles -> true
    else -> false
}

private fun buildSearchableText(exercise: SavedExercise): String = buildString {
    append(exercise.name)
    append(' ')
    append(exercise.type)
    append(' ')
    append(exercise.mainMuscle)
    append(' ')
    append(exercise.secondaryMuscles)
    append(' ')
    append(exercise.equipment)
    append(' ')
    append(exercise.registerMethod)
    append(' ')
    append(exercise.description)
    append(' ')
    append(exercise.difficulty)
    append(' ')
    append(exercise.instructions.joinToString(" "))
}.normalizedSearchText()

private val combiningMarksRegex = Regex("\\p{Mn}+")
private val nonAlphanumericRegex = Regex("[^\\p{L}\\p{Nd}]+")
private val whitespaceRegex = Regex("\\s+")

private fun String.normalizedSearchText(): String = Normalizer
    .normalize(lowercase(Locale.ROOT), Normalizer.Form.NFD)
    .replace(combiningMarksRegex, "")
    .replace(nonAlphanumericRegex, " ")
    .trim()
    .replace(whitespaceRegex, " ")

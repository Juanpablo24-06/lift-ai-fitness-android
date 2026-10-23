package com.juan.lift.data

data class RoutineEditorEntry(
    val uiId: String,
    val item: RoutineExercise,
)

fun RoutineExercise.toRoutineEditorEntry(): RoutineEditorEntry = RoutineEditorEntry(
    uiId = LiftStateCodec.newId("routine_exercise"),
    item = this,
)

data class RoutineEditableSnapshot(
    val name: String,
    val objective: String,
    val level: String,
    val trainingDays: Set<Int>,
    val suggestedTime: String,
    val exercises: List<RoutineExercise>,
    val restSeconds: Int,
    val isEnabled: Boolean,
    val startDate: String,
    val endDate: String,
)

fun SavedRoutine.toRoutineEditableSnapshot(
    exercises: List<RoutineExercise> = this.exercises,
): RoutineEditableSnapshot = RoutineEditableSnapshot(
    name = name,
    objective = objective,
    level = level,
    trainingDays = trainingDays,
    suggestedTime = suggestedTime,
    exercises = exercises,
    restSeconds = restSeconds,
    isEnabled = isEnabled,
    startDate = startDate,
    endDate = endDate,
)

fun hasUnsavedRoutineChanges(
    original: SavedRoutine,
    draft: SavedRoutine,
    entries: List<RoutineEditorEntry>,
): Boolean = original.toRoutineEditableSnapshot() !=
    draft.toRoutineEditableSnapshot(entries.map { it.item })

data class RoutineEditorEntryKey(
    val exerciseId: String,
    val section: RoutineExerciseSection,
)

data class RoutineEditorRestoreResult(
    val entries: List<RoutineEditorEntry>,
    val expandedIds: Set<String>,
)

fun RoutineEditorEntry.key(): RoutineEditorEntryKey = RoutineEditorEntryKey(item.exerciseId, item.section)

fun restoreRoutineEditorEntries(
    currentEntries: List<RoutineEditorEntry>,
    targetItems: List<RoutineExercise>,
    expandedKeys: Set<RoutineEditorEntryKey>,
): RoutineEditorRestoreResult {
    val currentByKey = currentEntries.groupBy(RoutineEditorEntry::key)
        .mapValues { (_, entries) -> entries.toMutableList() }
    val restored = targetItems.map { item ->
        val key = RoutineEditorEntryKey(item.exerciseId, item.section)
        currentByKey[key]?.takeIf { it.isNotEmpty() }?.removeAt(0)?.copy(item = item)
            ?: item.toRoutineEditorEntry()
    }
    return RoutineEditorRestoreResult(
        entries = restored,
        expandedIds = restored.filter { it.key() in expandedKeys }.map { it.uiId }.toSet(),
    )
}

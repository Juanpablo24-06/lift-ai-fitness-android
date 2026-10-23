package com.juan.lift.ui.screens.flows

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.juan.lift.data.*
import com.juan.lift.data.RoutineEditorEntry
import com.juan.lift.data.toRoutineEditorEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class CreateRoutineUiState(
    val name: String = "",
    val trainingDays: Set<Int> = emptySet(),
    val suggestedTime: String = "07:30",
    val reminderEnabled: Boolean = false,
    val entries: List<RoutineEditorEntry> = emptyList(),
    val expandedIds: Set<String> = emptySet(),
    val submitting: Boolean = false,
    val error: String = "",
) {
    fun entries(section: RoutineExerciseSection) = entries.filter { it.item.section == section }
}

/** Shared by the creator and its exercise picker, scoped to the creator's navigation entry. */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class CreateRoutineViewModel(private val savedState: SavedStateHandle, repository: LiftRepository? = null) : ViewModel() {
    val exerciseCatalog: StateFlow<ExerciseCatalogSnapshot?> = repository?.state
        ?.map { it.customExercises }?.distinctUntilChanged()
        ?.mapLatest { custom -> withContext(Dispatchers.Default) { exerciseCatalogSnapshot(custom).also { it.prewarmLookupData() } } }
        ?.stateIn(viewModelScope, SharingStarted.Eagerly, null) ?: MutableStateFlow(null)
    val picker by lazy { com.juan.lift.ui.ExercisePickerState(savedState, viewModelScope, exerciseCatalog) }
    private val routineId = savedState.get<String>("routineId")
        ?: LiftStateCodec.newId("routine").also { savedState["routineId"] = it }
    private val restored = LiftStateCodec.decode(savedState["routineDraft"]).routines.firstOrNull()
    private val restoredIds = savedState.get<ArrayList<String>>("entryIds").orEmpty()
    private val mutableState = MutableStateFlow(CreateRoutineUiState(
        name = restored?.name.orEmpty(),
        trainingDays = restored?.trainingDays.orEmpty(),
        suggestedTime = restored?.suggestedTime ?: "07:30",
        reminderEnabled = savedState["reminderEnabled"] ?: false,
        entries = restored?.exercises.orEmpty().mapIndexed { index, item ->
            restoredIds.getOrNull(index)?.let { RoutineEditorEntry(it, item) } ?: item.toRoutineEditorEntry()
        },
        expandedIds = savedState.get<ArrayList<String>>("expandedIds").orEmpty().toSet(),
    ))
    val uiState = mutableState.asStateFlow()

    private fun asRoutine(state: CreateRoutineUiState) = SavedRoutine(
        id = routineId, name = state.name, objective = "", level = "",
        daysPerWeek = state.trainingDays.size, durationMinutes = 0,
        trainingDays = state.trainingDays, suggestedTime = state.suggestedTime,
        exercises = state.entries.map { it.item },
        restSeconds = state.entries(RoutineExerciseSection.MAIN).firstOrNull()?.item?.restSeconds
            ?: state.entries.firstOrNull()?.item?.restSeconds ?: 60,
        isEnabled = state.trainingDays.isNotEmpty(), startDate = "", endDate = "",
    )

    private fun change(transform: (CreateRoutineUiState) -> CreateRoutineUiState) {
        if (mutableState.value.submitting) return
        val next = transform(mutableState.value)
        savedState["routineDraft"] = LiftStateCodec.encode(LiftAppState(routines = listOf(asRoutine(next))))
        savedState["entryIds"] = ArrayList(next.entries.map { it.uiId })
        savedState["expandedIds"] = ArrayList(next.expandedIds)
        savedState["reminderEnabled"] = next.reminderEnabled
        mutableState.value = next
    }

    fun changeName(value: String) = change { it.copy(name = value.take(34), error = "") }
    fun toggleDay(index: Int) {
        if (index !in 0..6) return
        val day = index + 1
        change { it.copy(trainingDays = if (day in it.trainingDays) it.trainingDays - day else it.trainingDays + day, error = "") }
    }
    fun setReminder(time: String) = change { it.copy(suggestedTime = time, reminderEnabled = true, error = "") }
    fun removeReminder() = change { it.copy(reminderEnabled = false, error = "") }
    fun setExpandedIds(ids: Set<String>) = change { state ->
        state.copy(expandedIds = ids.intersect(state.entries.map { it.uiId }.toSet()))
    }
    fun toggleExercise(exercise: SavedExercise, section: RoutineExerciseSection) = change { state ->
        val existing = state.entries(section).firstOrNull { it.item.exerciseId == exercise.id }
        if (existing != null) state.copy(entries = state.entries - existing, expandedIds = state.expandedIds - existing.uiId, error = "")
        else {
            val entry = buildRoutineExercise(exercise, section).toRoutineEditorEntry()
            val warmup = state.entries(RoutineExerciseSection.WARMUP)
            val main = state.entries(RoutineExerciseSection.MAIN)
            state.copy(
                entries = if (section == RoutineExerciseSection.WARMUP) warmup + entry + main else warmup + main + entry,
                expandedIds = state.expandedIds + entry.uiId, error = "",
            )
        }
    }
    fun editEntry(id: String, item: RoutineExercise) = change { state ->
        state.copy(entries = state.entries.map { if (it.uiId == id) it.copy(item = item.copy(section = it.item.section)) else it }, error = "")
    }
    fun deleteEntries(ids: Set<String>) = change {
        it.copy(entries = it.entries.filterNot { entry -> entry.uiId in ids }, expandedIds = it.expandedIds - ids, error = "")
    }
    fun moveEntry(id: String, section: RoutineExerciseSection, index: Int) = change { state ->
        val entry = state.entries.find { it.uiId == id } ?: return@change state
        val remaining = state.entries.filterNot { it.uiId == id }
        val destination = remaining.filter { it.item.section == section }.toMutableList()
        destination.add(index.coerceIn(0, destination.size), entry.copy(item = entry.item.copy(section = section)))
        val other = remaining.filter { it.item.section != section }
        state.copy(entries = if (section == RoutineExerciseSection.WARMUP) destination + other else other + destination, error = "")
    }
    fun submit(catalog: ExerciseCatalogSnapshot?, save: (SavedRoutine) -> Unit) {
        val state = uiState.value
        if (state.submitting) return
        if (catalog == null) {
            mutableState.value = state.copy(error = "Preparando ejercicios. Intenta de nuevo en un momento.")
            return
        }
        val draft = asRoutine(state).copy(name = state.name.trim().ifBlank { "Mi rutina" }, suggestedTime = if (state.reminderEnabled) state.suggestedTime else "")
        val routine = draft.copy(durationMinutes = estimateRoutineDurationMinutes(draft, catalog.all))
        val validation = LiftValidators.validateRoutine(routine)
        if (validation != null) {
            mutableState.value = state.copy(error = validation)
            return
        }
        mutableState.value = state.copy(submitting = true, error = "")
        try {
            save(routine)
        } catch (failure: Exception) {
            mutableState.value = state.copy(error = "No pudimos crear la rutina. Intenta de nuevo.")
        }
    }
    companion object {
        fun factory(repository: LiftRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { CreateRoutineViewModel(createSavedStateHandle(), repository) }
        }
    }
}

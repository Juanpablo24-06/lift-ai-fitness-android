package com.juan.lift.ui.screens.routines

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.juan.lift.data.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RoutineDetailUiState(
    val routine: SavedRoutine? = null,
    val entries: List<RoutineEditorEntry> = emptyList(),
    val editing: Boolean = false,
    val activationRequested: Boolean = false,
    val error: String = "",
)

/** The retained routine scene owns one editor, including during its closing animation. */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class RoutineDetailViewModel(
    private val repository: LiftRepository,
    private val savedState: SavedStateHandle,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    private val catalogDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val scope = CoroutineScope(viewModelScope.coroutineContext + dispatcher)
    private fun decode(key: String) = LiftStateCodec.decode(savedState[key]).routines.firstOrNull()
    private var baseline = decode("detailBaseline")
    private val restored = decode("detailDraft")
    private val ids = savedState.get<ArrayList<String>>("detailEntryIds").orEmpty()
    private val mutableState = MutableStateFlow(RoutineDetailUiState(
        routine = restored,
        entries = restored?.exercises.orEmpty().mapIndexed { index, item ->
            ids.getOrNull(index)?.let { RoutineEditorEntry(it, item) } ?: item.toRoutineEditorEntry()
        },
        editing = savedState["detailEditing"] ?: false,
        activationRequested = savedState["detailActivation"] ?: false,
    ))
    val uiState = mutableState.asStateFlow()
    val exerciseCatalog: StateFlow<ExerciseCatalogSnapshot?> = repository.state
        .map { it.customExercises }.distinctUntilChanged()
        .mapLatest { custom -> withContext(catalogDispatcher) { exerciseCatalogSnapshot(custom).also { it.prewarmLookupData() } } }
        .stateIn(scope, SharingStarted.Eagerly, null)
    val picker by lazy { com.juan.lift.ui.ExercisePickerState(savedState, scope, exerciseCatalog, catalogDispatcher) }

    init {
        scope.launch {
            repository.state.map { it.routines }.distinctUntilChanged().collect { routines ->
                val state = uiState.value
                val latest = routines.find { it.id == state.routine?.id }
                // Keep the outgoing surface even if deletion has already removed the template.
                if (!state.editing && latest != null && latest != state.routine) {
                    baseline = latest
                    publish(state.copy(routine = latest, entries = restoreRoutineEditorEntries(state.entries, latest.exercises, emptySet()).entries))
                }
            }
        }
    }

    private fun publish(next: RoutineDetailUiState) {
        fun encode(value: SavedRoutine?) = value?.let { LiftStateCodec.encode(LiftAppState(routines = listOf(it))) }
        savedState["detailDraft"] = encode(next.routine)
        savedState["detailBaseline"] = encode(baseline)
        savedState["detailEntryIds"] = ArrayList(next.entries.map { it.uiId })
        savedState["detailEditing"] = next.editing
        savedState["detailActivation"] = next.activationRequested
        mutableState.value = next
    }

    fun open(id: String, activateAfterSchedule: Boolean = false): Boolean {
        val routine = repository.state.value.routines.find { it.id == id } ?: return false
        baseline = routine
        publish(RoutineDetailUiState(routine, routine.exercises.map { it.toRoutineEditorEntry() }, activateAfterSchedule, activateAfterSchedule))
        return true
    }

    fun ensureOpen(id: String, activateAfterSchedule: Boolean = false) {
        if (uiState.value.routine?.id != id) open(id, activateAfterSchedule)
    }

    fun release(id: String) {
        if (uiState.value.routine?.id != id) return
        baseline = null
        publish(RoutineDetailUiState())
    }

    fun beginEditing(requestActivation: Boolean = false) {
        val state = uiState.value
        if (state.routine == null) return
        if (!state.editing) baseline = repository.state.value.routines.find { it.id == state.routine.id } ?: state.routine
        publish(state.copy(editing = true, activationRequested = state.activationRequested || requestActivation, error = ""))
    }

    fun requestSchedule() {
        beginEditing(requestActivation = true)
        publish(uiState.value.copy(error = "Elige al menos un día para activar esta rutina."))
    }

    fun hasDraftChanges(): Boolean {
        val state = uiState.value
        return baseline?.let { source -> state.routine?.let { hasUnsavedRoutineChanges(source, it, state.entries) } } ?: false
    }

    fun cancelEditing(expandedKeys: Set<RoutineEditorEntryKey>): Set<String> {
        val state = uiState.value
        val original = repository.state.value.routines.find { it.id == state.routine?.id } ?: baseline
        val restored = restoreRoutineEditorEntries(state.entries, original?.exercises.orEmpty(), expandedKeys)
        baseline = original
        publish(state.copy(routine = original, entries = restored.entries, editing = false, activationRequested = false, error = ""))
        return restored.expandedIds
    }

    private fun edit(transform: (RoutineDetailUiState) -> RoutineDetailUiState) {
        if (uiState.value.editing) publish(transform(uiState.value))
    }
    fun changeName(value: String) = edit { it.copy(routine = it.routine?.copy(name = value.take(34)), error = "") }
    fun changeDays(days: Set<Int>) = edit {
        val valid = days.filter { day -> day in 1..7 }.toSet()
        it.copy(routine = it.routine?.copy(trainingDays = valid, daysPerWeek = valid.size), error = "")
    }
    fun setReminder(time: String) = edit { it.copy(routine = it.routine?.copy(suggestedTime = time), error = "") }
    private fun updateEntries(entries: List<RoutineEditorEntry>) = edit {
        it.copy(entries = entries, routine = it.routine?.copy(exercises = entries.map { entry -> entry.item }), error = "")
    }
    fun editEntry(id: String, item: RoutineExercise) = updateEntries(uiState.value.entries.map { if (it.uiId == id) it.copy(item = item.copy(section = it.item.section)) else it })
    fun deleteEntries(ids: Set<String>) = updateEntries(uiState.value.entries.filterNot { it.uiId in ids })
    fun addExercise(exercise: SavedExercise, section: RoutineExerciseSection): String? {
        if (!uiState.value.editing) return null
        val entry = buildRoutineExercise(exercise, section).toRoutineEditorEntry()
        val entries = uiState.value.entries + entry
        updateEntries(entries.filter { it.item.section == RoutineExerciseSection.WARMUP } + entries.filter { it.item.section == RoutineExerciseSection.MAIN })
        return entry.uiId
    }
    fun moveEntry(id: String, section: RoutineExerciseSection, index: Int) {
        val entries = uiState.value.entries
        val entry = entries.find { it.uiId == id } ?: return
        val remaining = entries.filterNot { it.uiId == id }
        val destination = remaining.filter { it.item.section == section }.toMutableList()
        destination.add(index.coerceIn(0, destination.size), entry.copy(item = entry.item.copy(section = section)))
        val other = remaining.filter { it.item.section != section }
        updateEntries(if (section == RoutineExerciseSection.WARMUP) destination + other else other + destination)
    }

    fun saveEditing(): Boolean {
        val state = uiState.value
        val current = state.routine ?: return false
        if (!state.editing) return false
        val catalog = exerciseCatalog.value ?: return false
        val latest = repository.state.value.routines.find { it.id == current.id }
        if (latest == null) {
            publish(state.copy(error = "Esta rutina ya no existe."))
            return false
        }
        if (state.activationRequested && current.trainingDays.isEmpty()) {
            publish(state.copy(error = "Elige al menos un día para activar esta rutina."))
            return false
        }
        // Merge edited fields into the current template. Scheduling metadata belongs to other actions.
        val base = latest.copy(name = current.name.trim().ifBlank { "Mi rutina" }, trainingDays = current.trainingDays,
            daysPerWeek = current.trainingDays.size, suggestedTime = current.suggestedTime, exercises = state.entries.map { it.item },
            isEnabled = (state.activationRequested || latest.isEnabled) && current.trainingDays.isNotEmpty())
        val normalized = base.copy(durationMinutes = estimateRoutineDurationMinutes(base, catalog.all))
        val validation = LiftValidators.validateRoutine(normalized.copy(startDate = "", endDate = ""))
        if (validation != null) {
            publish(state.copy(error = validation))
            return false
        }
        return try {
            repository.saveRoutine(normalized)
            baseline = normalized
            publish(state.copy(routine = normalized, editing = false, activationRequested = false, error = ""))
            true
        } catch (_: Exception) {
            publish(state.copy(error = "No pudimos guardar la rutina. Intenta de nuevo."))
            false
        }
    }

    fun deleteRoutine() { uiState.value.routine?.let { repository.deleteRoutine(it.id) } }

    companion object {
        fun factory(repository: LiftRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { RoutineDetailViewModel(repository, createSavedStateHandle()) }
        }
    }
}

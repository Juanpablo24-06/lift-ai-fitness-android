package com.juan.lift.ui.screens.flows

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan.lift.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

enum class ExerciseSearchMode { QUICK, LIBRARY }

data class ExerciseSearchUiState(
    val query: String = "",
    val filter: String = "Todos",
    val catalog: ExerciseCatalogSnapshot? = null,
    val results: List<SavedExercise> = emptyList(),
    val base: List<SavedExercise> = emptyList(),
    val custom: List<SavedExercise> = emptyList(),
    val hasMoreBase: Boolean = false,
    val hasMoreCustom: Boolean = false,
    val loading: Boolean = false,
    val error: String = "",
)

private data class ExerciseSearchRequest(val query: String, val filter: String, val baseLimit: Int, val customLimit: Int, val enabled: Boolean, val retry: Int = 0)

/** Search work is cancelled when its inputs change; queries and paging survive recreation. */
class ExerciseSearchViewModel(
    repository: LiftRepository,
    private val savedState: SavedStateHandle,
    private val mode: ExerciseSearchMode,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    private val worker: CoroutineDispatcher = Dispatchers.Default,
    private val debounceMillis: Long = if (mode == ExerciseSearchMode.QUICK) 65 else 90,
) : ViewModel() {
    private val scope = CoroutineScope(viewModelScope.coroutineContext + dispatcher)
    private val request = MutableStateFlow(ExerciseSearchRequest(savedState["query"] ?: "", savedState["filter"] ?: "Todos",
        savedState["baseLimit"] ?: 40, savedState["customLimit"] ?: 40, mode == ExerciseSearchMode.LIBRARY))
    private val mutableState = MutableStateFlow(ExerciseSearchUiState(query = request.value.query, filter = request.value.filter,
        loading = request.value.enabled))
    val uiState = mutableState.asStateFlow()
    init {
        scope.launch {
            combine(repository.state.map { it.customExercises }.distinctUntilChanged(), request) { custom, request -> custom to request }
                .collectLatest { (custom, input) ->
                    if (!input.enabled) {
                        mutableState.value = uiState.value.copy(
                            catalog = uiState.value.catalog?.let { exerciseCatalogSnapshot(custom) }, loading = false,
                        )
                        return@collectLatest
                    }
                    mutableState.value = uiState.value.copy(query = input.query, filter = input.filter, loading = true, error = "")
                    try {
                        if (input.query.isNotBlank()) delay(debounceMillis)
                        val next = withContext(worker) {
                            val catalog = exerciseCatalogSnapshot(custom)
                            if (mode == ExerciseSearchMode.QUICK) {
                                ExerciseSearchUiState(input.query, input.filter, catalog,
                                    results = catalog.filterExercises(input.query, input.filter, limit = 10))
                            } else {
                                val base = catalog.filterBaseExercises(input.query, input.filter, limit = input.baseLimit + 1)
                                val own = catalog.filterCustomExercises(input.query, input.filter, limit = input.customLimit + 1)
                                ExerciseSearchUiState(input.query, input.filter, catalog, base = base.take(input.baseLimit), custom = own.take(input.customLimit),
                                    hasMoreBase = base.size > input.baseLimit, hasMoreCustom = own.size > input.customLimit)
                            }
                        }
                        mutableState.value = next
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        mutableState.value = uiState.value.copy(loading = false, error = "No pudimos preparar los ejercicios. Intenta de nuevo.")
                    }
                }
        }
    }
    private fun change(next: ExerciseSearchRequest) {
        savedState["query"] = next.query
        savedState["filter"] = next.filter
        savedState["baseLimit"] = next.baseLimit
        savedState["customLimit"] = next.customLimit
        mutableState.value = uiState.value.copy(query = next.query, filter = next.filter, error = "")
        request.value = next
    }
    fun setEnabled(enabled: Boolean) = change(request.value.copy(enabled = enabled))
    fun changeQuery(value: String) = change(request.value.copy(query = value, baseLimit = 40, customLimit = 40))
    fun chooseFilter(value: String) = change(request.value.copy(filter = value, baseLimit = 40, customLimit = 40))
    fun clearSearch() = change(request.value.copy(query = "", filter = "Todos", baseLimit = 40, customLimit = 40))
    fun showMoreBase() = change(request.value.copy(baseLimit = request.value.baseLimit + 40))
    fun showMoreCustom() = change(request.value.copy(customLimit = request.value.customLimit + 40))
    fun retry() = change(request.value.copy(enabled = true, retry = request.value.retry + 1))
}

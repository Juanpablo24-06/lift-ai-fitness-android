package com.juan.lift.ui

import androidx.lifecycle.SavedStateHandle
import com.juan.lift.data.ExerciseCatalogSnapshot
import com.juan.lift.data.SavedExercise
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class ExercisePickerUiState(
    val query: String = "",
    val filter: String = "Todos",
    val exercises: List<SavedExercise> = emptyList(),
    val loading: Boolean = true,
    val hasMore: Boolean = false,
)

private data class PickerRequest(val query: String, val filter: String, val limit: Int)

/** Search owned by a routine flow's ViewModel, not by each visual picker instance. */
class ExercisePickerState(
    private val savedState: SavedStateHandle,
    scope: CoroutineScope,
    catalog: StateFlow<ExerciseCatalogSnapshot?>,
    private val worker: CoroutineDispatcher = Dispatchers.Default,
    private val debounceMillis: Long = 90,
) {
    private val request = MutableStateFlow(PickerRequest(savedState["pickerQuery"] ?: "", savedState["pickerFilter"] ?: "Todos", savedState["pickerLimit"] ?: 70))
    private val mutableState = MutableStateFlow(ExercisePickerUiState(query = request.value.query, filter = request.value.filter))
    val uiState = mutableState.asStateFlow()
    init {
        scope.launch {
            combine(catalog, request) { catalog, request -> catalog to request }.collectLatest { (catalog, request) ->
                mutableState.value = uiState.value.copy(query = request.query, filter = request.filter, loading = true)
                if (catalog == null) return@collectLatest
                if (request.query.isNotBlank()) delay(debounceMillis)
                val result = withContext(worker) { catalog.filterExercises(request.query, request.filter, limit = request.limit + 1) }
                mutableState.value = ExercisePickerUiState(request.query, request.filter, result.take(request.limit), false, result.size > request.limit)
            }
        }
    }
    private fun change(next: PickerRequest) {
        savedState["pickerQuery"] = next.query
        savedState["pickerFilter"] = next.filter
        savedState["pickerLimit"] = next.limit
        mutableState.value = uiState.value.copy(query = next.query, filter = next.filter)
        request.value = next
    }
    fun reset() = change(PickerRequest("", "Todos", 70))
    fun changeQuery(value: String) = change(request.value.copy(query = value, limit = 70))
    fun chooseFilter(value: String) = change(request.value.copy(filter = value, limit = 70))
    fun showMore() = change(request.value.copy(limit = request.value.limit + 70))
}

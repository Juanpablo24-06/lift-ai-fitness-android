package com.juan.lift.ui

import androidx.lifecycle.SavedStateHandle
import com.juan.lift.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Test

class ExercisePickerStateTest {
    @Test fun routineOwnerRestoresSearchAndPageAndResetsWhenOpeningANewPicker() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val custom = (1..150).map { SavedExercise(id = "custom-$it", name = "Ejercicio prueba $it", type = "Personalizado",
                equipment = "Sin equipo", mainMuscle = "Core", registerMethod = "Repeticiones", restSeconds = 60) }
            val catalog = MutableStateFlow<ExerciseCatalogSnapshot?>(exerciseCatalogSnapshot(custom))
            val saved = SavedStateHandle()
            val picker = ExercisePickerState(saved, scope, catalog, Dispatchers.Unconfined, 0)
            picker.changeQuery("Ejercicio prueba")
            assertEquals(70, picker.uiState.value.exercises.size)
            assertTrue(picker.uiState.value.hasMore)
            picker.showMore()
            assertEquals(140, picker.uiState.value.exercises.size)
            val restored = ExercisePickerState(saved, scope, catalog, Dispatchers.Unconfined, 0)
            assertEquals(picker.uiState.value, restored.uiState.value)
            restored.reset()
            assertEquals("", restored.uiState.value.query)
            assertEquals("Todos", restored.uiState.value.filter)
            assertEquals(70, restored.uiState.value.exercises.size)
        } finally { scope.cancel() }
    }
    @Test fun aPickerWaitsForCatalogWithoutDroppingItsQuery() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val catalog = MutableStateFlow<ExerciseCatalogSnapshot?>(null)
            val picker = ExercisePickerState(SavedStateHandle(), scope, catalog, Dispatchers.Unconfined, 0)
            picker.changeQuery("No existe")
            assertTrue(picker.uiState.value.loading)
            catalog.value = exerciseCatalogSnapshot(emptyList())
            assertEquals("No existe", picker.uiState.value.query)
            assertFalse(picker.uiState.value.loading)
            assertTrue(picker.uiState.value.exercises.isEmpty())
        } finally { scope.cancel() }
    }
}

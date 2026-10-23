package com.juan.lift.ui.screens.flows

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.juan.lift.data.BodyMeasure
import com.juan.lift.data.LiftStateCodec
import com.juan.lift.data.UnitPreference
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class MeasureInputField { WEIGHT, WAIST, CHEST, ARM, LEG, HIP, NOTE, DATE }

data class AddMeasureUiState(
    val fields: Map<MeasureInputField, String>,
    val error: String = "",
    val submitting: Boolean = false,
) {
    operator fun get(field: MeasureInputField): String = fields[field].orEmpty()
}

class AddMeasureViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    private val mutableState = MutableStateFlow(AddMeasureUiState(
        fields = MeasureInputField.entries.associateWith { field ->
            savedState.get<String>(field.name) ?: if (field == MeasureInputField.DATE) LocalDate.now().toString() else ""
        },
    ))
    val uiState = mutableState.asStateFlow()

    init {
        mutableState.value.fields.forEach { (field, value) -> savedState[field.name] = value }
    }

    fun change(field: MeasureInputField, value: String) {
        if (mutableState.value.submitting) return
        val next = if (field == MeasureInputField.DATE) value.take(10) else value
        savedState[field.name] = next
        mutableState.value = mutableState.value.copy(fields = mutableState.value.fields + (field to next), error = "")
    }

    fun submit(unit: UnitPreference, save: (BodyMeasure) -> Unit) {
        val state = mutableState.value
        if (state.submitting) return
        val error = when {
            runCatching { LocalDate.parse(state[MeasureInputField.DATE]) }.isFailure -> "Escribe una fecha válida con formato AAAA-MM-DD."
            MeasureInputField.entries.filter { it != MeasureInputField.DATE }.none { state[it].isNotBlank() } -> "Agrega al menos un dato o una nota."
            else -> ""
        }
        if (error.isNotBlank()) {
            mutableState.value = state.copy(error = error)
            return
        }
        val id = savedState.get<String>("measureId") ?: LiftStateCodec.newId("measure").also { savedState["measureId"] = it }
        mutableState.value = state.copy(submitting = true)
        runCatching {
            save(BodyMeasure(
                id = id, date = state[MeasureInputField.DATE], weight = state[MeasureInputField.WEIGHT],
                waist = state[MeasureInputField.WAIST], chest = state[MeasureInputField.CHEST],
                arm = state[MeasureInputField.ARM], leg = state[MeasureInputField.LEG],
                hip = state[MeasureInputField.HIP], note = state[MeasureInputField.NOTE], weightUnit = unit,
            ))
        }.onFailure {
            mutableState.value = state.copy(error = "No pudimos guardar la medida. Intenta de nuevo.")
        }
    }
}

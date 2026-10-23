package com.juan.lift.ui.screens.flows

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.juan.lift.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ExerciseTextField { NAME, DESCRIPTION, SETS, REPS, DURATION, REST }

class CreateExerciseViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    private val id = savedState.get<String>("exerciseId") ?: LiftStateCodec.newId("exercise").also { savedState["exerciseId"] = it }
    private val mutableState = MutableStateFlow(restoreDraft())
    val uiState = mutableState.asStateFlow()

    private fun change(transform: (ExerciseCreationState) -> ExerciseCreationState) {
        if (uiState.value.submitInProgress) return
        val next = transform(uiState.value).copy(error = "")
        persist(next)
        mutableState.value = next
    }

    fun changeText(field: ExerciseTextField, value: String) = change {
        when (field) {
            ExerciseTextField.NAME -> it.copy(name = value)
            ExerciseTextField.DESCRIPTION -> it.copy(description = value)
            ExerciseTextField.SETS -> it.copy(defaultSets = value)
            ExerciseTextField.REPS -> it.copy(defaultReps = value)
            ExerciseTextField.DURATION -> it.copy(durationSeconds = value)
            ExerciseTextField.REST -> it.copy(restSeconds = value)
        }
    }
    fun clearError() { mutableState.value = uiState.value.copy(error = "") }
    fun reportImageError(message: String) { mutableState.value = uiState.value.copy(error = message) }
    fun chooseEquipment(value: ExerciseEquipment, custom: String = "") = change { it.copy(equipment = value, customEquipment = custom) }
    fun choosePrimaryMuscle(value: String, custom: String = "") = change { it.selectPrimaryMuscle(value, custom) }
    fun chooseSecondaryMuscles(values: List<String>) = change { state ->
        state.copy(secondaryMuscles = values.map(String::trim).filter(String::isNotBlank)
            .filterNot { it.equals(state.resolvedPrimaryMuscle(), ignoreCase = true) }.distinctBy(String::lowercase))
    }
    fun chooseTrackingMode(value: TrackingMode) = change { it.copy(trackingMode = value) }
    fun beginEquipmentSelection() = change { it.copy(selectorText = it.customEquipment, selectorError = "") }
    fun beginPrimarySelection() = change { it.copy(selectorText = it.customPrimaryMuscle, selectorError = "") }
    fun beginSecondarySelection() = change { it.copy(selectorText = "", selectorError = "", pendingSecondaryMuscles = it.secondaryMuscles) }
    fun changeSelectorText(value: String) = change { it.copy(selectorText = value, selectorError = "") }
    fun confirmCustomValue(): String? {
        val value = uiState.value.selectorText.trim()
        if (value.isBlank()) {
            change { it.copy(selectorError = "Escribe un nombre.") }
            return null
        }
        return value
    }
    fun togglePendingSecondary(value: String) = change { state ->
        val exists = state.pendingSecondaryMuscles.any { it.equals(value, ignoreCase = true) }
        state.copy(pendingSecondaryMuscles = if (exists) state.pendingSecondaryMuscles.filterNot { it.equals(value, ignoreCase = true) } else state.pendingSecondaryMuscles + value)
    }
    fun addCustomSecondary(): Boolean {
        val value = confirmCustomValue() ?: return false
        if (value.equals(uiState.value.resolvedPrimaryMuscle(), ignoreCase = true)) {
            change { it.copy(selectorError = "Ya es el músculo primario.") }
            return false
        }
        change { state -> state.copy(
            pendingSecondaryMuscles = if (state.pendingSecondaryMuscles.any { it.equals(value, ignoreCase = true) }) state.pendingSecondaryMuscles else state.pendingSecondaryMuscles + value,
            selectorText = "", selectorError = "",
        ) }
        return true
    }
    fun confirmSecondarySelection() = chooseSecondaryMuscles(uiState.value.pendingSecondaryMuscles)
    fun toggleDifficulty(value: String) = change { it.copy(difficulty = if (it.difficulty == value) "" else value) }
    fun editInstruction(id: String, value: String) = change { it.copy(instructions = it.instructions.map { entry -> if (entry.id == id) entry.copy(text = value) else entry }) }
    fun addInstruction() = change { it.copy(instructions = it.instructions + ExerciseInstructionDraft()) }
    fun removeInstruction(id: String) = change { if (it.instructions.size <= 1) it else it.copy(instructions = it.instructions.filterNot { entry -> entry.id == id }) }
    fun chooseVisual(type: ExerciseVisualType, reference: String, scale: Float = 1f, x: Float = 0f, y: Float = 0f) = change {
        it.copy(visualType = type, visualReference = reference, visualScale = scale.coerceIn(1f, 4f), visualOffsetX = x.coerceIn(-1f, 1f), visualOffsetY = y.coerceIn(-1f, 1f))
    }
    fun validate(names: Collection<String>): Boolean {
        if (uiState.value.submitInProgress) return false
        val error = uiState.value.validate(names).orEmpty()
        mutableState.value = uiState.value.copy(error = error)
        return error.isEmpty()
    }
    fun submit(names: Collection<String>, save: (SavedExercise) -> Unit) {
        if (!validate(names)) return
        val state = uiState.value
        mutableState.value = state.copy(submitInProgress = true)
        try {
            save(state.toSavedExercise(id))
        } catch (failure: Exception) {
            mutableState.value = state.copy(error = "No se pudo guardar el ejercicio. Intentá nuevamente.")
        }
    }

    private fun persist(state: ExerciseCreationState) {
        savedState["fields"] = hashMapOf(
            "name" to state.name, "visualType" to state.visualType.name, "visualReference" to state.visualReference,
            "visualScale" to state.visualScale.toString(), "visualOffsetX" to state.visualOffsetX.toString(), "visualOffsetY" to state.visualOffsetY.toString(),
            "equipment" to state.equipment?.name.orEmpty(), "customEquipment" to state.customEquipment,
            "primaryMuscle" to state.primaryMuscle.orEmpty(), "customPrimaryMuscle" to state.customPrimaryMuscle,
            "trackingMode" to state.trackingMode?.name.orEmpty(), "description" to state.description,
            "difficulty" to state.difficulty, "defaultSets" to state.defaultSets, "defaultReps" to state.defaultReps,
            "durationSeconds" to state.durationSeconds, "restSeconds" to state.restSeconds,
            "selectorText" to state.selectorText,
        )
        savedState["secondaryMuscles"] = ArrayList(state.secondaryMuscles)
        savedState["pendingSecondaryMuscles"] = ArrayList(state.pendingSecondaryMuscles)
        savedState["instructionIds"] = ArrayList(state.instructions.map { it.id })
        savedState["instructionTexts"] = ArrayList(state.instructions.map { it.text })
    }
    private fun restoreDraft(): ExerciseCreationState {
        val fields = savedState.get<HashMap<String, String>>("fields") ?: return ExerciseCreationState()
        val ids = savedState.get<ArrayList<String>>("instructionIds").orEmpty()
        val texts = savedState.get<ArrayList<String>>("instructionTexts").orEmpty()
        return ExerciseCreationState(
            name = fields["name"].orEmpty(), visualType = ExerciseVisualType.entries.find { it.name == fields["visualType"] } ?: ExerciseVisualType.DEFAULT,
            visualReference = fields["visualReference"].orEmpty(), visualScale = fields["visualScale"]?.toFloatOrNull() ?: 1f,
            visualOffsetX = fields["visualOffsetX"]?.toFloatOrNull() ?: 0f, visualOffsetY = fields["visualOffsetY"]?.toFloatOrNull() ?: 0f,
            equipment = ExerciseEquipment.entries.find { it.name == fields["equipment"] }, customEquipment = fields["customEquipment"].orEmpty(),
            primaryMuscle = fields["primaryMuscle"]?.takeIf(String::isNotBlank), customPrimaryMuscle = fields["customPrimaryMuscle"].orEmpty(),
            secondaryMuscles = savedState.get<ArrayList<String>>("secondaryMuscles").orEmpty().toList(),
            trackingMode = TrackingMode.entries.find { it.name == fields["trackingMode"] }, description = fields["description"].orEmpty(),
            difficulty = fields["difficulty"].orEmpty(), defaultSets = fields["defaultSets"] ?: "3", defaultReps = fields["defaultReps"] ?: "12",
            durationSeconds = fields["durationSeconds"] ?: "45", restSeconds = fields["restSeconds"] ?: "60",
            instructions = ids.mapIndexed { index, id -> ExerciseInstructionDraft(id, texts.getOrNull(index).orEmpty()) }.ifEmpty { listOf(ExerciseInstructionDraft()) },
            selectorText = fields["selectorText"].orEmpty(),
            pendingSecondaryMuscles = savedState.get<ArrayList<String>>("pendingSecondaryMuscles").orEmpty().toList(),
        )
    }
}

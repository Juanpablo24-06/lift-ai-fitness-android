package com.juan.lift.ui.screens.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.juan.lift.data.AvatarChoice
import com.juan.lift.data.LiftProfile
import com.juan.lift.data.ThemePreference
import com.juan.lift.data.UnitPreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OnboardingUiState(
    val step: Int = 0,
    val name: String = "",
    val avatar: AvatarChoice = AvatarChoice.NEUTRAL,
    val objective: String = "Entrenar mejor",
    val equipment: Set<String> = setOf("Sin equipo"),
    val units: UnitPreference = UnitPreference.KG,
    val error: String = "",
    val submitting: Boolean = false,
)

/** The draft belongs to the onboarding flow; the persisted profile belongs to the app repository. */
class OnboardingViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    private val mutableState = MutableStateFlow(OnboardingUiState(
        step = (savedState.get<Int>("step") ?: 0).coerceIn(0, 3),
        name = savedState["name"] ?: "",
        avatar = savedState.get<String>("avatar")?.let { name -> AvatarChoice.entries.find { it.name == name } } ?: AvatarChoice.NEUTRAL,
        objective = savedState["objective"] ?: "Entrenar mejor",
        equipment = savedState.get<ArrayList<String>>("equipment")?.toSet()?.takeIf { it.isNotEmpty() } ?: setOf("Sin equipo"),
        units = savedState.get<String>("units")?.let { name -> UnitPreference.entries.find { it.name == name } } ?: UnitPreference.KG,
    ))
    val uiState = mutableState.asStateFlow()

    private fun change(transform: (OnboardingUiState) -> OnboardingUiState) {
        if (mutableState.value.submitting) return
        val next = transform(mutableState.value)
        savedState["step"] = next.step
        savedState["name"] = next.name
        savedState["avatar"] = next.avatar.name
        savedState["objective"] = next.objective
        savedState["equipment"] = ArrayList(next.equipment)
        savedState["units"] = next.units.name
        mutableState.value = next
    }

    fun changeName(value: String) = change { it.copy(name = value.take(32), error = "") }
    fun chooseAvatar(value: AvatarChoice) = change { it.copy(avatar = value) }
    fun chooseObjective(value: String) = change { it.copy(objective = value) }
    fun chooseUnits(value: UnitPreference) = change { it.copy(units = value) }
    fun toggleEquipment(value: String) = change {
        it.copy(equipment = if (value in it.equipment && it.equipment.size > 1) it.equipment - value else it.equipment + value)
    }
    fun back() = change { it.copy(step = (it.step - 1).coerceAtLeast(0), error = "") }

    fun continueOrFinish(save: (LiftProfile) -> Unit) {
        val state = uiState.value
        if (state.submitting) return
        if (state.step == 1 && state.name.isBlank()) {
            change { it.copy(error = "Escribe tu nombre para continuar.") }
            return
        }
        if (state.step < 3) {
            change { it.copy(step = it.step + 1, error = "") }
            return
        }
        mutableState.value = state.copy(submitting = true, error = "")
        try {
            save(LiftProfile(
                name = state.name.trim(), avatar = state.avatar, objective = state.objective,
                equipment = state.equipment, units = state.units,
                theme = ThemePreference.DARK, dynamicColorEnabled = false,
            ))
        } catch (failure: Exception) {
            mutableState.value = state.copy(error = "No pudimos guardar tu perfil. Intenta de nuevo.")
        }
    }
}

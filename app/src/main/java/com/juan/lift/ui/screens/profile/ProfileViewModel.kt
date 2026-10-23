package com.juan.lift.ui.screens.profile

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

data class IdentityEditDraft(val name: String, val avatar: AvatarChoice, val error: String = "")

data class ProfileUiState(
    val profile: LiftProfile,
    val measures: List<BodyMeasure>,
    val routines: List<SavedRoutine>,
    val identityDraft: IdentityEditDraft?,
)

/** Settings patch the current profile; only the explicit identity form has a draft. */
class ProfileViewModel(
    private val repository: LiftRepository,
    private val savedState: SavedStateHandle,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) : ViewModel() {
    private val identity = MutableStateFlow(if (savedState.get<Boolean>("editingIdentity") == true) IdentityEditDraft(
        name = savedState["identityName"] ?: repository.state.value.profile.name,
        avatar = AvatarChoice.entries.find { it.name == savedState.get<String>("identityAvatar") } ?: repository.state.value.profile.avatar,
    ) else null)
    private val scope = CoroutineScope(viewModelScope.coroutineContext + dispatcher)
    val uiState: StateFlow<ProfileUiState> = combine(repository.state, identity) { state, draft ->
        ProfileUiState(state.profile, state.measures, state.routines, draft)
    }.distinctUntilChanged().stateIn(scope, SharingStarted.Eagerly, repository.state.value.let {
        ProfileUiState(it.profile, it.measures, it.routines, identity.value)
    })

    private fun setIdentity(value: IdentityEditDraft?) {
        savedState["editingIdentity"] = value != null
        if (value == null) {
            savedState.remove<String>("identityName")
            savedState.remove<String>("identityAvatar")
        } else {
            savedState["identityName"] = value.name
            savedState["identityAvatar"] = value.avatar.name
        }
        identity.value = value
    }
    fun beginIdentityEditing() = repository.state.value.profile.let { setIdentity(IdentityEditDraft(it.name, it.avatar)) }
    fun changeIdentityName(value: String) { identity.value?.let { setIdentity(it.copy(name = value.take(32), error = "")) } }
    fun chooseIdentityAvatar(value: AvatarChoice) { identity.value?.let { setIdentity(it.copy(avatar = value, error = "")) } }
    fun cancelIdentityEditing() = setIdentity(null)
    fun saveIdentity(): Boolean {
        val draft = identity.value ?: return false
        return try {
            patch { it.copy(name = draft.name.trim(), avatar = draft.avatar) }
            // Preserve outgoing values for the closing animation; the next open starts a fresh draft.
            true
        } catch (_: Exception) {
            setIdentity(draft.copy(error = "No pudimos guardar tu perfil. Intenta de nuevo."))
            false
        }
    }
    private fun patch(transform: (LiftProfile) -> LiftProfile) = repository.update { it.copy(profile = transform(it.profile)) }
    fun chooseObjective(value: String) = patch { it.copy(objective = value) }
    fun toggleEquipment(value: String) = patch {
        it.copy(equipment = if (value in it.equipment) it.equipment - value else it.equipment + value)
    }
    fun chooseUnits(value: UnitPreference) = patch { it.copy(units = value) }
    fun chooseTheme(value: ThemePreference) = patch { it.copy(theme = value) }
    fun chooseColorTheme(value: ColorThemePreference) = patch { it.copy(colorTheme = value) }
    fun setDynamicColorEnabled(value: Boolean) = patch { it.copy(dynamicColorEnabled = value) }
    fun setNotificationsEnabled(value: Boolean) = patch { it.copy(notificationsEnabled = value) }
    fun deleteMeasure(id: String) = repository.deleteMeasure(id)

    companion object {
        fun factory(repository: LiftRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileViewModel(repository, createSavedStateHandle()) }
        }
    }
}

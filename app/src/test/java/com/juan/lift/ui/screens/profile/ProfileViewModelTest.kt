package com.juan.lift.ui.screens.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.juan.lift.data.*
import com.juan.lift.data.local.LiftStateStore
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class ProfileViewModelTest {
    private val owners = mutableListOf<ViewModelStore>()
    @After fun releaseModels() { owners.forEach(ViewModelStore::clear) }
    private fun repository(): LiftRepository {
        val store = object : LiftStateStore {
            var state = LiftAppState(profile = LiftProfile(name = "Ana"))
            override fun load() = state
            override fun save(state: LiftAppState) { this.state = state }
        }
        return LiftRepository(store, Dispatchers.Unconfined)
    }
    private fun createModel(repo: LiftRepository, handle: SavedStateHandle = SavedStateHandle()) =
        ProfileViewModel(repo, handle, Dispatchers.Unconfined).also { model ->
            owners += ViewModelStore().also { it.put("profile", model) }
        }

    @Test fun settingsPatchTheLatestProfileAndDoNotOverwriteExternalChanges() {
        val repo = repository()
        val model = createModel(repo)
        repo.saveProfile(repo.state.value.profile.copy(name = "Luz", objective = "Ganar fuerza"))
        model.chooseUnits(UnitPreference.LB)
        model.setNotificationsEnabled(false)
        assertEquals("Luz", repo.state.value.profile.name)
        assertEquals("Ganar fuerza", repo.state.value.profile.objective)
        assertEquals(UnitPreference.LB, model.uiState.value.profile.units)
        assertFalse(repo.state.value.profile.notificationsEnabled)
    }

    @Test fun identityDraftRestoresAndMergesOnlyItsOwnFieldsAtSave() {
        val repo = repository()
        val handle = SavedStateHandle()
        val model = createModel(repo, handle)
        model.beginIdentityEditing()
        model.changeIdentityName(" Mar ")
        model.chooseIdentityAvatar(AvatarChoice.NEUTRAL)
        repo.saveProfile(repo.state.value.profile.copy(units = UnitPreference.LB, dynamicColorEnabled = true))
        val restored = createModel(repo, handle)
        assertEquals(" Mar ", restored.uiState.value.identityDraft?.name)
        assertTrue(restored.saveIdentity())
        assertEquals("Mar", repo.state.value.profile.name)
        assertEquals(UnitPreference.LB, repo.state.value.profile.units)
        assertTrue(repo.state.value.profile.dynamicColorEnabled)
        assertEquals(" Mar ", restored.uiState.value.identityDraft?.name)
    }

    @Test fun cancellingIdentityDoesNotPersistItsEditsAndReopeningStartsFromCurrentProfile() {
        val repo = repository()
        val model = createModel(repo)
        model.beginIdentityEditing()
        model.changeIdentityName("Unsaved")
        model.cancelIdentityEditing()
        assertEquals("Ana", repo.state.value.profile.name)
        assertNull(model.uiState.value.identityDraft)
        model.beginIdentityEditing()
        assertEquals("Ana", model.uiState.value.identityDraft?.name)
    }
}

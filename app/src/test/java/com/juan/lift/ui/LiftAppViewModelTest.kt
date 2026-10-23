package com.juan.lift.ui

import com.juan.lift.data.*
import com.juan.lift.data.local.LiftStateStore
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test

class LiftAppViewModelTest {
    private fun newModel(repository: LiftRepository) = LiftAppViewModel(
        repository, ActiveSessionRepository(object : ActiveSessionStorage {
            override fun read(): ActiveWorkoutSessionSnapshot? = null
            override fun write(snapshot: ActiveWorkoutSessionSnapshot) = Unit
            override fun clear() = Unit
        }), Dispatchers.Unconfined,
    )

    private class MemoryStore : LiftStateStore {
        var stored = LiftAppState()
        override fun load() = stored
        override fun save(state: LiftAppState) { stored = state }
    }

    @Test fun actionsPublishTheSameStateToAllShellObserversAndPersistIt() {
        val store = MemoryStore()
        val repository = LiftRepository(store, Dispatchers.Unconfined)
        val firstHost = newModel(repository)
        val recreatedHost = newModel(repository)
        firstHost.completeOnboarding(LiftProfile(name = "Ana"))
        assertTrue(recreatedHost.uiState.value.onboardingCompleted)
        assertEquals("Ana", recreatedHost.uiState.value.profile.name)
        recreatedHost.saveProfile(recreatedHost.uiState.value.profile.copy(name = "Luz"))
        assertEquals("Luz", firstHost.uiState.value.profile.name)
        assertEquals(firstHost.uiState.value, store.stored)
    }

    @Test fun newHostKeepsUnsavedSessionHistoryChangesInTheApplicationRepository() {
        val repository = LiftRepository(MemoryStore(), Dispatchers.Unconfined)
        val first = newModel(repository)
        val session = WorkoutSession("s1", "r1", "2026-10-03", 20, 1)
        first.saveSession(session)
        val recreated = newModel(repository)
        assertEquals(listOf(session), recreated.uiState.value.sessions)
        recreated.saveSession(session)
        assertEquals(listOf(session), first.uiState.value.sessions)
    }
}

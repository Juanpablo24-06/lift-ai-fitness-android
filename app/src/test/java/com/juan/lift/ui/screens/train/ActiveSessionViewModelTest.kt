package com.juan.lift.ui.screens.train

import androidx.lifecycle.ViewModelStore
import com.juan.lift.data.*
import com.juan.lift.data.local.LiftStateStore
import com.juan.lift.domain.session.SessionCommand
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class ActiveSessionViewModelTest {
    private val owners = mutableListOf<ViewModelStore>()
    @After fun releaseModels() { owners.forEach(ViewModelStore::clear) }

    private class Storage : ActiveSessionStorage {
        var snapshot: ActiveWorkoutSessionSnapshot? = null
        override fun read() = snapshot
        override fun write(snapshot: ActiveWorkoutSessionSnapshot) { this.snapshot = snapshot }
        override fun clear() { snapshot = null }
    }
    private class History : LiftStateStore {
        var state = LiftAppState()
        var failDurableSave = false
        override fun load() = state
        override fun save(state: LiftAppState) { this.state = state }
        override fun saveDurably(state: LiftAppState) { if (failDurableSave) error("failed"); this.state = state }
    }
    private data class Fixture(val model: ActiveSessionViewModel, val sessions: ActiveSessionRepository, val history: LiftRepository, val storage: History)
    private fun fixture(): Fixture {
        val store = History()
        val history = LiftRepository(store, Dispatchers.Unconfined)
        val exercise = SavedExercise("e1", "Tiempo", "Personalizado", "Ninguno", "Core", "Tiempo", registerMethod = "Tiempo", restSeconds = 60, trackingMode = TrackingMode.DURATION)
        history.saveExercise(exercise)
        history.saveRoutine(SavedRoutine(
            id = "r1", name = "Routine", objective = "", level = "", daysPerWeek = 1,
            durationMinutes = 1, trainingDays = setOf(1), suggestedTime = "",
            exercises = listOf(RoutineExercise(exercise.id, sets = 2, durationSeconds = 10)), restSeconds = 60,
        ))
        val sessions = ActiveSessionRepository(Storage()) { 1000L }
        sessions.beginIfAbsent("r1")
        val model = ActiveSessionViewModel(sessions, history, { 1000L }, { 1000L }, Dispatchers.Unconfined)
        owners += ViewModelStore().also { it.put("session", model) }
        return Fixture(model, sessions, history, store)
    }

    @Test fun editingPublishesAndPersistsImmediatelyWithoutACompositionCollector() {
        val (model, sessions) = fixture()
        val key = WorkoutSetKey(0, 0)
        model.dispatch(SessionCommand.EditSet(key, WorkoutSetDraft(durationSeconds = "17")))
        assertEquals("17", model.uiState.value.snapshot?.drafts?.get(key)?.durationSeconds)
        assertEquals("17", sessions.current().snapshot?.drafts?.get(key)?.durationSeconds)
    }

    @Test fun externalPauseIsObservedAndIsNotLostByTheNextUiEdit() {
        val (model, sessions) = fixture()
        val identity = requireNotNull(sessions.current().snapshot)
        sessions.mutate(identity) { it.copy(sessionPaused = true, sessionPausedAtMillis = 1000L) }
        assertTrue(model.uiState.value.snapshot?.sessionPaused == true)
        model.dispatch(SessionCommand.EditNote(0, "keep pause"))
        assertTrue(sessions.current().snapshot?.sessionPaused == true)
        assertEquals("keep pause", sessions.current().snapshot?.notes?.get(0))
    }

    @Test fun discardRetainsTheOutgoingSceneButRejectsAnyFurtherEdits() {
        val (model, sessions) = fixture()
        val before = model.uiState.value.snapshot
        assertTrue(model.discard())
        assertTrue(model.uiState.value.ended)
        assertEquals(before, model.uiState.value.snapshot)
        model.dispatch(SessionCommand.EditNote(0, "stale"))
        assertNull(sessions.current().snapshot)
        assertNull(model.snapshotNow())
    }

    @Test fun completionSavesHistoryBeforeClearingAndCannotDuplicateIt() = runBlocking {
        val (model, sessions, history) = fixture()
        model.dispatch(SessionCommand.ToggleSet(WorkoutSetKey(0, 0)))
        val completed = CompletableDeferred<WorkoutSession>()
        model.finish { completed.complete(it) }
        val record = withTimeout(10000) { completed.await() }
        assertEquals(listOf(record), history.state.value.sessions)
        assertNull(sessions.current().snapshot)
        model.finish { fail("A completed model cannot finish twice") }
        assertEquals(1, history.state.value.sessions.size)
    }

    @Test fun stoppingAnOwnerDoesNotClearTheRecoverableSession() {
        val (model, sessions) = fixture()
        model.dispatch(SessionCommand.EditNote(0, "survive"))
        owners.forEach(ViewModelStore::clear)
        assertEquals("survive", sessions.current().snapshot?.notes?.get(0))
    }
}

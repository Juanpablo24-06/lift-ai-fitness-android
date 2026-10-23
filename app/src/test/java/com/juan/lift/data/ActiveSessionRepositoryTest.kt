package com.juan.lift.data

import org.junit.Assert.*
import org.junit.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class ActiveSessionRepositoryTest {
    @Test fun completionFreezesCommandsUntilHistoryIsDurable() = runBlocking {
        val repo = ActiveSessionRepository(MemoryStorage()) { 1000L }
        val expected = requireNotNull(repo.beginIfAbsent("r1").snapshot)
        val committing = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val job = launch {
            assertTrue(repo.complete(expected) { committing.complete(Unit); release.await() })
        }
        committing.await()
        repo.mutate(expected) { it.copy(notes = mapOf(0 to "late edit")) }
        assertFalse(repo.discard(expected))
        assertTrue(repo.current().snapshot?.notes?.isEmpty() == true)
        release.complete(Unit)
        job.join()
        assertNull(repo.current().snapshot)
    }

    @Test fun failedDurableCompletionUnfreezesAndKeepsTheSession() = runBlocking {
        val repo = ActiveSessionRepository(MemoryStorage()) { 1000L }
        val expected = requireNotNull(repo.beginIfAbsent("r1").snapshot)
        assertTrue(runCatching { repo.complete(expected) { error("failure") } }.isFailure)
        repo.mutate(expected) { it.copy(notes = mapOf(0 to "retry")) }
        assertEquals("retry", repo.current().snapshot?.notes?.get(0))
    }
    private class MemoryStorage(var snapshot: ActiveWorkoutSessionSnapshot? = null) : ActiveSessionStorage {
        override fun read() = snapshot
        override fun write(snapshot: ActiveWorkoutSessionSnapshot) { this.snapshot = snapshot }
        override fun clear() { snapshot = null }
    }

    @Test fun startingAnotherRoutineResumesTheExistingSession() {
        val store = MemoryStorage()
        val repo = ActiveSessionRepository(store) { 1000L }
        val first = repo.beginIfAbsent("r1")
        assertEquals(first, repo.beginIfAbsent("r2"))
        assertEquals("r1", store.snapshot?.routineId)
    }

    @Test fun staleEditorCannotOverwriteAnExternalPause() {
        val repo = ActiveSessionRepository(MemoryStorage()) { 1000L }
        val initial = repo.beginIfAbsent("r1")
        val snapshot = requireNotNull(initial.snapshot)
        val paused = repo.mutate(snapshot) { it.copy(sessionPaused = true) }
        val rejected = repo.edit(initial.version, snapshot.copy(notes = mapOf(0 to "old edit")))
        assertEquals(paused, rejected)
        assertTrue(requireNotNull(rejected.snapshot).sessionPaused)
        assertTrue(requireNotNull(rejected.snapshot).notes.isEmpty())
    }

    @Test fun outgoingEditorCannotReviveAFinishedSession() {
        val store = MemoryStorage()
        val repo = ActiveSessionRepository(store) { 1000L }
        val initial = repo.beginIfAbsent("r1")
        var saves = 0
        assertTrue(repo.finish(requireNotNull(initial.snapshot)) { saves++ })
        assertFalse(repo.finish(requireNotNull(initial.snapshot)) { saves++ })
        assertNull(repo.edit(initial.version, requireNotNull(initial.snapshot)).snapshot)
        assertNull(store.snapshot)
        assertEquals(1, saves)
    }

    @Test fun failedHistorySavePreservesRecoveryState() {
        val store = MemoryStorage()
        val repo = ActiveSessionRepository(store) { 1000L }
        val session = requireNotNull(repo.beginIfAbsent("r1").snapshot)
        assertTrue(runCatching { repo.finish(session) { error("disk failure") } }.isFailure)
        assertEquals(session, store.snapshot)
        assertEquals(session, repo.current().snapshot)
    }

    @Test fun staleDiscardCannotClearANewerRoutine() {
        var now = 1000L
        val repo = ActiveSessionRepository(MemoryStorage()) { now }
        val old = requireNotNull(repo.beginIfAbsent("r1").snapshot)
        assertTrue(repo.discard(old))
        now = 2000L
        val new = repo.beginIfAbsent("r2")
        assertFalse(repo.discard(old))
        assertEquals(new, repo.current())
    }

    @Test fun repeatingTheSameRoutineWithinOneClockTickGetsADifferentIdentity() {
        val repo = ActiveSessionRepository(MemoryStorage()) { 1000L }
        val old = requireNotNull(repo.beginIfAbsent("r1").snapshot)
        repo.discard(old)
        val next = requireNotNull(repo.beginIfAbsent("r1").snapshot)
        assertNotEquals(old.startedAtMillis, next.startedAtMillis)
        assertFalse(repo.discard(old))
        assertEquals(next, repo.current().snapshot)
    }

    @Test fun recoveryAdvancesTimeWithoutWritingOrDoubleCounting() {
        var now = 1000L
        val store = MemoryStorage(ActiveWorkoutSessionSnapshot(
            routineId = "r1", startedAtMillis = 0L, drafts = emptyMap(), notes = emptyMap(),
            restRemaining = 20, restWasRunning = true, savedAtMillis = now,
        ))
        val repo = ActiveSessionRepository(store) { now }
        now = 6000L
        assertEquals(15, requireNotNull(repo.current().snapshot).restRemaining)
        assertEquals(15, requireNotNull(repo.current().snapshot).restRemaining)
        assertEquals(20, store.snapshot?.restRemaining)
    }

    @Test fun acceptedEditorRetainsDraftsAndTemporaryExerciseConfigurationOnRecovery() {
        val store = MemoryStorage()
        val repo = ActiveSessionRepository(store) { 1000L }
        val initial = repo.beginIfAbsent("r1")
        val key = WorkoutSetKey(0, 0)
        val edited = requireNotNull(initial.snapshot).copy(
            sessionExercises = listOf(RoutineExercise("custom", sets = 3)),
            drafts = mapOf(key to WorkoutSetDraft(weight = "22", completed = true)),
            notes = mapOf(0 to "temporary"), expandedSet = key,
        )
        repo.edit(initial.version, edited)
        val recovered = ActiveSessionRepository(store) { 1000L }.current().snapshot
        assertEquals(edited, recovered)
    }
}

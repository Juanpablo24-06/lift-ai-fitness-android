package com.juan.lift.data

import com.juan.lift.data.local.LiftStateStore
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiftRepositoryTest {
    @Test
    fun failedDurableSaveDoesNotPublishAnUnsavedHistoryEntry() = runBlocking {
        val store = object : LiftStateStore {
            override fun load() = LiftAppState()
            override fun save(state: LiftAppState) = Unit
            override fun saveDurably(state: LiftAppState) { error("disk unavailable") }
        }
        val repo = LiftRepository(store, Dispatchers.Unconfined)
        val session = WorkoutSession("stable", "r1", "2026-10-01", 20, 1)
        assertTrue(runCatching { repo.saveSessionDurably(session) }.isFailure)
        assertTrue(repo.state.value.sessions.isEmpty())
    }

    @Test
    fun durableCompletionPreservesProfileEditsMadeWhileDiskWriteIsPending() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val release = CountDownLatch(1)
        val writes = AtomicInteger(0)
        val store = object : LiftStateStore {
            @Volatile var saved = LiftAppState()
            override fun load() = saved
            override fun save(state: LiftAppState) { saved = state }
            override fun saveDurably(state: LiftAppState) {
                if (writes.incrementAndGet() == 1) {
                    started.complete(Unit)
                    check(release.await(5, TimeUnit.SECONDS))
                }
                saved = state
            }
        }
        val repo = LiftRepository(store, Dispatchers.Default)
        val session = WorkoutSession("stable", "r1", "2026-10-01", 20, 1)
        val pending = async { repo.saveSessionDurably(session) }
        withTimeout(5000) { started.await() }
        try {
            assertTrue(repo.state.value.sessions.isEmpty())
            repo.saveProfile(LiftProfile(name = "Ana"))
        } finally {
            release.countDown()
        }
        pending.await()
        repo.awaitPendingSaves()
        assertEquals("Ana", repo.state.value.profile.name)
        assertEquals(listOf(session), repo.state.value.sessions)
        assertEquals(repo.state.value, store.saved)
        assertEquals(2, writes.get())
    }

    @Test
    fun concurrentUpdatesDoNotLoseIndependentChanges() = runBlocking {
        val store = ImmediateStore()
        val repo = LiftRepository(store, Dispatchers.Unconfined)
        val ready = CountDownLatch(2)
        val start = CountDownLatch(1)
        val threads = listOf(
            Thread {
                ready.countDown()
                start.await()
                repo.update { it.copy(profile = it.profile.copy(name = "Ana")) }
            },
            Thread {
                ready.countDown()
                start.await()
                repo.update { it.copy(onboardingCompleted = true) }
            },
        )
        threads.forEach(Thread::start)
        assertTrue(ready.await(2, TimeUnit.SECONDS))
        start.countDown()
        threads.forEach { it.join(2000) }
        assertTrue(threads.none(Thread::isAlive))
        repo.awaitPendingSaves()
        assertEquals("Ana", repo.state.value.profile.name)
        assertTrue(repo.state.value.onboardingCompleted)
        assertEquals(repo.state.value, store.load())
    }

    @Test
    fun unchangedUpdatesDoNotScheduleOrPersistAnotherSnapshot() = runBlocking {
        val store = ImmediateStore()
        val repo = LiftRepository(store, Dispatchers.Unconfined)
        repo.update { it }
        repo.update { it.copy() }
        repo.saveProfile(LiftProfile())
        repo.setActiveRoutine("missing")
        repo.awaitPendingSaves()
        assertEquals(0, store.saveCalls)

        repo.saveProfile(LiftProfile(name = "Ana"))
        repo.update { it.copy() }
        repo.saveProfile(LiftProfile(name = "Ana"))
        repo.awaitPendingSaves()
        assertEquals(1, store.saveCalls)
        assertEquals("Ana", store.load().profile.name)
    }

    @Test
    fun resavingASessionKeepsOneRecordAndItsOriginalOrder() = runBlocking {
        val store = ImmediateStore()
        val repo = LiftRepository(store, Dispatchers.Unconfined)
        val first = WorkoutSession("first", "r1", "2026-10-01", 20, 1)
        val second = WorkoutSession("second", "r1", "2026-10-02", 30, 2)
        repo.saveSession(first)
        repo.saveSession(second)
        repo.saveSession(first.copy())
        assertEquals(2, store.saveCalls)
        assertEquals(listOf(first, second), repo.state.value.sessions)

        val corrected = first.copy(minutes = 25)
        repo.saveSession(corrected)
        repo.awaitPendingSaves()
        assertEquals(3, store.saveCalls)
        assertEquals(listOf(corrected, second), store.load().sessions)
    }

    @Test
    fun savedExerciseIsAvailableImmediatelyAndPersisted() = runBlocking {
        val store = ImmediateStore()
        val repo = LiftRepository(store, Dispatchers.Unconfined)
        val exercise = SavedExercise(
            id = "exercise-camera",
            name = "Remo propio",
            type = "Personalizado",
            visualType = ExerciseVisualType.IMAGE,
            visualReference = "exercise_images/remo.jpg",
            visualScale = 1.8f,
            visualOffsetX = 0.25f,
            visualOffsetY = -0.15f,
            equipment = "Mancuernas",
            mainMuscle = "Espalda",
            registerMethod = "Peso y repeticiones",
            restSeconds = 60,
            trackingMode = TrackingMode.WEIGHT_REPS,
        )

        repo.saveExercise(exercise)

        assertEquals(exercise, repo.state.value.customExercises.single())
        repo.awaitPendingSaves()

        val reloaded = LiftRepository(store, Dispatchers.Unconfined)
        assertEquals(exercise, reloaded.state.value.customExercises.single())
    }

    @Test
    fun deletingCustomExerciseRemovesBrokenRoutineReferences() = runBlocking {
        val store = ImmediateStore()
        val repo = LiftRepository(store, Dispatchers.Unconfined)
        val exercise = SavedExercise(
            id = "custom-row",
            name = "Remo propio",
            type = "Personalizado",
            equipment = "Mancuernas",
            mainMuscle = "Espalda",
            registerMethod = "Peso y repeticiones",
            restSeconds = 60,
            trackingMode = TrackingMode.WEIGHT_REPS,
        )
        repo.saveExercise(exercise)
        repo.saveRoutine(
            SavedRoutine(
                id = "custom-plan",
                name = "Plan propio",
                objective = "",
                level = "",
                daysPerWeek = 1,
                durationMinutes = 10,
                trainingDays = setOf(1),
                suggestedTime = "",
                exercises = listOf(RoutineExercise(exercise.id)),
                restSeconds = 30,
                isEnabled = true,
            ),
        )

        repo.deleteExercise(exercise.id)
        repo.awaitPendingSaves()

        assertTrue(repo.state.value.customExercises.isEmpty())
        assertTrue(repo.state.value.routines.single().exercises.isEmpty())
        assertFalse(repo.state.value.routines.single().isEnabled)
        assertEquals(null, repo.state.value.activeRoutineId)
    }

    @Test
    fun updateDoesNotWaitForSlowPersistenceAndFinalStateWins() = runBlocking {
        val store = BlockingStore()
        val repo = LiftRepository(store, Dispatchers.Default)

        repo.saveProfile(LiftProfile(name = "Ana"))

        assertTrue(store.firstSaveStarted.await(2, TimeUnit.SECONDS))
        repo.saveProfile(LiftProfile(name = "Luz"))
        // An equivalent update must not invalidate or replace the pending real save.
        repo.update { it.copy() }

        assertEquals("Luz", repo.state.value.profile.name)

        store.releaseFirstSave.countDown()
        repo.awaitPendingSaves()

        assertEquals("Luz", store.savedState?.profile?.name)
    }

    @Test
    fun routinesWithoutTrainingDaysStayPausedUntilScheduled() = runBlocking {
        val store = ImmediateStore()
        val repo = LiftRepository(store, Dispatchers.Unconfined)
        val unscheduled = SavedRoutine(
            id = "r1",
            name = "Flexible",
            objective = "",
            level = "",
            daysPerWeek = 0,
            durationMinutes = 20,
            trainingDays = emptySet(),
            suggestedTime = "",
            exercises = listOf(RoutineExercise("warmup", section = RoutineExerciseSection.WARMUP)),
            restSeconds = 30,
            isEnabled = true,
        )

        repo.saveRoutine(unscheduled)
        repo.awaitPendingSaves()

        assertFalse(repo.state.value.routines.single().isEnabled)
        assertEquals(null, repo.state.value.activeRoutineId)

        repo.setRoutineEnabled("r1", true)
        repo.startRoutineNow("r1")
        repo.awaitPendingSaves()

        assertFalse(repo.state.value.routines.single().isEnabled)
        assertEquals(null, repo.state.value.activeRoutineId)

        repo.saveRoutine(unscheduled.copy(trainingDays = setOf(2), daysPerWeek = 1, isEnabled = true))
        repo.awaitPendingSaves()

        assertTrue(repo.state.value.routines.single().isEnabled)
        assertEquals("r1", repo.state.value.activeRoutineId)
    }

    @Test
    fun routineWithoutExercisesCannotBecomeTheActiveSession() = runBlocking {
        val store = ImmediateStore()
        val repo = LiftRepository(store, Dispatchers.Unconfined)
        val incomplete = SavedRoutine(
            id = "empty-routine",
            name = "Plan incompleto",
            objective = "",
            level = "",
            daysPerWeek = 1,
            durationMinutes = 0,
            trainingDays = setOf(1),
            suggestedTime = "",
            exercises = emptyList(),
            restSeconds = 30,
            isEnabled = true,
        )

        repo.saveRoutine(incomplete)
        repo.startRoutineNow(incomplete.id)
        repo.awaitPendingSaves()

        assertEquals(null, repo.state.value.activeRoutineId)
        assertFalse(repo.state.value.routines.single().isEnabled)
    }

    private class BlockingStore : LiftStateStore {
        val firstSaveStarted = CountDownLatch(1)
        val releaseFirstSave = CountDownLatch(1)
        private val saveCalls = AtomicInteger(0)

        @Volatile
        var savedState: LiftAppState? = null

        override fun load(): LiftAppState = LiftAppState()

        override fun save(state: LiftAppState) {
            if (saveCalls.incrementAndGet() == 1) {
                firstSaveStarted.countDown()
                releaseFirstSave.await(2, TimeUnit.SECONDS)
            }
            savedState = state
        }
    }

    private class ImmediateStore : LiftStateStore {
        private var state = LiftAppState()
        var saveCalls = 0
            private set

        override fun load(): LiftAppState = state

        override fun save(state: LiftAppState) {
            saveCalls++
            this.state = state
        }
    }
}

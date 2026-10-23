package com.juan.lift.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.juan.lift.data.local.LiftStateStore
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LiftRepository(
    private val store: LiftStateStore,
    saveDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val saveScope = CoroutineScope(SupervisorJob() + saveDispatcher)
    private val saveMutex = Mutex()
    private val saveVersion = AtomicInteger(0)

    @Volatile
    private var latestSaveJob: Job? = null

    private val mutableState = MutableStateFlow(store.load())
    val state: StateFlow<LiftAppState> = mutableState.asStateFlow()

    @Synchronized
    fun update(transform: (LiftAppState) -> LiftAppState) {
        val current = state.value
        val next = transform(current)
        if (next == current) return
        mutableState.value = next
        scheduleSave(next)
    }

    private fun scheduleSave(snapshot: LiftAppState) {
        val version = saveVersion.incrementAndGet()
        latestSaveJob = saveScope.launch {
            saveMutex.withLock {
                if (version == saveVersion.get()) {
                    store.save(snapshot)
                }
            }
        }
    }

    internal suspend fun awaitPendingSaves() {
        latestSaveJob?.join()
    }

    /** Recovery data may be removed only after history has reached durable storage. */
    suspend fun saveSessionDurably(session: WorkoutSession) {
        withContext(Dispatchers.IO) {
            saveMutex.withLock {
                while (true) {
                    val before = synchronized(this@LiftRepository) { state.value }
                    val next = before.withSavedSession(session)
                    store.saveDurably(next)
                    val published = synchronized(this@LiftRepository) {
                        if (state.value !== before) false else {
                            saveVersion.incrementAndGet()
                            mutableState.value = next
                            true
                        }
                    }
                    // Concurrent profile/routine edits must also reach durable storage.
                    if (published) break
                }
            }
        }
    }

    fun completeOnboarding(profile: LiftProfile) = update { it.copy(onboardingCompleted = true, profile = profile) }
    fun saveProfile(profile: LiftProfile) = update { it.copy(profile = profile) }
    fun saveRoutine(routine: SavedRoutine) = update { current ->
        val normalized = routine.copy(
            isEnabled = routine.isEnabled && routine.hasTrainingDays && routine.exercises.isNotEmpty(),
        )
        val routines = current.routines.filterNot { it.id == normalized.id } + normalized
        current.copy(
            routines = routines,
            activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId ?: normalized.id),
        )
    }
    fun deleteRoutine(id: String) = update { current ->
        val routines = current.routines.filterNot { it.id == id }
        current.copy(routines = routines, activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId?.takeIf { it != id }))
    }
    fun setActiveRoutine(id: String) = update { current ->
        val target = current.routines.firstOrNull {
            it.id == id && it.hasTrainingDays && it.exercises.isNotEmpty()
        }
            ?: return@update current
        val routines = current.routines.map { routine ->
            if (routine.id == target.id) routine.copy(isEnabled = true) else routine
        }
        current.copy(routines = routines, activeRoutineId = target.id)
    }
    fun startRoutineNow(id: String) = update { current ->
        val target = current.routines.firstOrNull {
            it.id == id && it.hasTrainingDays && it.exercises.isNotEmpty()
        }
            ?: return@update current
        val today = LocalDate.now()
        val routines = current.routines.map { routine ->
            if (routine.id == target.id) {
                routine.copy(
                    isEnabled = true,
                    startDate = routine.startDate.takeUnless { routine.toIsoStart()?.isAfter(today) == true }.orEmpty(),
                    endDate = routine.endDate.takeUnless { routine.toIsoEnd()?.isBefore(today) == true }.orEmpty(),
                )
            } else {
                routine
            }
        }
        current.copy(routines = routines, activeRoutineId = target.id)
    }
    fun setRoutineEnabled(id: String, enabled: Boolean) = update { current ->
        val routines = current.routines.map { routine ->
            if (routine.id == id) {
                routine.copy(
                    isEnabled = enabled && routine.hasTrainingDays && routine.exercises.isNotEmpty(),
                )
            } else {
                routine
            }
        }
        current.copy(routines = routines, activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId))
    }
    fun saveExercise(exercise: SavedExercise) = update { current ->
        current.copy(customExercises = current.customExercises.filterNot { it.id == exercise.id } + exercise)
    }
    fun deleteExercise(id: String) = update { current ->
        val routines = current.routines.map { routine ->
            val exercises = routine.exercises.filterNot { it.exerciseId == id }
            routine.copy(
                exercises = exercises,
                isEnabled = routine.isEnabled && exercises.isNotEmpty(),
            )
        }
        current.copy(
            customExercises = current.customExercises.filterNot { it.id == id },
            routines = routines,
            activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId),
        )
    }
    fun saveMeasure(measure: BodyMeasure) = update { current -> current.copy(measures = current.measures.filterNot { it.id == measure.id } + measure) }
    fun deleteMeasure(id: String) = update { current -> current.copy(measures = current.measures.filterNot { it.id == id }) }
    fun saveSession(session: WorkoutSession) = update { it.withSavedSession(session) }

    companion object {
        fun todayIso(): String = LocalDate.now().toString()
    }
}

private fun LiftAppState.withSavedSession(session: WorkoutSession): LiftAppState {
    val index = sessions.indexOfFirst { it.id == session.id }
    return when {
        index < 0 -> copy(sessions = sessions + session)
        sessions[index] == session -> this
        else -> copy(sessions = sessions.toMutableList().apply { this[index] = session })
    }
}

private fun nextActiveRoutineId(routines: List<SavedRoutine>, preferredId: String?): String? {
    val today = LocalDate.now()
    return preferredId
        ?.takeIf { id -> routines.any { it.id == id && it.exercises.isNotEmpty() && it.isActiveOn(today) } }
        ?: routines.firstOrNull { it.exercises.isNotEmpty() && it.isActiveOn(today) }?.id
}

private fun SavedRoutine.toIsoStart(): LocalDate? = startDate.toIsoDateOrNull()
private fun SavedRoutine.toIsoEnd(): LocalDate? = endDate.toIsoDateOrNull()

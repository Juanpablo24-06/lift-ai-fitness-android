package com.juan.lift.data

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import com.juan.lift.data.local.LiftStateStore
import com.juan.lift.data.local.SharedPreferencesLiftStateStore
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LiftRepository(
    private val store: LiftStateStore,
    saveDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    constructor(context: Context) : this(SharedPreferencesLiftStateStore(context))

    private val saveScope = CoroutineScope(SupervisorJob() + saveDispatcher)
    private val saveMutex = Mutex()
    private val saveVersion = AtomicInteger(0)

    @Volatile
    private var latestSaveJob: Job? = null

    val state = mutableStateOf(store.load())

    fun update(transform: (LiftAppState) -> LiftAppState) {
        val next = transform(state.value)
        state.value = next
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

    fun completeOnboarding(profile: LiftProfile) = update { it.copy(onboardingCompleted = true, profile = profile) }
    fun saveProfile(profile: LiftProfile) = update { it.copy(profile = profile) }
    fun saveRoutine(routine: SavedRoutine) = update { current ->
        val routines = current.routines.filterNot { it.id == routine.id } + routine
        current.copy(
            routines = routines,
            activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId ?: routine.id),
        )
    }
    fun deleteRoutine(id: String) = update { current ->
        val routines = current.routines.filterNot { it.id == id }
        current.copy(routines = routines, activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId?.takeIf { it != id }))
    }
    fun setActiveRoutine(id: String) = update { current ->
        val routines = current.routines.map { routine ->
            if (routine.id == id) routine.copy(isEnabled = true) else routine
        }
        current.copy(routines = routines, activeRoutineId = id)
    }
    fun startRoutineNow(id: String) = update { current ->
        val today = LocalDate.now()
        val routines = current.routines.map { routine ->
            if (routine.id == id) {
                routine.copy(
                    isEnabled = true,
                    startDate = routine.startDate.takeUnless { routine.toIsoStart()?.isAfter(today) == true }.orEmpty(),
                    endDate = routine.endDate.takeUnless { routine.toIsoEnd()?.isBefore(today) == true }.orEmpty(),
                )
            } else {
                routine
            }
        }
        current.copy(routines = routines, activeRoutineId = id)
    }
    fun setRoutineEnabled(id: String, enabled: Boolean) = update { current ->
        val routines = current.routines.map { routine ->
            if (routine.id == id) routine.copy(isEnabled = enabled) else routine
        }
        current.copy(routines = routines, activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId))
    }
    fun saveExercise(exercise: SavedExercise) = update { current ->
        current.copy(customExercises = current.customExercises.filterNot { it.id == exercise.id } + exercise)
    }
    fun deleteExercise(id: String) = update { current ->
        current.copy(customExercises = current.customExercises.filterNot { it.id == id })
    }
    fun saveMeasure(measure: BodyMeasure) = update { current -> current.copy(measures = current.measures.filterNot { it.id == measure.id } + measure) }
    fun deleteMeasure(id: String) = update { current -> current.copy(measures = current.measures.filterNot { it.id == id }) }
    fun saveSession(session: WorkoutSession) = update { current -> current.copy(sessions = current.sessions + session) }

    companion object {
        fun todayIso(): String = LocalDate.now().toString()
    }
}

private fun nextActiveRoutineId(routines: List<SavedRoutine>, preferredId: String?): String? {
    val today = LocalDate.now()
    return preferredId
        ?.takeIf { id -> routines.any { it.id == id && it.isActiveOn(today) } }
        ?: routines.firstOrNull { it.isActiveOn(today) }?.id
}

private fun SavedRoutine.toIsoStart(): LocalDate? = startDate.toIsoDateOrNull()
private fun SavedRoutine.toIsoEnd(): LocalDate? = endDate.toIsoDateOrNull()
